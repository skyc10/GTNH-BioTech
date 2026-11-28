package com.skyc10.gtnhbiotech.registry;

/**
 * Authoritative MTE id ledger. See reports/tech/framework-spec.md section 3.1.
 * Reserved block: 29000-29999. Never borrow a segment from another theme.
 */
public final class BioTechMTEIDs {

    public static final int RESERVED_MIN = 29000;
    public static final int RESERVED_MAX = 29999;

    // early-bio: 29000-29019
    public static final int EARLY_SEED_CRACKER_HV = 29000;
    public static final int EARLY_COMPOST_FERMENTER_LV = 29001;

    // mid-metallurgy: 29020-29039
    public static final int MID_METALLOPHAGE_EV = 29020;
    public static final int MID_METALLOPHAGE_IV = 29021;
    public static final int MID_MICROALGAE_EV = 29022;

    // endgame: 29040-29069
    // mechanics: 29070-29099
    public static final int MECH_ACTIVITY_TOWER = 29070;
    public static final int MECH_ENZYME_REGEN = 29071;
    public static final int MECH_THERMAL_REACTOR = 29072;
    public static final int MECH_MICROALGAE = 29073;
    public static final int MECH_BACKPRESSURE_BUFFER = 29074;

    // expansion pool: 29100-29999

    private BioTechMTEIDs() {}
}
