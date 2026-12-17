package dev.atomvyn.atomplus.mixin.client.perf;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class MixinEntityNameStripMemo {
    @Unique
    private Component atomplus$strippedNameSource;

    @Unique
    private Component atomplus$strippedName;

    @WrapOperation(method = "getName()Lnet/minecraft/network/chat/Component;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;removeAction(Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/Component;"))
    private Component atomplus$memoStrippedName(Component customName, Operation<Component> original) {
        if (!RenderSystem.isOnRenderThread()) {
            return original.call(customName);
        }
        if (customName != null && customName == this.atomplus$strippedNameSource) {
            return this.atomplus$strippedName;
        }
        Component stripped = original.call(customName);
        this.atomplus$strippedName = stripped;
        this.atomplus$strippedNameSource = customName;
        return stripped;
    }
}
