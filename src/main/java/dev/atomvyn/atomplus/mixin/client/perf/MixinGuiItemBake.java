package dev.atomvyn.atomplus.mixin.client.perf;

import dev.atomvyn.atomplus.client.AtomPlusToggles;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.render.GuiRenderer;
import dev.atomvyn.atomplus.client.perf.GuiItemBake;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiRenderer.class)
public class MixinGuiItemBake {
    @WrapMethod(method = "prepareItemElements")
    private void atomplus$bakeItems(Operation<Void> original) {
        if (!AtomPlusToggles.guiItemBake) {
            original.call();
            return;
        }
        GuiItemBake.begin();
        try {
            original.call();
        } finally {
            GuiItemBake.end();
        }
    }
}
//?}
