package com.skyc10.gtnhbiotech.core;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Authoritative config keys; defaults are design targets, not measured values. */
public final class BioTechConfig {

    public static int perfusionFlowRate = 10;
    public static int perfusionWasteRatio = 10;
    public static int purgeMode = 0;
    public static int crystalRate = 2;
    public static int defectBase = 1;
    public static int lifeBase = 100;
    public static int lifeDefectK = 2;

    private BioTechConfig() {}

    public static void init(FMLPreInitializationEvent event) {
        File file = event.getSuggestedConfigurationFile();
        Configuration config = new Configuration(file);
        config.load();
        perfusionFlowRate = config.getInt("flowRate", "balance.perfusion", 10, 1, 25, "Perfusion flow rate (target)");
        perfusionWasteRatio = config.getInt("wasteRatio", "balance.perfusion", 10, 0, 50, "Waste ratio (target)");
        purgeMode = config.getInt("purgeMode", "balance.env", 0, 0, 2, "Purge trigger: 0 off, 1 light, 2 deep");
        crystalRate = config.getInt("crystalRate", "balance.biomineral", 2, 1, 20, "Crystal rate (target)");
        defectBase = config.getInt("defectBase", "balance.biomineral", 1, 0, 10, "Defect base (target)");
        lifeBase = config.getInt("lifeBase", "balance.biomineral", 100, 10, 1000, "Base lifetime (target)");
        lifeDefectK = config.getInt("lifeDefectK", "balance.biomineral", 2, 0, 20, "Lifetime defect factor (target)");
        if (config.hasChanged()) config.save();
    }
}
