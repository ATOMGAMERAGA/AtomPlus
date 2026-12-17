package dev.atomvyn.atomplus.mixin.client.perf.punchy;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "punchy.config.PunchyTuningConfig", remap = false)
public class MixinPunchyMixOptionCache {
    @Unique
    private static final long ATOMPLUS$REFRESH_NANOS = 100_000_000L;
    @Unique
    private static final int ATOMPLUS$SLOTS = 8;
    @Unique
    private static Set<String> atomplus$activeOptions;
    @Unique
    private static long atomplus$activeCheckedAt;
    @Unique
    private static final ItemStack[] atomplus$stack = new ItemStack[ATOMPLUS$SLOTS];
    @Unique
    private static final Item[] atomplus$item = new Item[ATOMPLUS$SLOTS];
    @Unique
    private static final String[] atomplus$type = new String[ATOMPLUS$SLOTS];
    @Unique
    private static final String[] atomplus$option = new String[ATOMPLUS$SLOTS];
    @Unique
    private static final long[] atomplus$checkedAt = new long[ATOMPLUS$SLOTS];
    @Unique
    private static int atomplus$next;

    @WrapMethod(method = "getActiveMixPackOptionIds", remap = false, require = 0)
    private static Set<String> atomplus$cachedActiveOptions(Operation<Set<String>> original) {
        if (!RenderSystem.isOnRenderThread()) {
            return original.call();
        }
        long now = System.nanoTime();
        Set<String> cached = atomplus$activeOptions;
        if (cached != null && now - atomplus$activeCheckedAt < ATOMPLUS$REFRESH_NANOS) {
            return cached;
        }
        Set<String> result = original.call();
        if (result != null) {
            atomplus$activeOptions = Collections.unmodifiableSet(new LinkedHashSet<>(result));
            atomplus$activeCheckedAt = now;
        }
        return result;
    }

    @WrapMethod(method = "getMixPreferredOptionForType", remap = false, require = 0)
    private static String atomplus$cachedOptionForType(ItemStack stack, String entryType, Operation<String> original) {
        if (stack == null || entryType == null || !RenderSystem.isOnRenderThread()) {
            return original.call(stack, entryType);
        }
        long now = System.nanoTime();
        Item item = stack.getItem();
        for (int i = 0; i < ATOMPLUS$SLOTS; i++) {
            if (atomplus$stack[i] == stack && atomplus$item[i] == item && entryType.equals(atomplus$type[i])
                && now - atomplus$checkedAt[i] < ATOMPLUS$REFRESH_NANOS) {
                return atomplus$option[i];
            }
        }
        String result = original.call(stack, entryType);
        int slot = atomplus$next;
        atomplus$next = (slot + 1) % ATOMPLUS$SLOTS;
        atomplus$stack[slot] = stack;
        atomplus$item[slot] = item;
        atomplus$type[slot] = entryType;
        atomplus$option[slot] = result;
        atomplus$checkedAt[slot] = now;
        return result;
    }
}
