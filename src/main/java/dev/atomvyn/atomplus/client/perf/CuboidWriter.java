package dev.atomvyn.atomplus.client.perf;

//? if >= 26.2 && sodium {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.api.math.MatrixHelper;
import net.caffeinemc.mods.sodium.api.util.NormI8;
import net.caffeinemc.mods.sodium.api.vertex.format.common.EntityVertex;
import net.caffeinemc.mods.sodium.client.render.immediate.model.EntityRenderer;
import net.caffeinemc.mods.sodium.client.render.immediate.model.ModelCuboid;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SpriteCoordinateExpander;
//? if >= 26.3 {
import net.minecraft.client.renderer.texture.UvMapping;
//?} else
/*import net.minecraft.client.renderer.texture.TextureAtlasSprite;*/
import net.minecraft.core.Direction;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;

import java.lang.invoke.VarHandle;
import java.lang.reflect.Method;
import java.nio.ByteOrder;
import java.util.EnumSet;
import java.util.List;

/**
 * Writes all boxes of a model part in one go. Produces the same bytes as Sodium's EntityRenderer, which goes through
 * static arrays for every vertex and compares or recomputes the normals for every box.
 */
public final class CuboidWriter {
    private static final VarHandle CULL_MASK = ModelPartChildren.find(ModelCuboid.class, "cullMask", int.class);
    private static final VarHandle TRUSTED_NORMALS = ModelPartChildren.find(PoseStack.Pose.class, "trustedNormals", boolean.class);
    private static final int ALL_FACES = (1 << ModelCuboid.NUM_CUBE_FACES) - 1;
    private static final int FACE_BYTES = ModelCuboid.NUM_FACE_VERTICES * EntityVertex.STRIDE;

    private static final VarHandle EXPANDER_TARGET = ModelPartChildren.find(SpriteCoordinateExpander.class, "delegate", VertexConsumer.class);
    //? if >= 26.3 {
    private static final VarHandle EXPANDER_SPRITE = ModelPartChildren.find(SpriteCoordinateExpander.class, "mapping", UvMapping.class);
    //?} else {
    /*private static final VarHandle EXPANDER_SPRITE = ModelPartChildren.find(SpriteCoordinateExpander.class, "sprite", TextureAtlasSprite.class);
    *///?}
    private static final boolean EXPANDERS = EXPANDER_TARGET != null && EXPANDER_SPRITE != null && !isModified(SpriteCoordinateExpander.class);

    public static final boolean AVAILABLE = CULL_MASK != null && TRUSTED_NORMALS != null && EntityVertex.STRIDE == 36
            && matchesSodium() && !isModified(EntityRenderer.class);

    private static final Matrix3f LAST_MATRIX = new Matrix3f();
    private static boolean lastTrusted;
    private static boolean hasNormals;
    private static int down, up, north, south, west, east;

    private CuboidWriter() {
    }

    /** Returns false, having written nothing, when the part or the target buffer needs the regular path. Render thread only. */
    public static boolean write(List<ModelPart.Cube> cubes, Object writer, PoseStack.Pose pose, int light, int overlay, int color) {
        int count = cubes.size(), faces = 0;
        for (int i = 0; i < count; i++) {
            ModelPart.Cube cube = cubes.get(i);
            ModelCuboid cuboid = cube.getClass() == ModelPart.Cube.class ? SodiumModelParts.cuboid(cube) : null;
            if (cuboid == null)
                return false;
            faces += Integer.bitCount((int) CULL_MASK.get(cuboid) & ALL_FACES);
        }
        if (faces == 0)
            return false;

        // Chests, signs and other models textured from an atlas are written through an expander that remaps their UVs
        boolean expanded = EXPANDERS && writer.getClass() == SpriteCoordinateExpander.class;
        int vertices = faces * ModelCuboid.NUM_FACE_VERTICES;
        long start = DirectVertexBuffers.reserve(expanded ? (VertexConsumer) EXPANDER_TARGET.get((SpriteCoordinateExpander) writer) : writer, EntityVertex.FORMAT, EntityVertex.STRIDE, vertices);
        if (start == 0L)
            return false;

        prepareNormals(pose);
        Matrix4f matrix = pose.pose();
        long pointer = start;
        for (int i = 0; i < count; i++)
            pointer = write(pointer, SodiumModelParts.cuboid(cubes.get(i)), matrix, light, overlay, color);
        if (expanded)
            expand(start, vertices, (/*? if >= 26.3 {*/UvMapping/*?} else {*//*TextureAtlasSprite*//*?}*/) EXPANDER_SPRITE.get((SpriteCoordinateExpander) writer));
        return true;
    }

