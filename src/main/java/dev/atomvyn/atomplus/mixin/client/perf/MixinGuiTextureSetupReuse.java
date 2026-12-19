package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TextureSetup.class)
public abstract class MixinGuiTextureSetupReuse {

    @Unique
    private static final TextureSetup[] atomplus$setups = new TextureSetup[8];
    @Unique
    private static int atomplus$lastHit;
    @Unique
    private static int atomplus$nextSlot;

    @WrapMethod(method = "singleTextureWithLightmap")
    private static TextureSetup atomplus$inline$reuseLastSetup(GpuTextureView texture, GpuSampler sampler, Operation<TextureSetup> original) {

        //? if >= 26.1 {
        GpuTextureView lightmap = Minecraft.getInstance().gameRenderer.lightmap();
        //?} else {
        /*GpuTextureView lightmap = Minecraft.getInstance().gameRenderer.lightTexture().getTextureView();
        *///?}
        GpuSampler lightmapSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        TextureSetup[] setups = atomplus$setups;
        int start = atomplus$lastHit;

        for (int i = 0; i < setups.length; i++) {
            int slot = (start + i) & (setups.length - 1);
            TextureSetup cached = setups[slot];
            if (cached != null && cached.texure0() == texture && cached.sampler0() == sampler && cached.texure2() == lightmap && cached.sampler2() == lightmapSampler) {
                atomplus$lastHit = slot;
                return cached;
            }
        }

        TextureSetup setup = original.call(texture, sampler);

        atomplus$store(setup);

        return setup;
    }

    @Unique
    private static void atomplus$store(TextureSetup setup) {
        TextureSetup[] setups = atomplus$setups;
        int slot = atomplus$nextSlot;
        setups[slot] = setup;
        atomplus$lastHit = slot;
        atomplus$nextSlot = (slot + 1) & (setups.length - 1);
    }
}
//?}
