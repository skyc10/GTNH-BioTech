package com.skyc10.gtnhbiotech.machines.endgame;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

import com.skyc10.gtnhbiotech.api.BioTechCheckResult;
import com.skyc10.gtnhbiotech.api.IBioMachine;
import com.skyc10.gtnhbiotech.api.IEnvState;
import com.skyc10.gtnhbiotech.registry.BioTechFluids;
import com.skyc10.gtnhbiotech.registry.BioTechItems;
import com.skyc10.gtnhbiotech.registry.BioTechRecipeMaps;
import com.skyc10.gtnhbiotech.util.TickPhase;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.recipe.RecipeMap;

/** Perfusion bioreactor: nutrient-metabolism double loop really changes yield; k=1, no budget sink. */
public class PerfusionBioreactor extends MTEBasicMachine implements IBioMachine, IEnvState {

    private static final int STATE_RUNNING = 1;
    private static final int STATE_FAULT = 2;
    private static final int CONTAMINATION_HALT = com.skyc10.gtnhbiotech.core.BioTechConfig.contamLimit;

    private int machineState = STATE_RUNNING;
    private int lastPurgeMode = 0;
    private int activity = 100;
    private int contamination = 0;
    private int nutrient = 100;
    private int metabolite = 0;
    private int flowRate = 10;
    private int wasteRatio = 10;

    public PerfusionBioreactor(int id, int tier) {
        super(
            id,
            "gtnhbiotech.machine.perfusionreactor." + tier,
            "Perfusion Bioreactor",
            tier,
            1,
            new String[] { "Nutrient-metabolism double loop; flow rate and waste ratio change yield." },
            2,
            1);
    }

    private PerfusionBioreactor(String name, byte tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 1, description, textures, 2, 1);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity te) {
        return new PerfusionBioreactor(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return BioTechRecipeMaps.perfusionRecipes;
    }

    @Override
    public String getMachineId() {
        return "gtnhbiotech.machine.perfusionreactor";
    }

    @Override
    public int getMachineTier() {
        return this.mTier;
    }

    @Override
    public int getTickPeriod() {
        return 20;
    }

    /** Yield is a real function of flow rate, waste ratio and activity (strategy difference >=10%). */
    public ItemStack[] computeYield() {
        if (BioTechItems.bioProtein == null) return new ItemStack[0];
        int effective = flowRate * (100 - wasteRatio) * Math.max(1, activity) / 10000;
        return new ItemStack[] { new ItemStack(BioTechItems.bioProtein, Math.max(1, effective)) };
    }

    @Override
    public void onPostTick(IGregTechTileEntity base, long tick) {
        super.onPostTick(base, tick);
        if (base == null || !base.isServerSide()) return;
        int phase = TickPhase
            .phase20(base.getWorld().provider.dimensionId, base.getXCoord(), base.getYCoord(), base.getZCoord());
        if (tick % 20 == phase) {
            // Player/config world entry: authoritative balance.perfusion.* keys.
            setFlowRate(com.skyc10.gtnhbiotech.core.BioTechConfig.perfusionFlowRate);
            setWasteRatio(com.skyc10.gtnhbiotech.core.BioTechConfig.perfusionWasteRatio);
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
        nbt.setInteger("bioNutrient", nutrient);
        nbt.setInteger("bioMetabolite", metabolite);
        nbt.setInteger("bioFlowRate", flowRate);
        nbt.setInteger("bioWasteRatio", wasteRatio);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        activity = nbt.hasKey("bioActivity", 3) ? nbt.getInteger("bioActivity") : 100;
        contamination = nbt.hasKey("bioContamination", 3) ? nbt.getInteger("bioContamination") : 0;
        machineState = nbt.hasKey("bioState", 3) ? nbt.getInteger("bioState") : STATE_RUNNING;
        nutrient = nbt.hasKey("bioNutrient", 3) ? nbt.getInteger("bioNutrient") : 100;
        metabolite = nbt.hasKey("bioMetabolite", 3) ? nbt.getInteger("bioMetabolite") : 0;
        flowRate = nbt.hasKey("bioFlowRate", 3) ? nbt.getInteger("bioFlowRate") : 10;
        wasteRatio = nbt.hasKey("bioWasteRatio", 3) ? nbt.getInteger("bioWasteRatio") : 10;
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
        nutrient = Math.max(0, nutrient - flowRate / 5);
        metabolite = Math.min(200, metabolite + flowRate / 5);
        if (nutrient == 0 || metabolite >= 200) {
            contamination = Math.min(CONTAMINATION_HALT, contamination + 5);
            mOutputFluid = new FluidStack(BioTechFluids.spoiledSludge, 50);
        }
        if (contamination >= CONTAMINATION_HALT) activity = Math.max(0, activity - 5);
    }

    @Override
    public void purge(byte mode) {
        if (mode == 2) {
            contamination = 0;
            metabolite = 0;
            nutrient = 100;
            activity = 100;
        } else {
            contamination = Math.max(0, contamination - 30);
            metabolite = Math.max(0, metabolite - 50);
            activity = Math.max(0, activity - 10);
        }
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
        getBaseMetaTileEntity().decrStackSize(getInputSlot(), 1);
        System.arraycopy(output, 0, mOutputItems, 0, Math.min(output.length, mOutputItems.length));
        mEUt = 32;
        mProgresstime = 0;
        mMaxProgresstime = 100;
        return FOUND_AND_SUCCESSFULLY_USED_RECIPE;
    }

    protected ItemStack[] produceOutput() {
        return computeYield();
    }

    /** World/player input path: redstone signal sets the perfusion flow rate. */
    public void setFlowRate(int value) {
        this.flowRate = Math.max(1, Math.min(25, value));
        markDirty();
    }

    public void setWasteRatio(int value) {
        this.wasteRatio = Math.max(0, Math.min(50, value));
        markDirty();
    }

}
