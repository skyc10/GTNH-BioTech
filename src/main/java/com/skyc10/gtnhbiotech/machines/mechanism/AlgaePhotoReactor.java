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

/** Thermal inertia: algae overshoot faults; waste algae recycles below input. */
public class AlgaePhotoReactor extends MTEBasicMachine implements IBioMachine, IEnvState {

    private static final int STATE_RUNNING = 1;
    private static final int STATE_FAULT = 2;
    private static final int CONTAMINATION_HALT = com.skyc10.gtnhbiotech.core.BioTechConfig.contamLimit;

    private int machineState = STATE_RUNNING;
    private int lastPurgeMode = 0;
    private int activity = 100;
    private int contamination = 0;
    private int spoiledBuffer = 0;
    private int algae = 50;
    private int lightPhase = 0;

    public AlgaePhotoReactor(int id, int tier) {
        super(
            id,
            "gtnhbiotech.machine.microalgae." + tier,
            "Microalgae Photobioreactor",
            tier,
            1,
            new String[] { "Microalgae: truly needs CO2/ammonia exhaust; no feed means no biomass." },
            2,
            1);
    }

    private AlgaePhotoReactor(String name, byte tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 1, description, textures, 2, 1);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity te) {
        return new AlgaePhotoReactor(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return BioTechRecipeMaps.algaePhotoRecipes;
    }

    @Override
    public String getMachineId() {
        return "gtnhbiotech.machine.microalgae";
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
        nbt.setInteger("bioAlgae", algae);
        nbt.setInteger("bioLightPhase", lightPhase);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        activity = nbt.hasKey("bioActivity", 3) ? nbt.getInteger("bioActivity") : 100;
        contamination = nbt.hasKey("bioContamination", 3) ? nbt.getInteger("bioContamination") : 0;
        machineState = nbt.hasKey("bioState", 3) ? nbt.getInteger("bioState") : STATE_RUNNING;
        algae = nbt.hasKey("bioAlgae", 3) ? nbt.getInteger("bioAlgae") : 50;
        lightPhase = nbt.hasKey("bioLightPhase", 3) ? nbt.getInteger("bioLightPhase") : 0;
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
        lightPhase = (lightPhase + 1) % 4;
        algae = Math.max(0, algae - 1);
        if (algae == 0) {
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
            algae = 50;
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
        // Hard assertion: no CO2/ammonia feed means no biomass (TC-DEPTH-01-A).
        net.minecraftforge.fluids.FluidStack gas = getFillableStack();
        if (gas == null || gas.amount < 10) return DID_NOT_FIND_RECIPE;
        if (!gas.isFluidEqual(new net.minecraftforge.fluids.FluidStack(BioTechFluids.co2Bio, 1))
            && !gas.isFluidEqual(new net.minecraftforge.fluids.FluidStack(BioTechFluids.ammoniaBio, 1))) {
            return DID_NOT_FIND_RECIPE;
        }
        gas.amount -= 10;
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
        if (BioTechItems.biomassRefined == null) return new ItemStack[0];
        int lightFactor = lightPhase >= 2 ? 2 : 1;
        int count = Math.max(1, algae * lightFactor / 50);
        return new ItemStack[] { new ItemStack(BioTechItems.biomassRefined, count) };
    }

}
