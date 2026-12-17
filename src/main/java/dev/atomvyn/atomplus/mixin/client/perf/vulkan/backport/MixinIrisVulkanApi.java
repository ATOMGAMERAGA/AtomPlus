package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.screens.Screen;
import dev.atomvyn.atomplus.vulkan.IrisVulkan;
import dev.atomvyn.atomplus.vulkan.IrisVulkanGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.apiimpl.IrisApiV0Impl", remap = false)
public class MixinIrisVulkanApi {

    @WrapMethod(method = "openMainIrisScreenObj")
    private Object atomplus$vulkan(Object parent, Operation<Object> original) {
        return IrisVulkanGate.applied ? IrisVulkan.placeholder((Screen) parent) : original.call(parent);
    }
}
