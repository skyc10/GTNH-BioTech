package com.skyc10.gtnhbiotech.machines.mid;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.skyc10.gtnhbiotech.api.BioTechCheckResult;
import com.skyc10.gtnhbiotech.api.IBioMachine;
import com.skyc10.gtnhbiotech.api.IEnvState;
import com.skyc10.gtnhbiotech.core.BioTechConfig;
import com.skyc10.gtnhbiotech.data.BioTechSaveData;
import com.skyc10.gtnhbiotech.registry.BioTechItems;
import com.skyc10.gtnhbiotech.registry.BioTechRecipeMaps;
import com.skyc10.gtnhbiotech.util.TickPhase;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.recipe.RecipeMap;

/**
 * Bio-catalyst reclaimer (mid-metallurgy-impl 9.1). Regenerates pgmanalog from
 * waste carrier plus low-tier enzyme; net consumption, strictly decreasing
 * lifetime ceiling, no upward bootstrap. Never injects into vanilla PGM maps.
 */
public class CatalystReclaimer extends MTEBasicMachine implements IBioMachine, IEnvState {

    private static final int STATE_RUNNING = 1;
    private static final int STATE_FAULT = 2;
    private static final int CONTAMINATION_HALT = com.skyc10.gtnhbiotech.core.BioTechConfig.contamLimit;
    private static final int LIFE_FLOOR = 5;

    private int machineState = STATE_RUNNING;
    private int lastPurgeMode = 0;
    private int activity = 100;
    private int contamination = 0;
    private int catalystLife = 50;
    private int lifeCeiling = 50;

    public CatalystReclaimer(int id, int tier) {
        super(
            id,
            "gtnhbiotech.machine.catalystreclaimer." + tier,
            "Bio Catalyst Reclaimer",
            tier,
            1,
            new String[] { "Regenerates pgmanalog at strictly lower value; consumes carrier and enzyme." },
            2,
            1);
    }

