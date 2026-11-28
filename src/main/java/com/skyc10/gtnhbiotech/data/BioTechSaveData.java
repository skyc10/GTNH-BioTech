package com.skyc10.gtnhbiotech.data;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

/**
 * World-level authoritative state (hard rule B). Local TE NBT is only for UI / fast rejection.
 * Fields mirror reports/tech/spec-budget-and-tick.md section 2.
 */
public class BioTechSaveData extends WorldSavedData {

    public static final String KEY = "gtnhbiotech_budget";

    public long used = 0L;
    public long cap = 0L;
    public int version = 1;
    public int motherGeneration = 0;

    /** catalyst type -> {minted, consumed} */
    public final Map<String, long[]> catalystLedger = new HashMap<>();

    public BioTechSaveData() {
        super(KEY);
    }

    public BioTechSaveData(String key) {
        super(key);
    }

    public static BioTechSaveData get(World world) {
        MapStorage storage = world.getMapStorage();
        BioTechSaveData data = (BioTechSaveData) storage.loadData(BioTechSaveData.class, KEY);
        if (data == null) {
            data = new BioTechSaveData(KEY);
            storage.setData(KEY, data);
        }
        return data;
    }

    /** Atomic check-and-consume. Call only on the server main thread. */
    public synchronized boolean tryConsume(long amount) {
        if (amount < 0 || used + amount > cap) return false;
        used += amount;
        markDirty();
        return true;
    }

    public synchronized void mint(String catalyst, long amount) {
        long[] entry = catalystLedger.computeIfAbsent(catalyst, k -> new long[2]);
        entry[0] += amount;
        markDirty();
    }

    public synchronized void consumeCatalyst(String catalyst, long amount) {
        long[] entry = catalystLedger.computeIfAbsent(catalyst, k -> new long[2]);
        entry[1] += amount;
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        used = nbt.getLong("used");
        cap = nbt.getLong("cap");
        version = nbt.getInteger("version");
        motherGeneration = nbt.getInteger("motherGeneration");
        catalystLedger.clear();
        NBTTagCompound ledger = nbt.getCompoundTag("catalystLedger");
        for (String key : ledger.getKeySet()) {
            NBTTagCompound entry = ledger.getCompoundTag(key);
            catalystLedger.put(key, new long[] { entry.getLong("minted"), entry.getLong("consumed") });
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        nbt.setLong("used", used);
        nbt.setLong("cap", cap);
        nbt.setInteger("version", version);
        nbt.setInteger("motherGeneration", motherGeneration);
        NBTTagCompound ledger = new NBTTagCompound();
        for (Map.Entry<String, long[]> entry : catalystLedger.entrySet()) {
            NBTTagCompound value = new NBTTagCompound();
            value.setLong("minted", entry.getValue()[0]);
            value.setLong("consumed", entry.getValue()[1]);
            ledger.setTag(entry.getKey(), value);
        }
        nbt.setTag("catalystLedger", ledger);
    }
}
