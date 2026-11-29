package com.skyc10.gtnhbiotech.core;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Authoritative config keys; defaults are design targets, not measured values. */
public final class BioTechConfig {

    public static int perfusionFlowRate = 10;
    public static int perfusionWasteRatio = 10;
    public static int purgeMode = 0;
    public static int contamLimit = 90;
    public static int crystalRate = 2;
    public static int defectBase = 1;
    public static int lifeBase = 100;
    public static int lifeDefectK = 2;
    public static float catalystValueRatio = 0.8f;
    public static int catalystLifeDecay = 2;
    // [待测占位] S_cap[j] = ceil(C0_j * (1 + tau * v)); tier v reserved for measured data.
    public static int supplyCapBase = 10000;
    public static float supplyCapTierTau = 0.0f;

    private BioTechConfig() {}

    public static void init(FMLPreInitializationEvent event) {
        File file = event.getSuggestedConfigurationFile();
        Configuration config = new Configuration(file);
        config.load();
        perfusionFlowRate = config.getInt("flowRate", "balance.perfusion", 10, 1, 25, "Perfusion flow rate (target)");
        perfusionWasteRatio = config.getInt("wasteRatio", "balance.perfusion", 10, 0, 50, "Waste ratio (target)");
        purgeMode = config.getInt("purgeMode", "balance.env", 0, 0, 2, "Purge trigger: 0 off, 1 light, 2 deep");
        contamLimit = config.getInt("contamLimit", "balance.env", 90, 1, 100, "Contamination halt threshold (target)");
        crystalRate = config.getInt("crystalRate", "balance.biomineral", 2, 1, 20, "Crystal rate (target)");
        defectBase = config.getInt("defectBase", "balance.biomineral", 1, 0, 10, "Defect base (target)");
        lifeBase = config.getInt("lifeBase", "balance.biomineral", 100, 10, 1000, "Base lifetime (target)");
        lifeDefectK = config.getInt("lifeDefectK", "balance.biomineral", 2, 0, 20, "Lifetime defect factor (target)");
        catalystValueRatio = config.getFloat(
            "catalystValueRatio",
            "balance.map",
            0.8f,
            0.01f,
            0.99f,
            "Regenerated catalyst value vs original (target)");
        catalystLifeDecay = config.getInt("catalystLifeDecay", "balance.map", 2, 1, 50, "Life lost per regeneration");
        supplyCapBase = config.getInt(
            "supplyCapBase",
            "balance.gate",
            10000,
            1,
            Integer.MAX_VALUE,
            "[待测占位] S cap base C0_j, not a measured value");
        supplyCapTierTau = config.getFloat(
            "supplyCapTierTau",
            "balance.gate",
            0.0f,
            0.0f,
            10.0f,
            "[待测占位] tier relaxation tau, not a measured value");
        if (config.hasChanged()) config.save();
    }
}
