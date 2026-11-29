package com.skyc10.gtnhbiotech.registry;

/**
 * Authoritative MTE id ledger. See reports/tech/framework-spec.md section 3.1.
 * Reserved block: 29000-29999. Never borrow a segment from another theme.
 */
public final class BioTechMTEIDs {

    public static final int RESERVED_MIN = 29000;
    public static final int RESERVED_MAX = 29999;

    // early-bio: 29000-29019 (expansion 29013-29016)
    public static final int EARLY_SEED_CRACKER_LV = 29000;
    public static final int EARLY_SEED_CRACKER_MV = 29001;
    public static final int EARLY_SEED_CRACKER_HV = 29002;
    public static final int EARLY_COMPOST_FERMENTER_ULV = 29003;
    public static final int EARLY_COMPOST_FERMENTER_LV = 29004;
    public static final int EARLY_SEED_SOAKER_ULV = 29005;
    public static final int EARLY_SEED_SOAKER_LV = 29006;
    public static final int EARLY_BREEDING_ACCEL_LV = 29007;
    public static final int EARLY_BREEDING_ACCEL_MV = 29008;
    public static final int EARLY_BREEDING_ACCEL_HV = 29009;
    public static final int EARLY_ENZYME_REFINERY_MV = 29010;
    public static final int EARLY_ENZYME_REFINERY_HV = 29011;
    public static final int EARLY_BIOLEACH_VAT_HV = 29012;
    public static final int EARLY_COMPOST_FERMENTER_MV = 29013;
    public static final int EARLY_ENZYME_REFINERY_ULV = 29014;
    public static final int EARLY_ENZYME_REFINERY_LV = 29015;
    public static final int EARLY_BIOLEACH_VAT_EV = 29016;

    // mid-metallurgy: 29020-29039 (29024 rare-earth adsorber is a signature item)
    public static final int MID_METALLOPHAGE_EV = 29020;
    public static final int MID_METALLOPHAGE_IV = 29021;
    public static final int MID_MICROALGAE_EV = 29022;
    public static final int MID_CATALYST_RECLAIMER_EV = 29023;
    public static final int MID_MICROALGAE_IV = 29025;

    // endgame: 29040-29069 (needs signature for gate-front-load items)
    public static final int END_PERFUSION_LUV = 29040;
    public static final int END_PERFUSION_UV = 29041;
    public static final int END_BIOMINERAL_UHV = 29042;
    public static final int END_BIOMINERAL_UEV = 29043;

    // mechanics: 29070-29099
    public static final int MECH_ACTIVITY_TOWER = 29070;
    public static final int MECH_ENZYME_REGEN = 29071;
    public static final int MECH_THERMAL_REACTOR = 29072;
    public static final int MECH_MICROALGAE = 29073;
    public static final int MECH_BACKPRESSURE_BUFFER = 29074;

    // expansion pool: 29100-29999

    private BioTechMTEIDs() {}
}
