package dev.atomvyn.atomplus.client.perf;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.atomvyn.atomplus.compat.Mods;
import dev.atomvyn.atomplus.mixin.client.perf.ParticleBufferBuilderAccessor;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.transformer.ClassInfo;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.regex.Pattern;

public final class DirectVertexBuffers {
    private static final String SODIUM_MIXINS = "net.caffeinemc.mods.sodium.";
    private static final String OWN_MIXINS = "dev.atomvyn.atomplus.";
    private static final String IRIS_MIXINS = "net.irisshaders.iris.mixin.vertices.";
    private static final Set<String> HARMLESS_MIXINS = Set.of(
            "xaeroplus.mixin.client.mc.MixinBufferBuilder",
            "net.diebuddies.mixins.iris.MixinBufferBuilder",
            "fi.dy.masa.litematica.mixin.render.MixinBufferBuilder"
    );

    private static final Pattern HANDLER = Pattern.compile("^\\w+\\$[a-z]{3}\\w{3}\\$.*");

    private static int state;

    private DirectVertexBuffers() {
    }

    public static long reserve(Object writer, VertexFormat format, int stride, int vertices) {
        if (writer.getClass() != BufferBuilder.class || !supported()) {
            return 0L;
        }
        ParticleBufferBuilderAccessor target = (ParticleBufferBuilderAccessor) writer;
        if (target.atomplus$format() != format || target.atomplus$vertexSize() != stride) {
            return 0L;
        }
        int bytes = vertices * stride;
        long pointer = target.atomplus$buffer().reserve(bytes);
        target.atomplus$setVertices(target.atomplus$vertices() + vertices);
        target.atomplus$setVertexPointer(pointer + bytes - stride);
        target.atomplus$setElementsToFill(0);
        return pointer;
    }

    public static VertexFormat formatOf(Object writer) {
        return writer instanceof BufferBuilder ? ((ParticleBufferBuilderAccessor) writer).atomplus$format() : null;
    }

    public static boolean harmless(String mixin, Method method) {
        return mixin.startsWith(OWN_MIXINS)
                || HARMLESS_MIXINS.contains(mixin)
                || addsOnly(method.getName())
                || accessorOnly(mixin)
                || mixin.startsWith(IRIS_MIXINS);
    }

    public static boolean addsOnly(String name) {
        return name.indexOf('$') > 0 && !HANDLER.matcher(name).matches();
    }

    private static boolean accessorOnly(String mixin) {
        try {
            ClassInfo info = ClassInfo.forName(mixin);
            return info != null && info.isInterface();
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean supported() {
        if (state == 0) {
            state = scan() ? 1 : -1;
        }
        return state > 0;
    }

    private static boolean scan() {
        boolean sodium = false;
        try {
            for (Method method : BufferBuilder.class.getDeclaredMethods()) {
                MixinMerged merged = method.getAnnotation(MixinMerged.class);
                if (merged == null) {
                    continue;
                }
                String mixin = merged.mixin();
                if (mixin.startsWith(SODIUM_MIXINS)) {
                    sodium = true;
                } else if (!harmless(mixin, method)) {
                    LoggerFactory.getLogger("atomplus/perf").info("Direct vertex writes disabled: BufferBuilder is modified by {}", mixin);
                    return false;
                }
            }
        } catch (Throwable t) {
            return false;
        }
        // Without Sodium the only callers are the vanilla.* mixins; with it, its own BufferBuilder changes must be there
        return sodium || !Mods.loaded("sodium");
    }
}
