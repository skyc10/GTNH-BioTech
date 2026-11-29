package com.skyc10.gtnhbiotech.data;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

import com.skyc10.gtnhbiotech.api.BioTechCheckResult;
import com.skyc10.gtnhbiotech.core.BioTechConfig;

/**
 * World-level authoritative state. Implements review section 21:
 * sum(minted) <= sum(consumed) + S, where S is the hard-gated supply-layer total.
 */
public class BioTechSaveData extends WorldSavedData {

    public static final String KEY = "gtnhbiotech_budget";
    public static final String BIOMINERAL_CATALYST = "gtnhbiotech.item.biomineralcatalyst";
    public static final String ACTIVE_ENZYME = "gtnhbiotech.item.enzyme.active";
    public static final int DATA_VERSION = 2;

    public long used = 0L;
    public long cap = 0L;
    public long supplyGranted = 0L;
    public int dataVersion = DATA_VERSION;
    public int motherGeneration = 0;

    /** catalyst type -> {minted, consumed} */
    public final Map<String, long[]> catalystLedger = new HashMap<>();

    /** supply layer S[j], keyed by catalyst type (review section 6.2 / section 21 final ruling). */
    public final Map<String, Long> supplyByType = new HashMap<>();

    public BioTechSaveData() {
        super(KEY);
    }

    public BioTechSaveData(String key) {
        super(key);
    }

    public static BioTechSaveData get(World world) {
        MapStorage storage = world.mapStorage;
        BioTechSaveData data = (BioTechSaveData) storage.loadData(BioTechSaveData.class, KEY);
        if (data == null) {
            data = new BioTechSaveData(KEY);
            storage.setData(KEY, data);
        }
        return data;
    }

    /** Atomic check-and-consume; no exception on rejection. */
    public synchronized BioTechCheckResult tryConsume(long amount) {
        if (amount < 0) return BioTechCheckResult.fail("negative amount");
        if (used + amount > cap) return BioTechCheckResult.fail("world budget exhausted");
        used += amount;
        markDirty();
        return BioTechCheckResult.OK;
    }

    /**
     * [待测占位] S_cap[j] = ceil(C0_j * (1 + tau * v)); tier v reserved for measured data.
     * Authoritative keys: balance.gate.supplyCapBase / supplyCapTierTau.
     */
    private static long supplyCap() {
        double base = Math.max(1, BioTechConfig.supplyCapBase);
        double tau = Math.max(0.0f, BioTechConfig.supplyCapTierTau);
        return (long) Math.ceil(base * (1.0d + tau));
    }

    /** Supply layer S[j]: world-level capped, per catalyst type (no cross-type credit). */
    public synchronized BioTechCheckResult grantSupply(String catalyst, long amount) {
        if (amount <= 0) return BioTechCheckResult.fail("non-positive supply");
        long cap = supplyCap();
        if (supplyGranted + amount > cap) {
            return BioTechCheckResult.fail("world supply cap exhausted");
        }
        long current = supplyByType.getOrDefault(catalyst, 0L);
        if (current + amount > cap) {
            return BioTechCheckResult.fail("supply cap exhausted for " + catalyst);
        }
        supplyGranted += amount;
        supplyByType.put(catalyst, current + amount);
        markDirty();
        return BioTechCheckResult.OK;
    }

    /** Review section 21 gate: net-positive catalyst creation is rejected; net-zero is allowed. */
    public synchronized BioTechCheckResult canMint(String catalyst, long amount) {
        if (amount <= 0) return BioTechCheckResult.OK;
        long[] entry = catalystLedger.get(catalyst);
        long minted = entry == null ? 0L : entry[0];
        long consumed = entry == null ? 0L : entry[1];
        long supply = supplyByType.getOrDefault(catalyst, 0L);
        if (minted + amount > consumed + supply) {
            return BioTechCheckResult.fail("catalyst mint exceeds consumed + supply");
        }
        return BioTechCheckResult.OK;
    }

    /** Review section 24 item 1: check and increment in one atomic method. */
    public synchronized BioTechCheckResult tryMint(String catalyst, long amount) {
        if (amount <= 0) return BioTechCheckResult.OK;
        long[] entry = catalystLedger.computeIfAbsent(catalyst, k -> new long[2]);
        long supply = supplyByType.getOrDefault(catalyst, 0L);
        if (entry[0] + amount > entry[1] + supply) {
            return BioTechCheckResult.fail("catalyst mint exceeds consumed + supply");
        }
        entry[0] += amount;
        markDirty();
        return BioTechCheckResult.OK;
    }

    public synchronized void consumeCatalyst(String catalyst, long amount) {
        long[] entry = catalystLedger.computeIfAbsent(catalyst, k -> new long[2]);
        entry[1] += amount;
        markDirty();
    }

    /** Strict rule kept as an audit warning only, never a rejection gate. */
    public boolean auditStrictNetConsumption(String catalyst) {
        long[] entry = catalystLedger.get(catalyst);
        if (entry == null) return true;
        return entry[1] > entry[0];
    }

    private static long readLong(NBTTagCompound nbt, String key) {
        return nbt.hasKey(key, 4) ? nbt.getLong(key) : 0L; // 4 = NBTTagLong
    }

    private static int readInt(NBTTagCompound nbt, String key, int fallback) {
        return nbt.hasKey(key, 3) ? nbt.getInteger(key) : fallback; // 3 = NBTTagInt
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        used = readLong(nbt, "used");
        cap = readLong(nbt, "cap");
        supplyGranted = readLong(nbt, "supplyGranted");
        dataVersion = readInt(nbt, "dataVersion", DATA_VERSION);
        motherGeneration = readInt(nbt, "motherGeneration", 0);
        catalystLedger.clear();
        if (nbt.hasKey("catalystLedger", 10)) { // 10 = NBTTagCompound
            NBTTagCompound ledger = nbt.getCompoundTag("catalystLedger");
            for (Object keyObj : ledger.func_150296_c()) {
                String key = String.valueOf(keyObj);
                if (!ledger.hasKey(key, 10)) continue;
                NBTTagCompound entry = ledger.getCompoundTag(key);
                catalystLedger.put(key, new long[] { readLong(entry, "minted"), readLong(entry, "consumed") });
            }
        }
        supplyByType.clear();
        if (nbt.hasKey("supplyByType", 10)) {
            NBTTagCompound supply = nbt.getCompoundTag("supplyByType");
            for (Object keyObj : supply.func_150296_c()) {
                String key = String.valueOf(keyObj);
                if (!supply.hasKey(key, 4)) continue; // 4 = NBTTagLong
                supplyByType.put(key, supply.getLong(key));
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        nbt.setLong("used", used);
        nbt.setLong("cap", cap);
        nbt.setLong("supplyGranted", supplyGranted);
        nbt.setInteger("dataVersion", dataVersion);
        nbt.setInteger("motherGeneration", motherGeneration);
        NBTTagCompound ledger = new NBTTagCompound();
        for (Map.Entry<String, long[]> entry : catalystLedger.entrySet()) {
            NBTTagCompound value = new NBTTagCompound();
            value.setLong("minted", entry.getValue()[0]);
            value.setLong("consumed", entry.getValue()[1]);
            ledger.setTag(entry.getKey(), value);
        }
        nbt.setTag("catalystLedger", ledger);
        NBTTagCompound supply = new NBTTagCompound();
        for (Map.Entry<String, Long> entry : supplyByType.entrySet()) {
            supply.setLong(entry.getKey(), entry.getValue());
        }
        nbt.setTag("supplyByType", supply);
    }
}
