package com.skyc10.gtnhbiotech.machines.early;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.skyc10.gtnhbiotech.api.IBioMachine;
import com.skyc10.gtnhbiotech.api.IBreedingModifier;
import com.skyc10.gtnhbiotech.registry.BioTechItems;
import com.skyc10.gtnhbiotech.registry.BioTechRecipeMaps;
import com.skyc10.gtnhbiotech.util.TickPhase;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.recipe.RecipeMap;

/** Breeding accelerator: controlled extension of CropBreederBackend via probability bias only. */
public class BreedingAccelerator extends MTEBasicMachine implements IBioMachine, IBreedingModifier {

    private int boostedTier = 1;

    public BreedingAccelerator(int id, int tier) {
        super(
            id,
            "gtnhbiotech.machine.breedingaccelerator." + tier,
            "Breeding Accelerator",
            tier,
            1,
            new String[] { "Improves breeding hit rate without direct stat writes." },
            2,
            1);
    }

    private BreedingAccelerator(String name, byte tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 1, description, textures, 2, 1);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity te) {
        return new BreedingAccelerator(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return BioTechRecipeMaps.breedingBoostRecipes;
    }

    @Override
    public String getMachineId() {
        return "gtnhbiotech.machine.breedingaccelerator";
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
    public void applyModifier() {
        boostedTier = Math.min(28, boostedTier + 1); // soft cap 28
    }

    @Override
    public int getBoostedTier() {
        return boostedTier;
    }

    @Override
    public void onPostTick(IGregTechTileEntity base, long tick) {
        super.onPostTick(base, tick);
        if (base == null || !base.isServerSide()) return;
        int phase = TickPhase
            .phase20(base.getWorld().provider.dimensionId, base.getXCoord(), base.getYCoord(), base.getZCoord());
        if (tick % 20 == phase) markDirty();
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        nbt.setInteger("bioBoostedTier", boostedTier);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        boostedTier = nbt.hasKey("bioBoostedTier", 3) ? nbt.getInteger("bioBoostedTier") : 1;
    }

    /** Wires production into MTEBasicMachine's recipe pipeline (review section 29). */
    @Override
    public int checkRecipe(boolean skipOC) {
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
        int count = 1;
        return new ItemStack[] { new ItemStack(BioTechItems.bioProtein, count) };
    }

}
