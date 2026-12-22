package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.11 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//? if >= 26.2 {
import com.mojang.blaze3d.systems.SamplerCache;
//?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
*///?}
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
//? if >= 26.2
import dev.atomvyn.atomplus.client.perf.TextureList;
//? if < 26.4
//import dev.atomvyn.atomplus.client.perf.TextureManagerVersion;
import java.util.List;
import java.util.Map;
//? if >= 26.2
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup;
//? if >= 26.4 {
import net.minecraft.client.renderer.texture.TextureHandle;
//?} else {
/*import net.minecraft.client.renderer.texture.AbstractTexture;
*///?}
import net.minecraft.client.renderer.texture.TextureManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(RenderSetup.class)
public abstract class MixinRenderTypeTextures {

    @Shadow
    @Final
    Map<String, Object> textures;

    @Shadow
    @Final
    boolean useLightmap;

    @Shadow
    @Final
    boolean useOverlay;

    @Unique
    private /*? if >= 26.2 {*/TextureList/*?} else {*//*Map<String, RenderSetup.TextureAndSampler>*//*?}*/ atomplus$prepared;

    @Unique
    private String[] atomplus$names;

    @Unique
    private RenderSetupBindingAccessor[] atomplus$bindings;

    //? if < 26.4 {
    /*@Unique
    private AbstractTexture[] atomplus$textures;

    @Unique
    private TextureManager atomplus$texturesOwner;

    @Unique
    private int atomplus$texturesVersion;
    *///?}

    //? if >= 26.2 {
    @WrapMethod(method = "prepareTextures")
    private List<PreparedRenderType.Texture> atomplus$reuseTextures(TextureManager textureManager, SamplerCache samplerCache, GpuTextureView overlayTexture, GpuTextureView lightmapTexture, Operation<List<PreparedRenderType.Texture>> original) {

        if (this.textures.isEmpty() && !this.useOverlay && !this.useLightmap)
            return original.call(textureManager, samplerCache, overlayTexture, lightmapTexture);

        if (this.atomplus$names == null)
            this.atomplus$readBindings();

        TextureList prepared = this.atomplus$prepared;

        if (prepared != null && this.atomplus$matches(prepared, textureManager, samplerCache, overlayTexture, lightmapTexture))
            return prepared;

        prepared = new TextureList(original.call(textureManager, samplerCache, overlayTexture, lightmapTexture).toArray(PreparedRenderType.Texture[]::new));
        this.atomplus$prepared = prepared;

        return prepared;
    }

    //?}

    @Unique
    private void atomplus$readBindings() {
        String[] names = new String[this.textures.size()];
        RenderSetupBindingAccessor[] bindings = new RenderSetupBindingAccessor[names.length];
        int index = 0;

        for (Map.Entry<String, Object> entry : this.textures.entrySet()) {
            names[index] = entry.getKey();
            bindings[index] = (RenderSetupBindingAccessor) entry.getValue();
            index++;
        }

        this.atomplus$bindings = bindings;
        this.atomplus$names = names;
    }

    //? if < 26.4 {
    /*@Unique
    private AbstractTexture[] atomplus$resolve(TextureManager textureManager) {
        TextureManagerVersion version = (TextureManagerVersion) textureManager;
        AbstractTexture[] textures = this.atomplus$textures;

        if (textures != null && this.atomplus$texturesOwner == textureManager && this.atomplus$texturesVersion == version.atomplus$getVersion())
            return textures;

        textures = new AbstractTexture[this.atomplus$names.length];

        for (int binding = 0; binding < textures.length; binding++)
            textures[binding] = textureManager.getTexture(this.atomplus$bindings[binding].atomplus$location());

        this.atomplus$textures = textures;
        this.atomplus$texturesOwner = textureManager;
        this.atomplus$texturesVersion = version.atomplus$getVersion();

        return textures;
    }
    *///?}

