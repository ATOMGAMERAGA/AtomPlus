package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import dev.atomvyn.atomplus.client.perf.RenderTypeEquality;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(targets = "net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer$Group")
public class MixinRenderTypeEquality {
    @Unique
    private static final int ATOMPLUS_LINEAR_SEARCH_LIMIT = 8;

    @Unique
    private Object2IntOpenCustomHashMap<PreparedRenderType> atomplus$index;

    @WrapOperation(method = "getOrAddDraw", at = @At(value = "INVOKE", target = "Ljava/util/List;indexOf(Ljava/lang/Object;)I"))
    private int atomplus$indexOfPrepared(List<?> list, Object value, Operation<Integer> original) {
        Object2IntOpenCustomHashMap<PreparedRenderType> index = this.atomplus$index;
        if (index != null && value instanceof PreparedRenderType) {
            return index.getInt(value);
        }
        if (!(value instanceof PreparedRenderType wanted)) {
            return original.call(list, value);
        }
        for (int i = 0, size = list.size(); i < size; i++) {
            Object entry = list.get(i);
            if (entry == wanted || entry instanceof PreparedRenderType other && RenderTypeEquality.same(wanted, other)) {
                return i;
            }
        }
        return -1;
    }

    @WrapOperation(method = "getOrAddDraw", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 1))
    private boolean atomplus$indexAdded(List<Object> list, Object value, Operation<Boolean> original) {
        boolean added = original.call(list, value);
        Object2IntOpenCustomHashMap<PreparedRenderType> index = this.atomplus$index;
        if (index != null) {
            if (value instanceof PreparedRenderType type) {
                index.putIfAbsent(type, list.size() - 1);
            }
            return added;
        }
        if (list.size() > ATOMPLUS_LINEAR_SEARCH_LIMIT) {
            index = new Object2IntOpenCustomHashMap<>(list.size() * 2, RenderTypeEquality.STRATEGY);
            index.defaultReturnValue(-1);
            for (int position = 0, size = list.size(); position < size; position++) {
                if (list.get(position) instanceof PreparedRenderType type) {
                    index.putIfAbsent(type, position);
                }
            }
            this.atomplus$index = index;
        }
        return added;
    }
}
//?}
