package dev.atomvyn.atomplus.mixin.client.perf.iris;

//? if = 26.2 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.irisshaders.iris.compat.sodium.config.ShaderPackScreenPlaceholder;
import net.irisshaders.iris.mixin.IrisMixinPlugin;
import dev.atomvyn.atomplus.compat.IrisModMenuPlaceholder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.compat.modmenu.ModMenuIntegration", remap = false)
public class MixinIrisVkOnlyModMenu {

    @Coerce
    @WrapMethod(method = "getModConfigScreenFactory")
    private Object atomplus$vkOnly(Operation<Object> original) throws ClassNotFoundException {
        return IrisMixinPlugin.usingVulkan ? IrisModMenuPlaceholder.factory(getClass().getClassLoader(), ShaderPackScreenPlaceholder::new) : original.call();
    }
}
*///?}
