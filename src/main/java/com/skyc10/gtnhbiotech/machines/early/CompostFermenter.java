package com.skyc10.gtnhbiotech.machines.early;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.skyc10.gtnhbiotech.api.IBioMachine;
import com.skyc10.gtnhbiotech.api.IEnvState;
import com.skyc10.gtnhbiotech.registry.BioTechItems;
import com.skyc10.gtnhbiotech.registry.BioTechRecipeMaps;
import com.skyc10.gtnhbiotech.util.TickPhase;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.recipe.RecipeMap;

/** Phase1 representative machine: organic waste -> nutrient solution + biogas. */
public class CompostFermenter extends MTEBasicMachine implements IBioMachine, IEnvState {

    private static final int CONTAMINATION_FAIL = 100;
    private static final int CONTAMINATION_HALT = com.skyc10.gtnhbiotech.core.BioTechConfig.contamLimit;

    private static final int STATE_RUNNING = 1;
    private static final int STATE_FAULT = 2;

    private int machineState = STATE_RUNNING;
    private int lastPurgeMode = 0;
    private int activity = 100;
    private int contamination = 0;
    private int targetActivity = 100;
    private byte purgeMode = 1;
    private int spoiledBuffer = 0;

    public CompostFermenter(int id, int tier) {
        super(
            id,
            "gtnhbiotech.machine.compostfermenter." + tier,
            "Compost Fermenter",
            tier,
            1,
            new String[] { "Ferments organic waste into nutrient solution." },
            2,
            1);
    }

    private CompostFermenter(String name, byte tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 1, description, textures, 2, 1);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity te) {
        return new CompostFermenter(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return BioTechRecipeMaps.compostRecipes;
    }

    @Override
    public String getMachineId() {
        return "gtnhbiotech.machine.compostfermenter";
    }

    @Override
    public int getMachineTier() {
        return this.mTier;
    }

    @Override
    public int getTickPeriod() {
        // MV (tier 2) and above run heavy work at 0.2 Hz per early-bio contract 17.
        return this.mTier >= 2 ? 100 : 20;
    }

    @Override
    public void onPostTick(IGregTechTileEntity base, long tick) {
        super.onPostTick(base, tick);
        if (base == null || !base.isServerSide()) return;
        int period = getTickPeriod();
        int dim = base.getWorld().provider.dimensionId;
        int phase;
        if (period == 100) {
            phase = TickPhase.phase100(dim, base.getXCoord(), base.getYCoord(), base.getZCoord());
        } else {
            phase = TickPhase.phase20(dim, base.getXCoord(), base.getYCoord(), base.getZCoord());
        }
        if (tick % period == phase) {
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
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        activity = nbt.hasKey("bioActivity", 3) ? nbt.getInteger("bioActivity") : 100;
        contamination = nbt.hasKey("bioContamination", 3) ? nbt.getInteger("bioContamination") : 0;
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
        contamination = Math.min(CONTAMINATION_FAIL, contamination + 1);
        if (contamination >= CONTAMINATION_FAIL) spoiledBuffer++;
    }

    @Override
    public void purge(byte mode) {
        this.purgeMode = mode;
        if (mode == 2) {
            contamination = 0;
            activity = targetActivity;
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

    /** Assertable rejection reason for the contamination failure state. */
    public com.skyc10.gtnhbiotech.api.BioTechCheckResult checkContamination() {
        if (isFailed()) {
            machineState = STATE_FAULT;
            return com.skyc10.gtnhbiotech.api.BioTechCheckResult.fail("CONTAMINATION_HALT");
        }
        return com.skyc10.gtnhbiotech.api.BioTechCheckResult.OK;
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
        if (BioTechItems.bioProtein == null) return new ItemStack[0];
        int count = Math.max(1, activity / 50);
        return new ItemStack[] { new ItemStack(BioTechItems.bioProtein, count) };
    }

}
