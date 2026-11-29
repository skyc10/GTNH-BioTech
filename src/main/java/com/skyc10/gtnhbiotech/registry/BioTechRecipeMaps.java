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

    public static final RecipeMap<RecipeMapBackend> algaePhotoRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.algaephoto")
        .maxIO(2, 1, 2, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> biomineralRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.biomineral")
        .maxIO(2, 1, 1, 0)
        .build();

    public static final RecipeMap<RecipeMapBackend> catalystReclaimRecipes = RecipeMapBuilder
        .of("gtnhbiotech.recipes.catalystreclaim")
        .maxIO(2, 1, 1, 0)
        .build();

    private BioTechRecipeMaps() {}

    /** Registers one baseline recipe per category (values are placeholders, not measured). */
    public static void init() {
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(seedCrackingRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .duration(100)
            .eut(32)
            .addTo(compostRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(soakingRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(breedingBoostRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(enzymaticRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioConcentrate))
            .duration(100)
            .eut(32)
            .addTo(bioleachRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioConcentrate))
            .duration(100)
            .eut(32)
            .addTo(metallophageRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(photobioreactorRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioConcentrate))
            .duration(100)
            .eut(32)
            .addTo(bioressubstitutionRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(fermentationRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(bufferPurgeRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(perfusionRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(enzymeRegenRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(thermalReactionRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .duration(100)
            .eut(32)
            .addTo(algaePhotoRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(new net.minecraft.item.ItemStack(BioTechItems.bioOil))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.bioConcentrate))
            .duration(100)
            .eut(32)
            .addTo(biomineralRecipes);
        gregtech.api.enums.GTValues.RA.stdBuilder()
            .itemInputs(
                new net.minecraft.item.ItemStack(BioTechItems.bioOil),
                new net.minecraft.item.ItemStack(BioTechItems.bioProtein))
            .itemOutputs(new net.minecraft.item.ItemStack(BioTechItems.pgmaCatalyst))
            .duration(150)
            .eut(48)
            .addTo(catalystReclaimRecipes);
    }
}
