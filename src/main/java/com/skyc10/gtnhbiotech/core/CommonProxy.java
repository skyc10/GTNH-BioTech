package com.skyc10.gtnhbiotech.core;

import com.skyc10.gtnhbiotech.GTNHBioTech;
import com.skyc10.gtnhbiotech.Tags;
import com.skyc10.gtnhbiotech.registry.BioTechItems;
import com.skyc10.gtnhbiotech.registry.BioTechRecipeMaps;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        GTNHBioTech.LOG.info("GTNH BioTech preInit version " + Tags.VERSION);
        BioTechConfig.init(event);
        com.skyc10.gtnhbiotech.registry.BioTechFluids.init();
        try {
            BioTechItems.init();
        } catch (LinkageError e) {
            // Smoke-test server has no GT5U/CropsNH runtime classes; skip MTE registration there.
            GTNHBioTech.LOG.warn("GT5U/CropsNH classes unavailable at runtime; skipping MTE registration", e);
        }
    }

    public void init(FMLInitializationEvent event) {
        try {
            BioTechRecipeMaps.init();
        } catch (LinkageError e) {
            GTNHBioTech.LOG.warn("GT5U classes unavailable at runtime; skipping recipe-map setup", e);
        }
    }

    public void postInit(FMLPostInitializationEvent event) {}
}
