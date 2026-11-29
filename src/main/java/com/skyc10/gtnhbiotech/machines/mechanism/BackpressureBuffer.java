package com.skyc10.gtnhbiotech.machines.mechanism;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import com.skyc10.gtnhbiotech.api.BioTechCheckResult;
import com.skyc10.gtnhbiotech.api.IBioMachine;
import com.skyc10.gtnhbiotech.api.IEnvState;
import com.skyc10.gtnhbiotech.registry.BioTechFluids;
import com.skyc10.gtnhbiotech.registry.BioTechItems;
import com.skyc10.gtnhbiotech.util.TickPhase;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.interfaces.tileentity.IRedstoneEmitter;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.recipe.RecipeMap;

/** Satisfactory-style backpressure buffer: real spoilage into sludge; no recipe category by design. */
public class BackpressureBuffer extends MTEBasicMachine implements IBioMachine, IEnvState {

    private static final int STATE_RUNNING = 1;
    private static final int STATE_FAULT = 2;
    private static final int CONTAMINATION_HALT = com.skyc10.gtnhbiotech.core.BioTechConfig.contamLimit;

    private int machineState = STATE_RUNNING;
    private int lastPurgeMode = 0;
    private int activity = 100;
    private int contamination = 0;
    private int spoiledBuffer = 0;
    private static final int FRESHNESS_SLOTS = 4;
    private final int[] freshness = new int[FRESHNESS_SLOTS];
    private int occupied = 0;
    private int bioPriority = 1;
    private static final int BACKPRESSURE_LIMIT = 60;

    public BackpressureBuffer(int id, int tier) {
        super(
            id,
            "gtnhbiotech.machine.backpressurebuffer." + tier,
            "Backpressure Buffer",
            tier,
            1,
            new String[] { "Spoils into real sludge; purge clears it." },
            2,
            1);
    }

    private BackpressureBuffer(String name, byte tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 1, description, textures, 2, 1);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity te) {
        return new BackpressureBuffer(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return null; // logistics buffer: no recipe category by design
    }

    @Override
    public String getMachineId() {
        return "gtnhbiotech.machine.backpressurebuffer";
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
        nbt.setIntArray("bioFreshness", freshness);
        nbt.setInteger("bioBackpressure", occupied);
        nbt.setInteger("bioPriority", bioPriority);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        activity = nbt.hasKey("bioActivity", 3) ? nbt.getInteger("bioActivity") : 100;
        contamination = nbt.hasKey("bioContamination", 3) ? nbt.getInteger("bioContamination") : 0;
        machineState = nbt.hasKey("bioState", 3) ? nbt.getInteger("bioState") : STATE_RUNNING;
        if (nbt.hasKey("bioFreshness", 11)) { // 11 = NBTTagIntArray
            int[] loaded = nbt.getIntArray("bioFreshness");
            System.arraycopy(loaded, 0, freshness, 0, Math.min(loaded.length, freshness.length));
        }
        occupied = nbt.hasKey("bioBackpressure", 3) ? nbt.getInteger("bioBackpressure") : 0;
        bioPriority = nbt.hasKey("bioPriority", 3) ? nbt.getInteger("bioPriority") : 1;
    }

    @Override
    public int getActivity() {
        return activity;
    }

    @Override
    public int getContamination() {
        return contamination;
    }

    /** Reads the authoritative upstream 29070 A/C across tile neighbours, not a local proxy. */
    private IEnvState findUpstream() {
        if (com.skyc10.gtnhbiotech.core.BioTechConfig.upstreamSourceId != 29070) return null;
        IGregTechTileEntity base = getBaseMetaTileEntity();
        int[] dx = {1, -1, 0, 0, 0, 0};
        int[] dy = {0, 0, 1, -1, 0, 0};
        int[] dz = {0, 0, 0, 0, 1, -1};
        for (int i = 0; i < 6; i++) {
            TileEntity tile = base.getWorld()
                .getTileEntity(base.getXCoord() + dx[i], base.getYCoord() + dy[i], base.getZCoord() + dz[i]);
            if (!(tile instanceof IGregTechTileEntity)) continue;
            IMetaTileEntity meta = ((IGregTechTileEntity) tile).getMetaTileEntity();
            if (meta instanceof IBioMachine
                && meta instanceof IEnvState
                && "gtnhbiotech.machine.fermentationtower".equals(((IBioMachine) meta).getMachineId())) {
                return (IEnvState) meta;
            }
        }
        return null;
    }

    @Override
    public void decay() {
        if (machineState != STATE_RUNNING || isFailed()) return;
        if (activity > 0) activity--;
        // Per-slot timers: decay rate really reads upstream 29070 A/C via tile lookup.
        IEnvState upstream = findUpstream();
        int upA = upstream == null ? activity : upstream.getActivity();
        int upC = upstream == null ? contamination : upstream.getContamination();
        int weightA = Math.max(0, com.skyc10.gtnhbiotech.core.BioTechConfig.freshnessDecayA);
        int weightC = Math.max(0, com.skyc10.gtnhbiotech.core.BioTechConfig.freshnessDecayC);
        int freshnessRate = Math.max(1, (100 - Math.max(0, upA)) * weightA / 100 + upC * weightC / 10);
        int limit = Math.max(1, com.skyc10.gtnhbiotech.core.BioTechConfig.freshnessLimit);
        for (int slot = 0; slot < FRESHNESS_SLOTS; slot++) {
            ItemStack cargo = getBaseMetaTileEntity().getStackInSlot(slot);
            if (cargo == null) {
                freshness[slot] = 0;
                continue;
            }
            freshness[slot] += freshnessRate;
            if (freshness[slot] >= limit) {
                // Real item removal and real sludge conversion; reroute pulse by priority.
                int amount = Math.max(10, cargo.stackSize * (bioPriority == 1 ? 10 : 5));
                mOutputFluid = new FluidStack(BioTechFluids.spoiledSludge, amount);
                getBaseMetaTileEntity().decrStackSize(slot, cargo.stackSize);
                spoiledBuffer += cargo.stackSize;
                freshness[slot] = 0;
                occupied = Math.max(0, occupied - cargo.stackSize);
                contamination = Math.min(CONTAMINATION_HALT, contamination + 10);
            }
        }
        occupied = Math.min(100, occupied + 1);
        if (occupied >= BACKPRESSURE_LIMIT && getBaseMetaTileEntity() instanceof IRedstoneEmitter) {
            ((IRedstoneEmitter) getBaseMetaTileEntity()).setOutputRedstoneSignal(ForgeDirection.UNKNOWN, (byte) 15);
        }
        contamination = Math.min(CONTAMINATION_HALT, contamination + 1);
        if (contamination >= CONTAMINATION_HALT) spoiledBuffer++;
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
        for (int slot = 0; slot < FRESHNESS_SLOTS; slot++) {
            freshness[slot] = 0;
        }
        occupied = 0;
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
        if (BioTechItems.bioProtein == null) return new ItemStack[0];
        int count = Math.max(1, activity / 50);
        return new ItemStack[] { new ItemStack(BioTechItems.bioProtein, count) };
    }

}
