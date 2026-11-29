package com.skyc10.gtnhbiotech.registry;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.skyc10.gtnhbiotech.machines.early.BioleachVat;
import com.skyc10.gtnhbiotech.machines.early.BreedingAccelerator;
import com.skyc10.gtnhbiotech.machines.early.CompostFermenter;
import com.skyc10.gtnhbiotech.machines.early.EnzymeRefinery;
import com.skyc10.gtnhbiotech.machines.early.SeedCracker;
import com.skyc10.gtnhbiotech.machines.early.SeedSoaker;
import com.skyc10.gtnhbiotech.machines.endgame.BiomineralMatrix;
import com.skyc10.gtnhbiotech.machines.endgame.PerfusionBioreactor;
import com.skyc10.gtnhbiotech.machines.mechanism.ActiveFermentationTower;
import com.skyc10.gtnhbiotech.machines.mechanism.AlgaePhotoReactor;
import com.skyc10.gtnhbiotech.machines.mechanism.BackpressureBuffer;
import com.skyc10.gtnhbiotech.machines.mechanism.EnzymeRegenChamber;
import com.skyc10.gtnhbiotech.machines.mechanism.ThermalBioreactor;
import com.skyc10.gtnhbiotech.machines.mid.CatalystReclaimer;
import com.skyc10.gtnhbiotech.machines.mid.MetallophageArray;
import com.skyc10.gtnhbiotech.machines.mid.MicroalgaePhotobioreactor;

import cpw.mods.fml.common.registry.GameRegistry;

public final class BioTechItems {

    public static Item bioOil;
    public static Item bioProtein;
    public static Item bioConcentrate;
    public static Item biomassRefined;
    public static Item biomineralCatalyst;
    public static Item pgmaCatalyst;
    public static Item activeEnzyme;

    public static ItemStack seedCrackerHv;
    public static ItemStack compostFermenterLv;
    public static ItemStack compostFermenterMv;
    public static ItemStack seedSoakerLv;
    public static ItemStack breedingAcceleratorLv;
    public static ItemStack enzymeRefineryMv;
    public static ItemStack enzymeRefineryUlv;
    public static ItemStack enzymeRefineryLv;
    public static ItemStack bioleachVatHv;
    public static ItemStack bioleachVatEv;
    public static ItemStack metallophageEv;
    public static ItemStack metallophageIv;
    public static ItemStack microalgaeEv;
    public static ItemStack microalgaeIv;
    public static ItemStack catalystReclaimerEv;
    public static ItemStack fermentationTower;
    public static ItemStack backpressureBuffer;
    public static ItemStack perfusionReactorLuv;
    public static ItemStack perfusionReactorUv;
    public static ItemStack enzymeRegenChamber;
    public static ItemStack thermalBioreactor;
    public static ItemStack algaePhotoReactor;
    public static ItemStack biomineralMatrix;
    public static ItemStack biomineralMatrixUev;

    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;
        initialized = true;

        bioOil = new Item().setUnlocalizedName("gtnhbiotech.biooil")
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(bioOil, "gtnhbiotech.biooil");

        bioProtein = new Item().setUnlocalizedName("gtnhbiotech.bioprotein")
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(bioProtein, "gtnhbiotech.bioprotein");

        bioConcentrate = new Item().setUnlocalizedName("gtnhbiotech.biopgmconcentrate")
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(bioConcentrate, "gtnhbiotech.biopgmconcentrate");

        biomassRefined = new Item().setUnlocalizedName("gtnhbiotech.item.biomass.refined")
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(biomassRefined, "gtnhbiotech.item.biomass.refined");

        biomineralCatalyst = new Item().setUnlocalizedName("gtnhbiotech.item.biomineralcatalyst")
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(biomineralCatalyst, "gtnhbiotech.item.biomineralcatalyst");

        pgmaCatalyst = new Item().setUnlocalizedName("gtnhbiotech.item.biocatalyst.pgmanalog")
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(pgmaCatalyst, "gtnhbiotech.item.biocatalyst.pgmanalog");

