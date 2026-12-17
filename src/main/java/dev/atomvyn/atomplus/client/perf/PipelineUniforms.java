package dev.atomvyn.atomplus.client.perf;

//? if >= 1.21.11 {
public interface PipelineUniforms {
    String[] atomplus$uniformNames();

    int[] atomplus$uniformSlots();

    long atomplus$validatedPass();

    void atomplus$validatedPass(long pass);
}
//?}
