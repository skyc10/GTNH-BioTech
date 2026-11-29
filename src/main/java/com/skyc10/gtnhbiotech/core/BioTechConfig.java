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
    // [待测占位] authoritative keys from mechanics.md 10.10 / balance-impl 4.1.1, 4.2
    public static int contamGain = 1;
    public static int activityRecoverRate = 1;
    public static int activityFloor = 0;
    public static int heatIn = 60;
    public static int heatCap = 10;
    public static int heatLoss = 30;
    public static int thermalCrit = 90;
    public static float recycleEta = 0.5f;
    // [待测占位] authoritative keys from balance.md v2.4 section 10.8 / balance-impl v1.3
    public static int resetTemp = 40;
    public static int freshnessLimit = 100;
    public static int freshnessDecayA = 1;
    public static int freshnessDecayC = 1;
    public static int upstreamSourceId = 29070;
    public static int standbyEu = 1;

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
        contamGain = config.getInt("contamGain", "balance.env", 1, 0, 100, "[待测占位] k_C");
        activityRecoverRate = config.getInt("activityRecoverRate", "balance.env", 1, 0, 100, "[待测占位] r_A");
        activityFloor = config.getInt("activityFloor", "balance.env", 0, 0, 100, "[待测占位] activity floor");
        heatIn = config.getInt("heatIn", "balance.thermal", 60, 0, 10000, "[待测占位] Q_in");
        heatCap = config.getInt("heatCap", "balance.thermal", 10, 1, 10000, "[待测占位] heat capacity");
        heatLoss = config.getInt("heatLoss", "balance.thermal", 30, 0, 10000, "[待测占位] Q_out");
        thermalCrit = config.getInt("Tcrit", "balance.thermal", 90, 1, 10000, "[待测占位] runaway threshold");
        recycleEta = config
            .getFloat("recycleEta", "balance.thermal", 0.5f, 0.0f, 1.0f, "[待测占位] waste-heat recovery eta <= 1");
        resetTemp = config.getInt("resetTemp", "balance.thermal", 40, 0, 10000, "[待测占位] T_reset");
        freshnessLimit = config.getInt("freshnessLimit", "balance.logistics", 100, 1, 10000, "[待测占位] freshness limit");
        freshnessDecayA = config.getInt("freshnessDecayA", "balance.logistics", 1, 0, 100, "[待测占位] upstream A weight");
        freshnessDecayC = config.getInt("freshnessDecayC", "balance.logistics", 1, 0, 100, "[待测占位] upstream C weight");
        upstreamSourceId = config
            .getInt("upstreamSourceId", "balance.logistics", 29070, 29000, 29999, "[待测占位] upstream MTE id");
        standbyEu = config.getInt("standbyEu", "balance.logistics", 1, 0, 10000, "[待测占位] buffer standby EU");
        if (config.hasChanged()) config.save();
    }
}
