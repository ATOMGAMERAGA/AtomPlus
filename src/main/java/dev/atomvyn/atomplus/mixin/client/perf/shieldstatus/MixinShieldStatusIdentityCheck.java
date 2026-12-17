package dev.atomvyn.atomplus.mixin.client.perf.shieldstatus;

//? if >= 1.21.8 {
import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import dev.atomvyn.atomplus.client.perf.ShieldStatusGuiKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GuiRenderer.class, priority = 1500)
public class MixinShieldStatusIdentityCheck {
    @Unique
    private static final String ATOMPLUS$MIXIN = "walksy.shieldstatus.mixin.GuiRendererMixin";

    @TargetHandler(mixin = ATOMPLUS$MIXIN, name = "prepareItemElements")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Ljava/lang/Object;toString()Ljava/lang/String;"), require = 0, expect = 0)
    private String atomplus$cachedShieldCheck(Object identity, Operation<String> original) {
        return ShieldStatusGuiKey.identityText(identity, original::call);
    }

    @TargetHandler(mixin = ATOMPLUS$MIXIN, name = "prepareItemElements")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/TrackingItemStackRenderState;setAnimated()V"), require = 0, expect = 0)
    private void atomplus$keyedShield(TrackingItemStackRenderState item, Operation<Void> original) {
        if (!ShieldStatusGuiKey.keyed(item.getModelIdentity())) original.call(item);
    }
}
//?}
