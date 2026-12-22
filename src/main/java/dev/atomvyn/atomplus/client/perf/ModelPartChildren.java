package dev.atomvyn.atomplus.client.perf;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.client.model.geom.ModelPart;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/** Reads a model part's child map as the plain array behind it, so walking a model allocates no iterators. */
public final class ModelPartChildren {
    private static final VarHandle VALUES = find(Object2ObjectArrayMap.class, "value", Object[].class);
    private static final VarHandle SIZE = find(Object2ObjectArrayMap.class, "size", int.class);

    // skinlayers3d draws its 3D skin meshes from the part's own render(), so parts holding one must keep going through it.
    private static final VarHandle INJECTED_MESH = findOptional(ModelPart.class, "injectedMesh", "dev.tr7zw.skinlayers.api.Mesh");

    public static final boolean AVAILABLE = VALUES != null && SIZE != null;

    private ModelPartChildren() {
    }

    public static boolean hasInjectedMesh(ModelPart part) {
        return INJECTED_MESH != null && (Object) INJECTED_MESH.get(part) != null;
    }

    public static Object[] values(Object2ObjectArrayMap<?, ?> map) {
        return (Object[]) VALUES.get(map);
    }

    public static int size(Object2ObjectArrayMap<?, ?> map) {
        return (int) SIZE.get(map);
    }

    private static VarHandle findOptional(Class<?> owner, String name, String type) {
        try {
            return find(owner, name, Class.forName(type, false, ModelPartChildren.class.getClassLoader()));
        } catch (Throwable ignored) {
            return null;
        }
    }

    static VarHandle find(Class<?> owner, String name, Class<?> type) {
        try {
            return MethodHandles.privateLookupIn(owner, MethodHandles.lookup()).findVarHandle(owner, name, type);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
