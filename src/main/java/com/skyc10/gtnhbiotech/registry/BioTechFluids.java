package com.skyc10.gtnhbiotech.registry;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/** BioTech fluids; keys are the authoritative gtnhbiotech.fluid.<name> form. */
public final class BioTechFluids {

    public static final Fluid spoiledSludge = new Fluid("gtnhbiotech.fluid.sludge.spoiled");
    public static final Fluid liveFerment = new Fluid("gtnhbiotech.fluid.ferment.live");

    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;
        initialized = true;
        if (!FluidRegistry.isFluidRegistered(spoiledSludge)) {
            FluidRegistry.registerFluid(spoiledSludge);
        }
        if (!FluidRegistry.isFluidRegistered(liveFerment)) {
            FluidRegistry.registerFluid(liveFerment);
        }
    }
}
