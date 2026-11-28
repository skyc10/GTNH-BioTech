package com.skyc10.gtnhbiotech.api;

/** Activity / contamination state, persisted in TE NBT, updated at 1 Hz. */
public interface IEnvState {

    int getActivity();

    int getContamination();

    void decay();

    /** mode 1 = light purge (C-30/A-10), mode 2 = deep purge (reset + reseed). */
    void purge(byte mode);

    /** Failed state: contamination reached the cap and production must stop. */
    boolean isFailed();
}
