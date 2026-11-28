package com.skyc10.gtnhbiotech.api;

/** Activity / contamination state, persisted in TE NBT, updated at 1 Hz. */
public interface IEnvState {

    int getActivity();

    int getContamination();

    void decay();
}
