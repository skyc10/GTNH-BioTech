package com.skyc10.gtnhbiotech.machines.early;

import com.skyc10.gtnhbiotech.api.IBioMachine;
import com.skyc10.gtnhbiotech.api.IEnvState;
import com.skyc10.gtnhbiotech.registry.BioTechRecipeMaps;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.recipe.RecipeMap;

/** Phase1 representative machine: organic waste -> nutrient solution + biogas. */
public class CompostFermenter extends MTEBasicMachine implements IBioMachine, IEnvState {

    private int activity = 100;
    private int contamination = 0;

    public CompostFermenter(int id, int tier) {
        super(
            id,
            "gtnhbiotech.machine.compostfermenter.tier." + tier,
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
        return 20;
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
    }
}