    private static void expand(long pointer, int vertices, /*? if >= 26.3 {*/UvMapping/*?} else {*//*TextureAtlasSprite*//*?}*/ sprite) {
        for (long at = pointer + 16L, end = at + (long) vertices * EntityVertex.STRIDE; at < end; at += EntityVertex.STRIDE) {
            MemoryUtil.memPutFloat(at, sprite.getU(MemoryUtil.memGetFloat(at)));
            MemoryUtil.memPutFloat(at + 4L, sprite.getV(MemoryUtil.memGetFloat(at + 4L)));
        }
    }

    static long write(long pointer, ModelCuboid cuboid, PoseStack.Pose pose, int light, int overlay, int color) {
        prepareNormals(pose);
        return write(pointer, cuboid, pose.pose(), light, overlay, color);
    }

    private static void prepareNormals(PoseStack.Pose pose) {
        Matrix3f normal = pose.normal();
        boolean trusted = (boolean) TRUSTED_NORMALS.get(pose);
        if (hasNormals && trusted == lastTrusted && LAST_MATRIX.equals(normal))
            return;

        down = NormI8.flipPacked(up = MatrixHelper.transformNormal(normal, trusted, Direction.UP));
        north = NormI8.flipPacked(south = MatrixHelper.transformNormal(normal, trusted, Direction.SOUTH));
        west = NormI8.flipPacked(east = MatrixHelper.transformNormal(normal, trusted, Direction.EAST));
        LAST_MATRIX.set(normal);
        lastTrusted = trusted;
        hasNormals = true;
    }

    private static long write(long pointer, ModelCuboid cuboid, Matrix4f matrix, int light, int overlay, int color) {
        float originX = cuboid.originX, originY = cuboid.originY, originZ = cuboid.originZ;
        float sizeX = cuboid.sizeX, sizeY = cuboid.sizeY, sizeZ = cuboid.sizeZ;
        float m00 = matrix.m00(), m01 = matrix.m01(), m02 = matrix.m02();
        float m10 = matrix.m10(), m11 = matrix.m11(), m12 = matrix.m12();
        float m20 = matrix.m20(), m21 = matrix.m21(), m22 = matrix.m22();

        // The order of these additions decides the last bit, so it has to stay Sodium's
        float x0 = m00 * originX + (m10 * originY + (m20 * originZ + matrix.m30()));
        float y0 = m01 * originX + (m11 * originY + (m21 * originZ + matrix.m31()));
        float z0 = m02 * originX + (m12 * originY + (m22 * originZ + matrix.m32()));
        float xx = m00 * sizeX, xy = m01 * sizeX, xz = m02 * sizeX;
        float yx = m10 * sizeY, yy = m11 * sizeY, yz = m12 * sizeY;
        float zx = m20 * sizeZ, zy = m21 * sizeZ, zz = m22 * sizeZ;
        float x1 = x0 + xx, y1 = y0 + xy, z1 = z0 + xz;
        float x2 = x1 + yx, y2 = y1 + yy, z2 = z1 + yz;
        float x3 = x0 + yx, y3 = y0 + yy, z3 = z0 + yz;

        long c = (long) color << 32;
        long a0 = xy(x0, y0), b0 = z(z0) | c;
        long a1 = xy(x1, y1), b1 = z(z1) | c;
        long a2 = xy(x2, y2), b2 = z(z2) | c;
        long a3 = xy(x3, y3), b3 = z(z3) | c;
        long a4 = xy(x0 + zx, y0 + zy), b4 = z(z0 + zz) | c;
        long a5 = xy(x1 + zx, y1 + zy), b5 = z(z1 + zz) | c;
        long a6 = xy(x2 + zx, y2 + zy), b6 = z(z2 + zz) | c;
        long a7 = xy(x3 + zx, y3 + zy), b7 = z(z3 + zz) | c;

        long[] uv = cuboid.textures;
        long tail = (long) light << 32 | overlay & 0xFFFFFFFFL;
        int mask = (int) CULL_MASK.get(cuboid);

        if (cuboid.normals[ModelCuboid.FACE_NEG_X] == ModelCuboid.FACE_NEG_X) {
            if ((mask & 1) != 0)
                pointer = face(pointer, a5, b5, a4, b4, a0, b0, a1, b1, uv, 0, tail, down);
            if ((mask & 2) != 0)
                pointer = face(pointer, a2, b2, a3, b3, a7, b7, a6, b6, uv, 4, tail, up);
            if ((mask & 4) != 0)
                pointer = face(pointer, a5, b5, a1, b1, a2, b2, a6, b6, uv, 8, tail, east);
            if ((mask & 8) != 0)
                pointer = face(pointer, a1, b1, a0, b0, a3, b3, a2, b2, uv, 12, tail, north);
            if ((mask & 16) != 0)
                pointer = face(pointer, a0, b0, a4, b4, a7, b7, a3, b3, uv, 16, tail, west);
            if ((mask & 32) != 0)
                pointer = face(pointer, a4, b4, a5, b5, a6, b6, a7, b7, uv, 20, tail, south);
        } else {
            // Mirrored: every face runs backwards, and the two X faces swap normals
            if ((mask & 1) != 0)
                pointer = face(pointer, a1, b1, a0, b0, a4, b4, a5, b5, uv, 0, tail, down);
            if ((mask & 2) != 0)
                pointer = face(pointer, a6, b6, a7, b7, a3, b3, a2, b2, uv, 4, tail, up);
            if ((mask & 4) != 0)
                pointer = face(pointer, a6, b6, a2, b2, a1, b1, a5, b5, uv, 8, tail, west);
            if ((mask & 8) != 0)
                pointer = face(pointer, a2, b2, a3, b3, a0, b0, a1, b1, uv, 12, tail, north);
            if ((mask & 16) != 0)
                pointer = face(pointer, a3, b3, a7, b7, a4, b4, a0, b0, uv, 16, tail, east);
            if ((mask & 32) != 0)
                pointer = face(pointer, a7, b7, a6, b6, a5, b5, a4, b4, uv, 20, tail, south);
        }
        return pointer;
    }

