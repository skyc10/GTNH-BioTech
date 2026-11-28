package com.skyc10.gtnhbiotech.machines.early;

import javax.annotation.Nullable;

import com.gtnewhorizon.cropsnh.api.ISeedData;
import com.gtnewhorizon.cropsnh.utility.CropsNHUtils;
import com.skyc10.gtnhbiotech.api.IBioMachine;
import com.skyc10.gtnhbiotech.api.IEnvState;
import com.skyc10.gtnhbiotech.api.ISeedProcessor;
import com.skyc10.gtnhbiotech.registry.BioTechRecipeMaps;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.recipe.RecipeMap;
import net.minecraft.item.ItemStack;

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

    @Override
    public ItemStack[] computeOutput(ISeedData data) {
        // Phase1 skeleton: outputs will be registered in BioTechRecipeMaps in the next iteration.
        return new ItemStack[0];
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
