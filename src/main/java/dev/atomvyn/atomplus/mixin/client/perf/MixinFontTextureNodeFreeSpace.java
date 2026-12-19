package dev.atomvyn.atomplus.mixin.client.perf;

//? if < 26.3 {
/*//? if >= 1.21.10 {
import com.mojang.blaze3d.font.GlyphBitmap;
//?} else {
/^import com.mojang.blaze3d.font.SheetGlyphInfo;
^///?}
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.gui.font.FontTexture$Node", priority = 999)
public abstract class MixinFontTextureNodeFreeSpace {
    @Unique
    private static final int NIBBLE = 4;
    @Unique
    private static final int NIBBLE_MASK = (1 << NIBBLE) - 1;

    @Shadow
    @Final
    private int width;
    @Shadow
    @Final
    private int height;
    @Shadow
    private boolean occupied;

    @Unique
    private byte atomplus$freeBits;
    @Unique
    private MixinFontTextureNodeFreeSpace atomplus$left;
    @Unique
    private MixinFontTextureNodeFreeSpace atomplus$right;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atomplus$startFree(int x, int y, int width, int height, CallbackInfo ci) {
        this.atomplus$refresh();
    }

    //? if >= 1.21.10 {
    @Inject(method = "insert", at = @At("HEAD"), cancellable = true)
    private void atomplus$skipFull(GlyphBitmap glyph, CallbackInfoReturnable<Object> cir) {
    //?} else {
    /^@Inject(method = "insert", at = @At("HEAD"), cancellable = true)
    private void atomplus$skipFull(SheetGlyphInfo glyph, CallbackInfoReturnable<Object> cir) {
    ^///?}
        int free = this.atomplus$freeBits;

        if (!atomplus$fits(glyph.getPixelWidth(), free & NIBBLE_MASK) || !atomplus$fits(glyph.getPixelHeight(), free >>> NIBBLE & NIBBLE_MASK))
            cir.setReturnValue(null);
    }

    //? if >= 1.21.10 {
    @Inject(method = "insert", at = @At("RETURN"))
    private void atomplus$refreshAfterInsert(GlyphBitmap glyph, CallbackInfoReturnable<Object> cir) {
    //?} else {
    /^@Inject(method = "insert", at = @At("RETURN"))
    private void atomplus$refreshAfterInsert(SheetGlyphInfo glyph, CallbackInfoReturnable<Object> cir) {
    ^///?}
        this.atomplus$refresh();
    }

    @WrapOperation(method = "insert", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/font/FontTexture$Node;left:Lnet/minecraft/client/gui/font/FontTexture$Node;", opcode = Opcodes.PUTFIELD))
    private void atomplus$trackLeft(MixinFontTextureNodeFreeSpace node, MixinFontTextureNodeFreeSpace child, Operation<Void> original) {
        original.call(node, child);
        node.atomplus$left = child;
    }

    @WrapOperation(method = "insert", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/font/FontTexture$Node;right:Lnet/minecraft/client/gui/font/FontTexture$Node;", opcode = Opcodes.PUTFIELD))
    private void atomplus$trackRight(MixinFontTextureNodeFreeSpace node, MixinFontTextureNodeFreeSpace child, Operation<Void> original) {
        original.call(node, child);
        node.atomplus$right = child;
    }

    @Unique
    private void atomplus$refresh() {
        if (this.atomplus$left != null && this.atomplus$right != null) {
            int left = this.atomplus$left.atomplus$freeBits;
            int right = this.atomplus$right.atomplus$freeBits;

            this.atomplus$freeBits = (byte) (Math.max(left & NIBBLE_MASK, right & NIBBLE_MASK) | Math.max(left >>> NIBBLE & NIBBLE_MASK, right >>> NIBBLE & NIBBLE_MASK) << NIBBLE);

            return;
        }

        this.atomplus$freeBits = this.occupied ? 0 : (byte) (atomplus$bits(this.width) | atomplus$bits(this.height) << NIBBLE);
    }

    @Unique
    private static boolean atomplus$fits(int size, int bits) {
        return bits == NIBBLE_MASK || size < 1 << bits;
    }

    @Unique
    private static int atomplus$bits(int size) {
        return Math.min(Integer.SIZE - Integer.numberOfLeadingZeros(Math.max(size, 0)), NIBBLE_MASK);
    }
}
*///?}
