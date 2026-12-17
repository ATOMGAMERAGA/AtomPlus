package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 {
import net.minecraft.client.renderer.ShaderManager;
import dev.atomvyn.atomplus.client.perf.ShaderIncludesDigest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ShaderManager.Configs.class)
public abstract class MixinShaderConfigsIncludesDigest implements ShaderIncludesDigest {
    @Unique
    private volatile byte[] atomplus$includesDigest;

    @Override
    public byte[] atomplus$includesDigest() {
        return this.atomplus$includesDigest;
    }

    @Override
    public void atomplus$setIncludesDigest(byte[] digest) {
        this.atomplus$includesDigest = digest;
    }
}
//?}
