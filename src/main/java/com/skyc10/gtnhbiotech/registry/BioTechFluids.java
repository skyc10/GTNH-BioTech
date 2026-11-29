package com.skyc10.gtnhbiotech.registry;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/** BioTech fluids; keys are the authoritative gtnhbiotech.fluid.<name> form. */
public final class BioTechFluids {

    public static final Fluid spoiledSludge = new Fluid("gtnhbiotech.fluid.sludge.spoiled");
    public static final Fluid liveFerment = new Fluid("gtnhbiotech.fluid.ferment.live");
    public static final Fluid co2Bio = new Fluid("gtnhbiotech.fluid.gas.co2bio");
    public static final Fluid ammoniaBio = new Fluid("gtnhbiotech.fluid.gas.ammonia");
    public static final Fluid charResidue = new Fluid("gtnhbiotech.fluid.residue.char");
    public static final Fluid lowSteam = new Fluid("gtnhbiotech.fluid.steam.low");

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
        if (!FluidRegistry.isFluidRegistered(co2Bio)) FluidRegistry.registerFluid(co2Bio);
        if (!FluidRegistry.isFluidRegistered(ammoniaBio)) FluidRegistry.registerFluid(ammoniaBio);
        if (!FluidRegistry.isFluidRegistered(charResidue)) FluidRegistry.registerFluid(charResidue);
        if (!FluidRegistry.isFluidRegistered(lowSteam)) FluidRegistry.registerFluid(lowSteam);
    }
}