    private static long face(long p, long a0, long b0, long a1, long b1, long a2, long b2, long a3, long b3, long[] uv, int at, long tail, int normal) {
        vertex(p, a0, b0, uv[at], tail, normal);
        vertex(p + 36L, a1, b1, uv[at + 1], tail, normal);
        vertex(p + 72L, a2, b2, uv[at + 2], tail, normal);
        vertex(p + 108L, a3, b3, uv[at + 3], tail, normal);
        return p + FACE_BYTES;
    }

    private static void vertex(long p, long xy, long zColor, long uv, long tail, int normal) {
        MemoryUtil.memPutLong(p, xy);
        MemoryUtil.memPutLong(p + 8L, zColor);
        MemoryUtil.memPutLong(p + 16L, uv);
        MemoryUtil.memPutLong(p + 24L, tail);
        MemoryUtil.memPutInt(p + 32L, normal);
    }

    private static long xy(float x, float y) {
        return (long) Float.floatToRawIntBits(y) << 32 | Float.floatToRawIntBits(x) & 0xFFFFFFFFL;
    }

    private static long z(float z) {
        return Float.floatToRawIntBits(z) & 0xFFFFFFFFL;
    }

    /** The vertex order above is Sodium's as of 0.9; a version that lays boxes out differently keeps its own writer. */
    private static boolean matchesSodium() {
        if (ByteOrder.nativeOrder() != ByteOrder.LITTLE_ENDIAN)
            return false;
        int[][] plain = {{5, 4, 0, 1}, {2, 3, 7, 6}, {5, 1, 2, 6}, {1, 0, 3, 2}, {0, 4, 7, 3}, {4, 5, 6, 7}};
        try {
            for (boolean mirror : new boolean[]{false, true}) {
                ModelCuboid box = new ModelCuboid(0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, mirror, 64, 64, EnumSet.allOf(Direction.class));
                for (int face = 0; face < plain.length; face++) {
                    int normal = mirror && face == 2 ? 4 : mirror && face == 4 ? 2 : face;
                    if (box.normals[face] != normal || !box.shouldDrawFace(face))
                        return false;
                    for (int v = 0; v < 4; v++)
                        if (box.positions[face * 4 + v] != plain[face][mirror ? 3 - v : v])
                            return false;
                }
                for (Direction direction : Direction.values()) {
                    ModelCuboid one = new ModelCuboid(0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, mirror, 64, 64, EnumSet.of(direction));
                    int mask = (int) CULL_MASK.get(one);
                    for (int face = 0; face < plain.length; face++)
                        if (one.shouldDrawFace(face) != ((mask & 1 << face) != 0))
                            return false;
                }
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // Another mod's hook on Sodium's writer would be skipped here
    private static boolean isModified(Class<?> target) {
        for (Method method : target.getDeclaredMethods()) {
            MixinMerged merged = method.getAnnotation(MixinMerged.class);
            if (merged != null && !merged.mixin().startsWith("net.caffeinemc.mods.sodium.") && !DirectVertexBuffers.harmless(merged.mixin(), method)) {
                LoggerFactory.getLogger("atomplus/perf").info("Fast model boxes disabled for {}: modified by {}", target.getSimpleName(), merged.mixin());
                return true;
            }
        }
        return false;
    }
}
//?}
