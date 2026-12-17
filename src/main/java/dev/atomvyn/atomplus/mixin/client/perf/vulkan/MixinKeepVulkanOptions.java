package dev.atomvyn.atomplus.mixin.client.perf.vulkan;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.DataFixer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.PreferredGraphicsApi;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import dev.atomvyn.atomplus.early.EarlyVulkan;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

@Mixin(value = Options.class, priority = 900)
public abstract class MixinKeepVulkanOptions {
    private static final String KEY = "preferredGraphicsBackend";

    @Shadow
    public abstract OptionInstance<PreferredGraphicsApi> preferredGraphicsBackend();

    @WrapOperation(method = "dataFix", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/datafix/DataFixTypes;updateToCurrentVersion(Lcom/mojang/datafixers/DataFixer;Lnet/minecraft/nbt/CompoundTag;I)Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag atomplus$keepBackend(DataFixTypes type, DataFixer fixer, CompoundTag tag, int version, Operation<CompoundTag> original) {
        String api = EarlyVulkan.graphicsApi();
        String backend = tag.getString(KEY).orElse("vulkan".equals(api) || "opengl".equals(api) ? '"' + api + '"' : null);
        CompoundTag fixed = original.call(type, fixer, tag, version);
        if (backend != null && atomplus$resetByFix(version, backend) && !(backend.contains("vulkan") && EarlyVulkan.failed()))
            fixed.putString(KEY, backend);
        return fixed;
    }

    @Unique
    private static boolean atomplus$resetByFix(int version, String backend) {
        if (version < EarlyVulkan.BACKEND_FIX_VERSION)
            return true;
        //? if >= 26.4 {
        /*return version < EarlyVulkan.FORCE_DEFAULT_FIX_VERSION && backend.contains("vulkan");
        *///?} else {
        return false;
        //?}
    }

    @Unique
    private PreferredGraphicsApi atomplus$sharedBackend;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void atomplus$removeCreatedOptions(Minecraft minecraft, File gameDirectory, CallbackInfo ci) {
        EarlyVulkan.removeCreatedOptions();
        this.atomplus$sharedBackend = this.preferredGraphicsBackend().get();
    }

    @Inject(method = "save", at = @At("HEAD"))
    private void atomplus$shareBackend(CallbackInfo ci) {
        PreferredGraphicsApi backend = this.preferredGraphicsBackend().get();
        if (backend != PreferredGraphicsApi.OPENGL)
            EarlyVulkan.vanillaOpenGl = false;
        if (this.atomplus$sharedBackend == null || (backend == this.atomplus$sharedBackend && EarlyVulkan.graphicsApiSaved())
                || EarlyVulkan.vanillaOpenGl)
            return;
        if (backend != this.atomplus$sharedBackend)
            EarlyVulkan.playerPickedGraphicsApi();
        this.atomplus$sharedBackend = backend;
        EarlyVulkan.setGraphicsApi(backend.getSerializedName());
    }
}
//?}
