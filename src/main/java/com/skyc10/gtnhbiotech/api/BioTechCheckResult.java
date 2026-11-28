package com.skyc10.gtnhbiotech.api;

/** Assertable recipe/ledger rejection result; never throws on a rule violation. */
public final class BioTechCheckResult {

    public static final BioTechCheckResult OK = new BioTechCheckResult(true, "ok");

    private final boolean success;
    private final String reason;

    private BioTechCheckResult(boolean success, String reason) {
        this.success = success;
        this.reason = reason;
    }

    public static BioTechCheckResult fail(String reason) {
        return new BioTechCheckResult(false, reason);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getReason() {
        return reason;
    }
}
