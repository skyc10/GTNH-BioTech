package com.skyc10.gtnhbiotech.registry;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.skyc10.gtnhbiotech.machines.early.CompostFermenter;
import com.skyc10.gtnhbiotech.machines.early.SeedCracker;

import cpw.mods.fml.common.registry.GameRegistry;

public final class BioTechItems {

    public static Item bioOil;
    public static Item bioProtein;

    public static ItemStack seedCrackerHv;
    public static ItemStack compostFermenterLv;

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

        // Constructing an MTE with an id registers it with GregTech (framework-spec 3.1).
        seedCrackerHv = new SeedCracker(BioTechMTEIDs.EARLY_SEED_CRACKER_HV, 3).getStackForm(1L);
        compostFermenterLv = new CompostFermenter(BioTechMTEIDs.EARLY_COMPOST_FERMENTER_LV, 1).getStackForm(1L);
    }
}
