package com.skyc10.gtnhbiotech.api;

/** Machine that consumes the world-level bio budget; check and consume must be atomic. */
public interface IBudgetSink {

    boolean tryConsume(long amount);
}
