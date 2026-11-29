package com.skyc10.gtnhbiotech.machines.mechanism;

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

/** Gleba-style active fermentation: activity speeds output but raises contamination; purge is double-edged. */
public class ActiveFermentationTower extends MTEBasicMachine implements IBioMachine, IEnvState {

    private static final int STATE_RUNNING = 1;
    private static final int STATE_FAULT = 2;
    private static final int CONTAMINATION_HALT = com.skyc10.gtnhbiotech.core.BioTechConfig.contamLimit;

    private int machineState = STATE_RUNNING;
    private int lastPurgeMode = 0;
    private int activity = 100;
    private int contamination = 0;
    private int spoiledBuffer = 0;
    private int targetActivity = 80;

    public ActiveFermentationTower(int id, int tier) {
        super(
            id,
            "gtnhbiotech.machine.fermentationtower." + tier,
            "Active Fermentation Tower",
            tier,
            1,
            new String[] { "Activity boosts speed; contamination ruins quality." },
            2,
            1);
    }

    private ActiveFermentationTower(String name, byte tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 1, description, textures, 2, 1);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity te) {
        return new ActiveFermentationTower(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return BioTechRecipeMaps.fermentationRecipes;
    }

    @Override
    public String getMachineId() {
        return "gtnhbiotech.machine.fermentationtower";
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
        nbt.setInteger("bioTargetActivity", targetActivity);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        activity = nbt.hasKey("bioActivity", 3) ? nbt.getInteger("bioActivity") : 100;
        contamination = nbt.hasKey("bioContamination", 3) ? nbt.getInteger("bioContamination") : 0;
        machineState = nbt.hasKey("bioState", 3) ? nbt.getInteger("bioState") : STATE_RUNNING;
        targetActivity = nbt.hasKey("bioTargetActivity", 3)
            ? nbt.getInteger("bioTargetActivity")
            : 80;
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
        // Two-way activity drift toward target (r_A) and contamination coupled to A (k_C).
        int rate = Math.max(1, com.skyc10.gtnhbiotech.core.BioTechConfig.activityRecoverRate);
        int floor = com.skyc10.gtnhbiotech.core.BioTechConfig.activityFloor;
        if (activity < targetActivity) {
            activity = Math.min(targetActivity, activity + rate);
        } else {
            activity = Math.max(floor, Math.max(targetActivity, activity - rate));
        }
        int gain = Math.max(
            1,
            com.skyc10.gtnhbiotech.core.BioTechConfig.contamGain * Math.max(1, activity) / 100);
        contamination = Math.min(CONTAMINATION_HALT, contamination + gain);
        if (contamination >= CONTAMINATION_HALT) {
            spoiledBuffer++;
            mOutputFluid = new FluidStack(BioTechFluids.spoiledSludge, 100);
            // Material conservation: spoilage really consumes the input stack.
            if (getBaseMetaTileEntity().getStackInSlot(0) != null) {
                getBaseMetaTileEntity().decrStackSize(0, 1);
            }
        }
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
        getBaseMetaTileEntity().decrStackSize(getInputSlot(), 1);
        System.arraycopy(output, 0, mOutputItems, 0, Math.min(output.length, mOutputItems.length));
        mEUt = 32;
        mProgresstime = 0;
        mMaxProgresstime = 100;
        return FOUND_AND_SUCCESSFULLY_USED_RECIPE;
    }

    /** Spec-specific output: live ferment fluid, quality follows activity/contamination. */
    protected ItemStack[] produceOutput() {
        int quality = Math.max(10, activity - contamination);
        mOutputFluid = new net.minecraftforge.fluids.FluidStack(BioTechFluids.liveFerment, quality);
        return new ItemStack[] { new ItemStack(BioTechItems.bioProtein, 1) };
    }

}
