package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import dev.atomvyn.atomplus.client.perf.GuiItemBake;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpecialModelWrapper.class)
public class MixinGuiItemBakeSpecialModel {
    @WrapWithCondition(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;setAnimated()V"))
    private boolean atomplus$foil(ItemStackRenderState output) {
        ((GuiItemBake.Access) output).atomplus$bake(GuiItemBake.FOIL | GuiItemBake.SPRITE);
        return false;
    }
}
//?}
