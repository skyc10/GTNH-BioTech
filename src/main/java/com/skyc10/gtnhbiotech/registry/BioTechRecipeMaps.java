package com.skyc10.gtnhbiotech.registry;

import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMapBackend;
import gregtech.api.recipe.RecipeMapBuilder;

/** All BioTech recipe categories live here. Never inject into vanilla maps (hard rule A). */
public final class BioTechRecipeMaps {

    public static final RecipeMap<RecipeMapBackend> seedCrackingRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.seedcracking")
        .maxIO(2, 1, 0, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> compostRecipes = RecipeMapBuilder.of("gtnhbiotech.recipes.compost")
        .maxIO(2, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> soakingRecipes = RecipeMapBuilder.of("gtnhbiotech.recipes.soaking")
        .maxIO(2, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> breedingBoostRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.breedingboost")
        .maxIO(2, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> enzymaticRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.enzymatic")
        .maxIO(2, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> bioleachRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.bioleach")
        .maxIO(2, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> metallophageRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.metallophage")
        .maxIO(2, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> photobioreactorRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.photobioreactor")
        .maxIO(2, 1, 2, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> bioressubstitutionRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.bioressubstitution")
        .maxIO(2, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> fermentationRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.fermentation")
        .maxIO(2, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> bufferPurgeRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.bufferpurge")
        .maxIO(1, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> perfusionRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.perfusion")
        .maxIO(2, 1, 2, 1)
        .build();

    public static final RecipeMap<RecipeMapBackend> enzymeRegenRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.enzymeregen")
        .maxIO(2, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> thermalReactionRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.thermoreaction")
        .maxIO(2, 1, 1, 0)
        .build();

    private BioTechRecipeMaps() {}

    public static void init() {}
}