    //? if >= 26.2 {
    @Unique
    private boolean atomplus$matches(TextureList prepared, TextureManager textureManager, SamplerCache samplerCache, GpuTextureView overlayTexture, GpuTextureView lightmapTexture) {
        if (prepared.size() != this.atomplus$names.length + (this.useOverlay ? 1 : 0) + (this.useLightmap ? 1 : 0))
            return false;

        int index = 0;

        if (this.useOverlay && !atomplus$same(prepared.get(index++), "Sampler1", overlayTexture, samplerCache.getClampToEdge(FilterMode.LINEAR)))
            return false;

        if (this.useLightmap && !atomplus$same(prepared.get(index++), "Sampler2", lightmapTexture, samplerCache.getClampToEdge(FilterMode.LINEAR)))
            return false;

        //? if >= 26.4 {
        // Handles are replaced on every resource reload, so they are looked up each time instead of cached.
        for (int binding = 0; binding < this.atomplus$names.length; binding++) {
            TextureHandle texture = textureManager.getTexture(this.atomplus$bindings[binding].atomplus$location());
            GpuSampler samplerOverride = this.atomplus$bindings[binding].atomplus$sampler().get();

            if (!atomplus$same(prepared.get(index++), this.atomplus$names[binding], texture.textureView(), samplerOverride != null ? samplerOverride : texture.sampler()))
                return false;
        }
        //?} else {
        /*AbstractTexture[] textures = this.atomplus$resolve(textureManager);

        for (int binding = 0; binding < this.atomplus$names.length; binding++) {
            AbstractTexture texture = textures[binding];
            GpuSampler samplerOverride = this.atomplus$bindings[binding].atomplus$sampler().get();

            if (!atomplus$same(prepared.get(index++), this.atomplus$names[binding], texture.getTextureView(), samplerOverride != null ? samplerOverride : texture.getSampler()))
                return false;
        }
        *///?}

        return true;
    }

    @Unique
    private static boolean atomplus$same(PreparedRenderType.Texture texture, String name, GpuTextureView textureView, GpuSampler sampler) {
        return texture.name().equals(name) && texture.textureView() == textureView && texture.sampler() == sampler;
    }
    //?} else {
    /*@WrapMethod(method = "getTextures")
    private Map<String, RenderSetup.TextureAndSampler> atomplus$reuseTextures(Operation<Map<String, RenderSetup.TextureAndSampler>> original) {
        if (this.textures.isEmpty() && !this.useOverlay && !this.useLightmap)
            return original.call();

        if (this.atomplus$names == null)
            this.atomplus$readBindings();

        Map<String, RenderSetup.TextureAndSampler> prepared = this.atomplus$prepared;

        if (prepared != null && this.atomplus$matches(prepared))
            return prepared;

        prepared = original.call();
        this.atomplus$prepared = prepared;

        return prepared;
    }

    @Unique
    private boolean atomplus$matches(Map<String, RenderSetup.TextureAndSampler> prepared) {
        Minecraft minecraft = Minecraft.getInstance();
        GpuSampler clamp = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);

        if (this.useOverlay && !atomplus$same(prepared.get("Sampler1"), minecraft.gameRenderer.overlayTexture().getTextureView(), clamp))
            return false;

        if (this.useLightmap && !atomplus$same(prepared.get("Sampler2"), minecraft.gameRenderer./^? if >= 26.1 {^/lightmap()/^?} else {^//^lightTexture().getTextureView()^//^?}^/, clamp))
            return false;

        AbstractTexture[] textures = this.atomplus$resolve(minecraft.getTextureManager());

        for (int binding = 0; binding < this.atomplus$names.length; binding++) {
            AbstractTexture texture = textures[binding];
            GpuSampler samplerOverride = this.atomplus$bindings[binding].atomplus$sampler().get();

            if (!atomplus$same(prepared.get(this.atomplus$names[binding]), texture.getTextureView(), samplerOverride != null ? samplerOverride : texture.getSampler()))
                return false;
        }

        return true;
    }

    @Unique
    private static boolean atomplus$same(RenderSetup.TextureAndSampler texture, GpuTextureView textureView, GpuSampler sampler) {
        return texture.textureView() == textureView && texture.sampler() == sampler;
    }
    *///?}
}
//?}
