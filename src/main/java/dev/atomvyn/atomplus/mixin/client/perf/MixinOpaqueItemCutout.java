package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.5 && < 26.1 {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.item.BlockModelWrapper;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.util.ARGB;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.client.perf.SpriteTransparency;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;

import java.util.List;

@Mixin(BlockModelWrapper.class)
public abstract class MixinOpaqueItemCutout {
    @Unique
    private static final RenderType ATOMPLUS_CUTOUT = RenderTypes.entityCutout(TextureAtlas.LOCATION_ITEMS);

    @Shadow
    @Final
    private List<BakedQuad> quads;

    @Unique
    private byte atomplus$translucent;

    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;setRenderType(Lnet/minecraft/client/renderer/rendertype/RenderType;)V"))
    private RenderType atomplus$cutoutOpaqueItem(RenderType type, @Local ItemStackRenderState.LayerRenderState layer) {
        if (!AtomPlusToggles.opaqueItemCutout || type != Sheets.translucentItemSheet()) {
            return type;
        }
        for (int tint : ((ItemTintLayerAccessor) layer).atomplus$tintLayers()) {
            if (ARGB.alpha(tint) != 255) {
                return type;
            }
        }
        byte state = this.atomplus$translucent;
        if (state == 0) {
            state = this.quads.isEmpty() ? (byte) 1 : (byte) -1;
            for (BakedQuad quad : this.quads) {
                if (SpriteTransparency.hasTranslucent(quad.sprite())) {
                    state = 1;
                    break;
                }
            }
            this.atomplus$translucent = state;
        }
        return state > 0 ? type : ATOMPLUS_CUTOUT;
    }
}
*///?}
