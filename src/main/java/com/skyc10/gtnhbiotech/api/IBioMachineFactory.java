package com.skyc10.gtnhbiotech.api;

import java.util.function.Supplier;

import gregtech.api.metatileentity.MetaTileEntity;

/** Addon registration entry: every new machine must be assigned an id from the authoritative ledger. */
public interface IBioMachineFactory {

    void register(int mteId, int tier, Supplier<MetaTileEntity> factory);
}
