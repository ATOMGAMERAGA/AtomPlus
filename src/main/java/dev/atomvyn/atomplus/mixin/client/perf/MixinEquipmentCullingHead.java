package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.5 {
import java.util.EnumMap;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import dev.atomvyn.atomplus.client.perf.CullingHead;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityEquipment.class)
public abstract class MixinEquipmentCullingHead implements CullingHead.Tracker {
    @Shadow
    @Final
    private EnumMap<EquipmentSlot, ItemStack> items;

    @Unique
    private CullingHead atomplus$owner;

    @Override
    public void atomplus$trackFor(CullingHead owner) {
        if (this.atomplus$owner != null)
            return;

        this.atomplus$owner = owner;
        this.atomplus$updateCullingHead();
    }

    @Inject(method = {"setAll", "clear"}, at = @At("RETURN"))
    private void atomplus$trackCullingHead(CallbackInfo ci) {
        this.atomplus$updateCullingHead();
    }

    @Inject(method = "set", at = @At("RETURN"))
    private void atomplus$trackSetCullingHead(EquipmentSlot slot, ItemStack itemStack, CallbackInfoReturnable<ItemStack> cir) {
        if (slot == EquipmentSlot.HEAD)
            this.atomplus$updateCullingHead();
    }

    @Unique
    private void atomplus$updateCullingHead() {
        if (this.atomplus$owner == null)
            return;

        ItemStack head = this.items.getOrDefault(EquipmentSlot.HEAD, ItemStack.EMPTY);

        this.atomplus$owner.atomplus$setCullingHead(head.isEmpty() || head.is(Items.DRAGON_HEAD) ? head : ItemStack.EMPTY);
    }
}
//?}
