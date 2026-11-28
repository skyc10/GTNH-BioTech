package com.skyc10.gtnhbiotech.api;

import gregtech.api.recipe.RecipeMap;

/** Common contract for every BioTech machine (framework-spec section 4). */
public interface IBioMachine {

    String getMachineId();

    int getMachineTier();

    RecipeMap<?> getRecipeMap();

    /** 20 = 1 Hz, 100 = 0.2 Hz. */
    int getTickPeriod();
}
