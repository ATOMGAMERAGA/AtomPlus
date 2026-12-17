package dev.atomvyn.atomplus.client.perf;

//? if >= 1.21.8 {
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
//? if >= 26.1
import net.minecraft.client.gui.render.DynamicAtlasAllocator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.util.Util;
import dev.atomvyn.atomplus.client.AtomPlusToggles;
import dev.atomvyn.atomplus.mixin.AtomPlusMixinPlugin;

public final class GuiItemBake {
    public static final int SPRITE = 1;
    /** Foil left out of the slot and drawn on top by {@link GuiItemGlint}. */
    public static final int GLINT = 2;
    public static final int FOIL = 4;
    private static final long GLINT_STEP = 60L;
    private static final boolean GLINT_MIXINS = !AtomPlusMixinPlugin.isDisabled("GuiItemGlint");

    public static long textureTick;
    private static long glintFrame;
    private static double glintStrength = Double.NaN;
    private static long glintEpoch;

    private static boolean preparing;

    private GuiItemBake() {
    }

    public interface Access {
        void atomplus$bake(int reason);

        int atomplus$baked();

        void atomplus$setGlintSprite(TextureAtlasSprite sprite);

        TextureAtlasSprite atomplus$glintSprite();
    }

    public interface Slot {
        long atomplus$stamp();

        void atomplus$setStamp(long stamp);
    }

    public static void begin() {
        preparing = true;
        Options options = Minecraft.getInstance().options;
        double strength = options.glintStrength().get();
        if (strength != glintStrength) {
            glintStrength = strength;
            glintEpoch++;
        }
        glintFrame = (long) (Util.getMillis() * options.glintSpeed().get() * 8.0) / GLINT_STEP + glintEpoch;
    }

    public static void end() {
        preparing = false;
        GuiItemGlint.clear();
    }

    public static boolean glint(ItemStackRenderState.FoilType type) {
        return GLINT_MIXINS && AtomPlusToggles.guiItemGlint && type == ItemStackRenderState.FoilType.STANDARD;
    }

    public static boolean animated(ItemStackRenderState state) {
        return !preparing || state.isOversizedInGui() || !(state instanceof TrackingItemStackRenderState);
    }

    public static boolean glintOverlay(ItemStackRenderState state) {
        return preparing && (((Access) state).atomplus$baked() & (GLINT | FOIL)) == GLINT && !state.isAnimated();
    }

    //? if >= 26.1 {
    public static DynamicAtlasAllocator.SlotState refresh(DynamicAtlasAllocator.SlotState state, DynamicAtlasAllocator.Slot slot, TrackingItemStackRenderState item) {
        long stamp = stamp(item);
        Slot stamped = (Slot) slot;
        if (stamp == 0L) {
            stamped.atomplus$setStamp(0L);
            return state;
        }
        boolean ready = state == DynamicAtlasAllocator.SlotState.READY;
        if (ready && stamped.atomplus$stamp() == stamp) {
            return state;
        }
        stamped.atomplus$setStamp(stamp);
        return ready ? DynamicAtlasAllocator.SlotState.STALE : state;
    }
    //?} else {
    /*public static boolean redraw(TrackingItemStackRenderState item, Object slot) {
        if (!(slot instanceof Slot stamped)) {
            return false;
        }
        long stamp = stamp(item);
        if (stamp == 0L) {
            stamped.atomplus$setStamp(0L);
            return false;
        }
        if (stamped.atomplus$stamp() == stamp) {
            return false;
        }
        stamped.atomplus$setStamp(stamp);
        return true;
    }

    public static Object stampNewSlot(Object slot, TrackingItemStackRenderState item) {
        if (slot instanceof Slot stamped) {
            stamped.atomplus$setStamp(stamp(item));
        }
        return slot;
    }
    *///?}

    // 0 if AtomPlus doesn't cache this item
    private static long stamp(TrackingItemStackRenderState item) {
        if (!preparing || !(item instanceof Access access)) {
            return 0L;
        }
        int reasons = access.atomplus$baked();
        if (reasons == 0 || item.isAnimated()) {
            return 0L;
        }
        long time = (reasons & SPRITE) != 0 ? textureTick : 0L;
        long frame = (reasons & FOIL) != 0 ? glintFrame : 0L;
        return (time + frame) << 3 | reasons;
    }
}
//?}
