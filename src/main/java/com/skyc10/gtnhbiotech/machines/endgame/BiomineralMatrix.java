package com.skyc10.gtnhbiotech.machines.endgame;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

import com.skyc10.gtnhbiotech.api.BioTechCheckResult;
import com.skyc10.gtnhbiotech.api.IBioMachine;
import com.skyc10.gtnhbiotech.api.IEnvState;
import com.skyc10.gtnhbiotech.data.BioTechSaveData;
import com.skyc10.gtnhbiotech.registry.BioTechFluids;
import com.skyc10.gtnhbiotech.registry.BioTechItems;
import com.skyc10.gtnhbiotech.registry.BioTechRecipeMaps;
import com.skyc10.gtnhbiotech.util.TickPhase;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.recipe.RecipeMap;

/** Thermal inertia: crystal overshoot faults; waste crystal recycles below input. */
public class BiomineralMatrix extends MTEBasicMachine implements IBioMachine, IEnvState {

    private static final int STATE_RUNNING = 1;
    private static final int STATE_FAULT = 2;
    private static final int CONTAMINATION_HALT = com.skyc10.gtnhbiotech.core.BioTechConfig.contamLimit;

    private int machineState = STATE_RUNNING;
    private int lastPurgeMode = 0;
    private int activity = 100;
    private int contamination = 0;
    private int spoiledBuffer = 0;
    private int crystal = 50;

    public BiomineralMatrix(int id, int tier) {
        super(
            id,
            "gtnhbiotech.machine.biomineral." + tier,
            "Biomineral Matrix",
            tier,
            1,
            new String[] { "Biomineralisation into a new bio-based long-life catalyst; no gate materials." },
            2,
            1);
    }

    private BiomineralMatrix(String name, byte tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 1, description, textures, 2, 1);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity te) {
        return new BiomineralMatrix(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return BioTechRecipeMaps.biomineralRecipes;
    }

    @Override
    public String getMachineId() {
        return "gtnhbiotech.machine.biomineral";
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
            int requestedPurge = com.skyc10.gtnhbiotech.core.BioTechConfig.purgeMode;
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
        nbt.setInteger("bioCrystal", crystal);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        activity = nbt.hasKey("bioActivity", 3) ? nbt.getInteger("bioActivity") : 100;
        contamination = nbt.hasKey("bioContamination", 3) ? nbt.getInteger("bioContamination") : 0;
        machineState = nbt.hasKey("bioState", 3) ? nbt.getInteger("bioState") : STATE_RUNNING;
        crystal = nbt.hasKey("bioCrystal", 3) ? nbt.getInteger("bioCrystal") : 50;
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
        crystal = Math.max(0, crystal - 1);
        if (crystal == 0) {
            contamination = Math.min(CONTAMINATION_HALT, contamination + 5);
            mOutputFluid = new FluidStack(BioTechFluids.spoiledSludge, 50);
            if (getBaseMetaTileEntity().getStackInSlot(0) != null) getBaseMetaTileEntity().decrStackSize(0, 1);
        }
        contamination = Math.min(CONTAMINATION_HALT, contamination + 1);
        if (contamination >= CONTAMINATION_HALT) spoiledBuffer++;
    }

    @Override
    public void purge(byte mode) {
        if (mode == 2) {
            contamination = 0;
            activity = 100;
            crystal = 50;
        } else {
            contamination = Math.max(0, contamination - 30);
            activity = Math.max(0, activity - 10);
        }
        spoiledBuffer = 0;
        machineState = STATE_RUNNING;
        markDirty();
    }

    @Override
    public boolean isFailed() {
        return machineState == STATE_FAULT || contamination >= CONTAMINATION_HALT;
    }

    public BioTechCheckResult checkContamination() {
        if (isFailed()) {
            machineState = STATE_FAULT;
            return BioTechCheckResult.fail("CONTAMINATION_HALT");
        }
        return BioTechCheckResult.OK;
    }

    /** Wires production into MTEBasicMachine's recipe pipeline (review section 29). */
    @Override
    public int checkRecipe(boolean skipOC) {
        if (machineState != STATE_RUNNING || isFailed()) return DID_NOT_FIND_RECIPE;
        if (!checkContamination().isSuccess()) return DID_NOT_FIND_RECIPE;
        net.minecraft.item.ItemStack input = getBaseMetaTileEntity().getStackInSlot(getInputSlot());
        if (input == null || input.stackSize <= 0) return DID_NOT_FIND_RECIPE;
        ItemStack[] output = produceOutput();
        if (output == null || output.length == 0) return DID_NOT_FIND_RECIPE;
        // Review section 21 final ruling: a k=1 source grants real count into S[j],
        // never a self-paired fake consume/mint.
        int produced = output[0].stackSize;
        BioTechSaveData data = BioTechSaveData.get(getBaseMetaTileEntity().getWorld());
        if (!data.grantSupply(BioTechSaveData.BIOMINERAL_CATALYST, produced)
            .isSuccess()) {
            return DID_NOT_FIND_RECIPE;
        }
        getBaseMetaTileEntity().decrStackSize(getInputSlot(), 1);
        System.arraycopy(output, 0, mOutputItems, 0, Math.min(output.length, mOutputItems.length));
        mEUt = 32;
        mProgresstime = 0;
        mMaxProgresstime = 100;
        return FOUND_AND_SUCCESSFULLY_USED_RECIPE;
    }

    /**
     * Fast growth (high crystalRate) means more defects, higher throughput and
     * a shorter catalyst life; slow growth is the opposite. Life is carried on
     * the output item NBT, and every use consumes one charge (see CatalystReclaimer).
     */
    protected ItemStack[] produceOutput() {
        if (BioTechItems.biomineralCatalyst == null) return new ItemStack[0];
        int rate = com.skyc10.gtnhbiotech.core.BioTechConfig.crystalRate;
        int baseDefects = com.skyc10.gtnhbiotech.core.BioTechConfig.defectBase;
        int defects = baseDefects + rate / 5;
        int count = Math.max(1, (rate * Math.max(1, activity)) / (100 + defects * 10));
        int baseLife = com.skyc10.gtnhbiotech.core.BioTechConfig.lifeBase;
        int lifeK = com.skyc10.gtnhbiotech.core.BioTechConfig.lifeDefectK;
        int life = Math.max(1, baseLife / (1 + Math.max(0, lifeK * defects)));
        ItemStack stack = new ItemStack(BioTechItems.biomineralCatalyst, count);
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setInteger("bioCatalystLife", life);
        return new ItemStack[] { stack };
    }

}
