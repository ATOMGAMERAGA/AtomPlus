package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.1 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//? if >= 26.1 {
import com.mojang.blaze3d.audio.DeviceList;
//?}
import com.mojang.blaze3d.audio.Library;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import dev.atomvyn.atomplus.client.perf.AudioDeviceReuse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Objects;

@Mixin(Library.class)
public abstract class MixinAudioDeviceReuseLibrary {
    @Shadow
    private long currentDevice;

    @Shadow
    private long context;

    @Unique
    private boolean atomplus$deviceKept;

    @Unique
    private boolean atomplus$opened;
    @Unique
    private String atomplus$openedPreferredDevice;
    @Unique
    //? if >= 26.1 {
    private DeviceList atomplus$openedDevices;
    //?} else {
    /*private String atomplus$openedDevices;
    *///?}
    @Unique
    private boolean atomplus$openedHrtf;

    @Shadow
    public abstract boolean isCurrentDeviceDisconnected();

    @WrapMethod(method = "cleanup")
    private void atomplus$keepDevice(Operation<Void> original) {
        this.atomplus$deviceKept = AudioDeviceReuse.reloading && this.atomplus$opened && !this.isCurrentDeviceDisconnected();
        if (!this.atomplus$deviceKept) {
            original.call();
        }
    }

    //? if >= 26.1 {
    @WrapMethod(method = "init")
    private void atomplus$reuseDevice(String preferredDevice, DeviceList currentDevices, boolean useHrtf, Operation<Void> original) {
    //?} else {
    /*@WrapMethod(method = "init")
    private void atomplus$reuseDevice(String preferredDevice, boolean useHrtf, Operation<Void> original) {
        String currentDevices = Library.getDefaultDeviceName();
    *///?}
        if (this.atomplus$deviceKept) {
            this.atomplus$deviceKept = false;
            if (Objects.equals(preferredDevice, this.atomplus$openedPreferredDevice) && Objects.equals(currentDevices, this.atomplus$openedDevices) && useHrtf == this.atomplus$openedHrtf
                    && !this.isCurrentDeviceDisconnected() && ALC10.alcMakeContextCurrent(this.context) && ALC10.alcGetError(this.currentDevice) == ALC10.ALC_NO_ERROR && AL10.alGetError() == AL10.AL_NO_ERROR) {
                return;
            }
            this.atomplus$opened = false;
            ((Library) (Object) this).cleanup();
        }
        this.atomplus$opened = false;
        //? if >= 26.1 {
        original.call(preferredDevice, currentDevices, useHrtf);
        //?} else {
        /*original.call(preferredDevice, useHrtf);
        *///?}
        this.atomplus$opened = true;
        this.atomplus$openedPreferredDevice = preferredDevice;
        this.atomplus$openedDevices = currentDevices;
        this.atomplus$openedHrtf = useHrtf;
    }
}
//?}