    private CatalystReclaimer(String name, byte tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 1, description, textures, 2, 1);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity te) {
        return new CatalystReclaimer(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return BioTechRecipeMaps.catalystReclaimRecipes;
    }

    @Override
    public String getMachineId() {
        return "gtnhbiotech.machine.catalystreclaimer";
    }

    @Override
    public int getMachineTier() {
        return this.mTier;
    }

    @Override
    public int getTickPeriod() {
        return 20;
    }

    @Override
    public void onPostTick(IGregTechTileEntity base, long tick) {
        super.onPostTick(base, tick);
        if (base == null || !base.isServerSide()) return;
        int phase = TickPhase
            .phase20(base.getWorld().provider.dimensionId, base.getXCoord(), base.getYCoord(), base.getZCoord());
        if (tick % 20 == phase) {
            int requestedPurge = BioTechConfig.purgeMode;
            if (requestedPurge > 0 && requestedPurge != lastPurgeMode) {
                purge((byte) requestedPurge);
                lastPurgeMode = requestedPurge;
            }
            decay();
            markDirty();
        }
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        nbt.setInteger("bioActivity", activity);
        nbt.setInteger("bioContamination", contamination);
        nbt.setInteger("bioState", machineState);
        nbt.setInteger("bioCatalystLife", catalystLife);
        nbt.setInteger("bioCatalystCeiling", lifeCeiling);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        activity = nbt.hasKey("bioActivity", 3) ? nbt.getInteger("bioActivity") : 100;
        contamination = nbt.hasKey("bioContamination", 3) ? nbt.getInteger("bioContamination") : 0;
        machineState = nbt.hasKey("bioState", 3) ? nbt.getInteger("bioState") : STATE_RUNNING;
        catalystLife = nbt.hasKey("bioCatalystLife", 3) ? nbt.getInteger("bioCatalystLife") : 50;
        lifeCeiling = nbt.hasKey("bioCatalystCeiling", 3) ? nbt.getInteger("bioCatalystCeiling") : 50;
    }

    @Override
    public int getActivity() {
        return activity;
    }

    @Override
    public int getContamination() {
        return contamination;
    }

    @Override
    public void decay() {
        if (machineState != STATE_RUNNING || isFailed()) return;
        if (activity > 0) activity--;
        contamination = Math.min(CONTAMINATION_HALT, contamination + 1);
    }

    @Override
    public void purge(byte mode) {
        if (mode == 2) {
            contamination = 0;
            activity = 100;
        } else {
            contamination = Math.max(0, contamination - 30);
            activity = Math.max(0, activity - 10);
        }
        machineState = STATE_RUNNING;
        markDirty();
    }

    @Override
    public boolean isFailed() {
        return machineState == STATE_FAULT || contamination >= CONTAMINATION_HALT || lifeCeiling <= LIFE_FLOOR;
    }

    /** Readable, assertable rejection reason (TC-GATE-REJECT). */
    public BioTechCheckResult checkContamination() {
        if (isFailed()) {
            machineState = STATE_FAULT;
            return BioTechCheckResult.fail("CONTAMINATION_HALT");
        }
        return BioTechCheckResult.OK;
    }

    /**
     * Regeneration consumes a waste carrier and a low-tier enzyme in two real
     * input slots. Output value is strictly lower: each cycle reduces both the
     * current life and the ceiling, so no reusable catalyst and no bootstrap.
     */
    @Override
    public int checkRecipe(boolean skipOC) {
        if (machineState != STATE_RUNNING || isFailed()) return DID_NOT_FIND_RECIPE;
        if (!checkContamination().isSuccess()) return DID_NOT_FIND_RECIPE;

        int carrierSlot = getInputSlot();
        int enzymeSlot = getInputSlot() + 1;
        ItemStack carrier = getBaseMetaTileEntity().getStackInSlot(carrierSlot);
        ItemStack enzyme = getBaseMetaTileEntity().getStackInSlot(enzymeSlot);
        if (carrier == null || carrier.stackSize <= 0 || enzyme == null || enzyme.stackSize <= 0) {
            return DID_NOT_FIND_RECIPE;
        }
        boolean spentMineralCatalyst = carrier.getItem() == BioTechItems.biomineralCatalyst;
        if ((!spentMineralCatalyst && carrier.getItem() != BioTechItems.bioOil)
            || enzyme.getItem() != BioTechItems.bioProtein) {
            return DID_NOT_FIND_RECIPE;
        }
        // A biomineral catalyst is consumed by life charge, never free-reused.
        if (spentMineralCatalyst) {
            NBTTagCompound tag = carrier.getTagCompound();
            int life = tag == null ? 0 : tag.getInteger("bioCatalystLife");
            if (life <= 1) return DID_NOT_FIND_RECIPE;
            tag.setInteger("bioCatalystLife", life - 1);
            carrier.setTagCompound(tag);
            BioTechSaveData.get(getBaseMetaTileEntity().getWorld())
                .consumeCatalyst(BioTechSaveData.BIOMINERAL_CATALYST, 1);
        }
        ItemStack[] output = produceOutput();
        if (output == null || output.length == 0) return DID_NOT_FIND_RECIPE;

        getBaseMetaTileEntity().decrStackSize(carrierSlot, 1);
        getBaseMetaTileEntity().decrStackSize(enzymeSlot, 1);
        System.arraycopy(output, 0, mOutputItems, 0, Math.min(output.length, mOutputItems.length));

        int decay = Math.max(1, BioTechConfig.catalystLifeDecay);
        catalystLife = Math.max(0, catalystLife - decay);
        lifeCeiling = Math.max(0, lifeCeiling - decay);
        if (catalystLife == 0 || lifeCeiling <= LIFE_FLOOR) {
            machineState = STATE_FAULT;
        }
        float ratio = BioTechConfig.catalystValueRatio;
        mEUt = ratio < 1.0f ? 48 : 64;
        mProgresstime = 0;
        mMaxProgresstime = 100;
        markDirty();
        return FOUND_AND_SUCCESSFULLY_USED_RECIPE;
    }

    /** Dedicated output, never a generic protein/biomass skin. */
    protected ItemStack[] produceOutput() {
        if (BioTechItems.pgmaCatalyst == null) return new ItemStack[0];
        return new ItemStack[] { new ItemStack(BioTechItems.pgmaCatalyst, 1) };
    }
}
