package com.skyc10.gtnhbiotech.api;

/** Controlled extension point: changes probability distribution only, never writes 3D stats directly. */
public interface IBreedingModifier {

    void applyModifier();

    int getBoostedTier();
}
