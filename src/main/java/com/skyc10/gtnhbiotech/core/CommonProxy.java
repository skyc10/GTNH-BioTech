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
        BioTechItems.init();
    }

    public void init(FMLInitializationEvent event) {
        BioTechRecipeMaps.init();
    }

    public void postInit(FMLPostInitializationEvent event) {}
}
