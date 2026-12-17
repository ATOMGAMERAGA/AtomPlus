package dev.atomvyn.atomplus.client.perf;

//? if >= 1.21.11 {
public interface ShaderIncludesDigest {
    byte[] atomplus$includesDigest();

    void atomplus$setIncludesDigest(byte[] digest);
}
//?}