        activeEnzyme = new Item().setUnlocalizedName("gtnhbiotech.item.enzyme.active")
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(activeEnzyme, "gtnhbiotech.item.enzyme.active");

        // Constructing an MTE with an id registers it with GregTech (framework-spec 3.1).
        seedCrackerHv = new SeedCracker(BioTechMTEIDs.EARLY_SEED_CRACKER_HV, 3).getStackForm(1L);
        compostFermenterLv = new CompostFermenter(BioTechMTEIDs.EARLY_COMPOST_FERMENTER_LV, 1).getStackForm(1L);
        compostFermenterMv = new CompostFermenter(BioTechMTEIDs.EARLY_COMPOST_FERMENTER_MV, 2).getStackForm(1L);
        seedSoakerLv = new SeedSoaker(BioTechMTEIDs.EARLY_SEED_SOAKER_LV, 1).getStackForm(1L);
        breedingAcceleratorLv = new BreedingAccelerator(BioTechMTEIDs.EARLY_BREEDING_ACCEL_LV, 1).getStackForm(1L);
        enzymeRefineryMv = new EnzymeRefinery(BioTechMTEIDs.EARLY_ENZYME_REFINERY_MV, 2).getStackForm(1L);
        enzymeRefineryUlv = new EnzymeRefinery(BioTechMTEIDs.EARLY_ENZYME_REFINERY_ULV, 0).getStackForm(1L);
        enzymeRefineryLv = new EnzymeRefinery(BioTechMTEIDs.EARLY_ENZYME_REFINERY_LV, 1).getStackForm(1L);
        bioleachVatHv = new BioleachVat(BioTechMTEIDs.EARLY_BIOLEACH_VAT_HV, 3).getStackForm(1L);
        bioleachVatEv = new BioleachVat(BioTechMTEIDs.EARLY_BIOLEACH_VAT_EV, 4).getStackForm(1L);
        metallophageEv = new MetallophageArray(BioTechMTEIDs.MID_METALLOPHAGE_EV, 4).getStackForm(1L);
        metallophageIv = new MetallophageArray(BioTechMTEIDs.MID_METALLOPHAGE_IV, 5).getStackForm(1L);
        microalgaeEv = new MicroalgaePhotobioreactor(BioTechMTEIDs.MID_MICROALGAE_EV, 4).getStackForm(1L);
        microalgaeIv = new MicroalgaePhotobioreactor(BioTechMTEIDs.MID_MICROALGAE_IV, 5).getStackForm(1L);
        catalystReclaimerEv = new CatalystReclaimer(BioTechMTEIDs.MID_CATALYST_RECLAIMER_EV, 4).getStackForm(1L);
        fermentationTower = new ActiveFermentationTower(BioTechMTEIDs.MECH_ACTIVITY_TOWER, 3).getStackForm(1L);
        backpressureBuffer = new BackpressureBuffer(BioTechMTEIDs.MECH_BACKPRESSURE_BUFFER, 3).getStackForm(1L);
        perfusionReactorLuv = new PerfusionBioreactor(BioTechMTEIDs.END_PERFUSION_LUV, 6).getStackForm(1L);
        perfusionReactorUv = new PerfusionBioreactor(BioTechMTEIDs.END_PERFUSION_UV, 7).getStackForm(1L);
        enzymeRegenChamber = new EnzymeRegenChamber(BioTechMTEIDs.MECH_ENZYME_REGEN, 3).getStackForm(1L);
        thermalBioreactor = new ThermalBioreactor(BioTechMTEIDs.MECH_THERMAL_REACTOR, 3).getStackForm(1L);
        algaePhotoReactor = new AlgaePhotoReactor(BioTechMTEIDs.MECH_MICROALGAE, 3).getStackForm(1L);
        biomineralMatrix = new BiomineralMatrix(BioTechMTEIDs.END_BIOMINERAL_UHV, 8).getStackForm(1L);
        biomineralMatrixUev = new BiomineralMatrix(BioTechMTEIDs.END_BIOMINERAL_UEV, 9).getStackForm(1L);
    }
}
