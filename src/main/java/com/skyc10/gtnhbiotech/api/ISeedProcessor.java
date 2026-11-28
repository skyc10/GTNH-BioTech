package com.skyc10.gtnhbiotech.api;

import javax.annotation.Nullable;

import com.gtnewhorizon.cropsnh.api.ISeedData;

import net.minecraft.item.ItemStack;

/** Machine that consumes an analyzed CropsNH seed and produces bio-based items. */
public interface ISeedProcessor {

    @Nullable
    ISeedData readSeed(ItemStack stack);

    ItemStack[] computeOutput(ISeedData data);
}
