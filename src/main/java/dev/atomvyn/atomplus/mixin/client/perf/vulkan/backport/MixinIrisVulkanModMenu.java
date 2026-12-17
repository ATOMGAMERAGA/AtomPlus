package dev.atomvyn.atomplus.mixin.client.perf.vulkan.backport;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.atomvyn.atomplus.compat.IrisModMenuPlaceholder;
import dev.atomvyn.atomplus.vulkan.IrisVulkan;
import dev.atomvyn.atomplus.vulkan.IrisVulkanGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.compat.modmenu.ModMenuIntegration", remap = false)
public class MixinIrisVulkanModMenu {

    @Coerce
    @WrapMethod(method = "getModConfigScreenFactory")
    private Object atomplus$vulkan(Operation<Object> original) throws ClassNotFoundException {
        return IrisVulkanGate.applied ? IrisModMenuPlaceholder.factory(getClass().getClassLoader(), IrisVulkan::placeholder) : original.call();
    }
}
