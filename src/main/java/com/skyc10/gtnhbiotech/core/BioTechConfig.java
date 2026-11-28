package com.skyc10.gtnhbiotech.core;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Authoritative config keys; defaults are design targets, not measured values. */
public final class BioTechConfig {

    public static int perfusionFlowRate = 10;
    public static int perfusionWasteRatio = 10;

    private BioTechConfig() {}

    public static void init(FMLPreInitializationEvent event) {
        File file = event.getSuggestedConfigurationFile();
        Configuration config = new Configuration(file);
        config.load();
        perfusionFlowRate = config.getInt("flowRate", "balance.perfusion", 10, 1, 25, "Perfusion flow rate (target)");
        perfusionWasteRatio = config.getInt("wasteRatio", "balance.perfusion", 10, 0, 50, "Waste ratio (target)");
        if (config.hasChanged()) config.save();
    }
}
