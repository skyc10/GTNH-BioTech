package com.skyc10.gtnhbiotech.machines.early;

import javax.annotation.Nullable;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.gtnewhorizon.cropsnh.api.ISeedData;
import com.gtnewhorizon.cropsnh.api.ISeedStats;
import com.gtnewhorizon.cropsnh.utility.CropsNHUtils;
import com.skyc10.gtnhbiotech.api.IBioMachine;
import com.skyc10.gtnhbiotech.api.IEnvState;
import com.skyc10.gtnhbiotech.api.ISeedProcessor;
import com.skyc10.gtnhbiotech.registry.BioTechItems;
import com.skyc10.gtnhbiotech.registry.BioTechRecipeMaps;
import com.skyc10.gtnhbiotech.util.TickPhase;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.recipe.RecipeMap;

/** Phase1 representative machine: analyzed seed -> bio-based output (early-bio seed cracker). */
public class SeedCracker extends MTEBasicMachine implements IBioMachine, ISeedProcessor, IEnvState {

    private int activity = 100;
    private int contamination = 0;

    public SeedCracker(int id, int tier) {
        super(
            id,
            "gtnhbiotech.machine.seedcracker.tier." + tier,
            "Seed Cracker",
            tier,
            1,
            new String[] { "Cracks an analyzed crop seed into bio-based materials." },
            2,
            1);
    }

    private SeedCracker(String name, byte tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 1, description, textures, 2, 1);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity te) {
        return new SeedCracker(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return BioTechRecipeMaps.seedCrackingRecipes;
    }

    @Override
    public String getMachineId() {
        return "gtnhbiotech.machine.seedcracker";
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
    @Nullable
    public ISeedData readSeed(ItemStack stack) {
        // analyzedOnly = true: unanalyzed seeds cannot be processed.
        return CropsNHUtils.getSeedData(stack, false, true);
    }

    /** Gain -> output count, narrow bounded mapping (never 31/31/31 direct doubling). */
    @Override
    public ItemStack[] computeOutput(ISeedData seed) {
        if (seed == null || BioTechItems.bioOil == null) return new ItemStack[0];
        ISeedStats stats = seed.getStats();
        int count = 1 + (stats.getGain() / 16);
        return new ItemStack[] { new ItemStack(BioTechItems.bioOil, count) };
    }

    @Override
    public void onPostTick(IGregTechTileEntity base, long tick) {
        super.onPostTick(base, tick);
        if (base == null || !base.isServerSide()) return;
        int phase = TickPhase.phase20(
            base.getWorld().provider.dimensionId, base.getXCoord(), base.getYCoord(), base.getZCoord());
        if (tick % 20 == phase) {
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
        if (activity > 0) activity--;
        contamination = Math.min(100, contamination + 1);
    }
}
