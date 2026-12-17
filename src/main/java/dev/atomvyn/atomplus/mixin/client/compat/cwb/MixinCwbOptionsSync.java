package dev.atomvyn.atomplus.mixin.client.compat.cwb;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import dev.atomvyn.atomplus.compat.CwbFullscreenSync;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

@Mixin(Options.class)
public abstract class MixinCwbOptionsSync {
    @Shadow
    @Final
    private File optionsFile;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atomplus$syncCwbFromOptions(CallbackInfo ci) {
        CwbFullscreenSync.applyOptions(optionsFile.toPath(), ((Options) (Object) this).fullscreen().get());
    }

    @WrapMethod(method = "save")
    private void atomplus$saveCwbState(Operation<Void> original) {
        Options options = (Options) (Object) this;
        Boolean exclusive = CwbFullscreenSync.exclusive();
        Object liveFullscreen = atomplus$swap(options.fullscreen(), CwbFullscreenSync.pendingFullscreen());
        //? if >= 26.1 {
        Object liveExclusive = atomplus$swap(options.exclusiveFullscreen(), exclusive);
        //?}
        try {
            original.call();
        } finally {
            atomplus$restore(options.fullscreen(), liveFullscreen);
            //? if >= 26.1 {
            atomplus$restore(options.exclusiveFullscreen(), liveExclusive);
            //?}
        }
        if (exclusive == null || !optionsFile.isFile()) return;
        String lines = CwbFullscreenSync.SYNCED_KEY + "true" + System.lineSeparator();
        //? if < 26.1
        /*lines = CwbFullscreenSync.EXCLUSIVE_KEY + exclusive + System.lineSeparator() + lines;*/
        try {
            Files.writeString(optionsFile.toPath(), lines, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }

    @Unique
    private static Object atomplus$swap(OptionInstance<Boolean> option, Boolean value) {
        if (value == null) return null;
        OptionInstanceValueAccessor accessor = (OptionInstanceValueAccessor) (Object) option;
        Object live = accessor.atomplus$getValue();
        accessor.atomplus$setValue(value);
        return live;
    }

    @Unique
    private static void atomplus$restore(OptionInstance<Boolean> option, Object live) {
        if (live != null) ((OptionInstanceValueAccessor) (Object) option).atomplus$setValue(live);
    }
}
