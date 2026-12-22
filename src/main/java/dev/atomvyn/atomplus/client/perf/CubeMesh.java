package dev.atomvyn.atomplus.client.perf;

//? if >= 26.4 {
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.ARGB;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteOrder;
import java.util.Arrays;

/**
 * A model cube flattened to arrays: its distinct corners, and for each vertex the corner it sits on and its texture
 * coordinates. A cube has 24 vertices on 8 corners, so a third of the position transforms are left, and the vertices are
 * written with a few wide stores. The bytes are the ones vanilla's addVertex writes.
 */
public final class CubeMesh {
    /** Position, color, texture, overlay, light and normal. */
    public static final int ENTITY_STRIDE = 36;
    /** Position, color, texture and light. */
    public static final int BLOCK_STRIDE = 28;

    public static final boolean SUPPORTED = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN
            && DefaultVertexFormat.ENTITY.getVertexSize() == ENTITY_STRIDE
            && DefaultVertexFormat.BLOCK.getVertexSize() == BLOCK_STRIDE;

    private static final long LOW = 0xFFFFFFFFL;

    private final ModelPart.Polygon[] polygons;
    private final float[] corners;
    private final byte[] cornerOf;
    private final long[] uvs;
    private final int[] polygonEnds;

    private CubeMesh(ModelPart.Polygon[] polygons, float[] corners, byte[] cornerOf, long[] uvs, int[] polygonEnds) {
        this.polygons = polygons;
        this.corners = corners;
        this.cornerOf = cornerOf;
        this.uvs = uvs;
        this.polygonEnds = polygonEnds;
    }

    public static CubeMesh of(ModelPart.Polygon[] source) {
        ModelPart.Polygon[] polygons = source.clone();
        int vertices = 0;
        for (ModelPart.Polygon polygon : polygons) {
            vertices += polygon.vertices().length;
        }
        float[] corners = new float[vertices * 3];
        byte[] cornerOf = new byte[vertices];
        long[] uvs = new long[vertices];
        int[] ends = new int[polygons.length];
        int cornerCount = 0;
        int vertexIndex = 0;
        for (int p = 0; p < polygons.length; p++) {
            for (ModelPart.Vertex vertex : polygons[p].vertices()) {
                float x = vertex.worldX();
                float y = vertex.worldY();
                float z = vertex.worldZ();
                int corner = 0;
                while (corner < cornerCount && !(same(corners[corner * 3], x) && same(corners[corner * 3 + 1], y) && same(corners[corner * 3 + 2], z))) {
                    corner++;
                }
                if (corner == cornerCount) {
                    // Only a modded cube gets here; it keeps vanilla's path
                    if (corner > Byte.MAX_VALUE) {
                        return null;
                    }
                    corners[corner * 3] = x;
                    corners[corner * 3 + 1] = y;
                    corners[corner * 3 + 2] = z;
                    cornerCount++;
                }
                cornerOf[vertexIndex] = (byte) corner;
                uvs[vertexIndex++] = pack(vertex.u(), vertex.v());
            }
            ends[p] = vertexIndex;
        }
        return new CubeMesh(polygons, Arrays.copyOf(corners, cornerCount * 3), cornerOf, uvs, ends);
    }

    /** Whether the cube still has the polygons this mesh was made from. */
    public boolean matches(ModelPart.Polygon[] current) {
        ModelPart.Polygon[] own = this.polygons;
        if (own.length != current.length) {
            return false;
        }
        for (int i = 0; i < own.length; i++) {
            if (own[i] != current[i]) {
                return false;
            }
        }
        return true;
    }

    public int vertices() {
        return this.uvs.length;
    }

    public void write(long pointer, PoseStack.Pose pose, int light, int overlay, int color, Scratch scratch) {
        float[] corners = this.corners;
        int cornerCount = corners.length / 3;
        long[] xy = scratch.xy(cornerCount);
        long[] zColor = scratch.zColor;
        Matrix4f m = pose.pose();
        float m00 = m.m00(), m01 = m.m01(), m02 = m.m02();
        float m10 = m.m10(), m11 = m.m11(), m12 = m.m12();
        float m20 = m.m20(), m21 = m.m21(), m22 = m.m22();
        float m30 = m.m30(), m31 = m.m31(), m32 = m.m32();
        long packedColor = (long) ARGB.toABGR(color) << 32;
        for (int i = 0, at = 0; i < cornerCount; i++, at += 3) {
            float x = corners[at];
            float y = corners[at + 1];
            float z = corners[at + 2];
            xy[i] = pack(transform(m00, m10, m20, m30, x, y, z), transform(m01, m11, m21, m31, x, y, z));
            zColor[i] = Float.floatToRawIntBits(transform(m02, m12, m22, m32, x, y, z)) & LOW | packedColor;
        }

        long overlayLight = overlay & LOW | (long) light << 32;
        byte[] cornerOf = this.cornerOf;
        long[] uvs = this.uvs;
        int vertex = 0;
        for (int p = 0; p < this.polygons.length; p++) {
            int normal = packNormal(pose.transformNormal(this.polygons[p].normal(), scratch.normal));
            for (int end = this.polygonEnds[p]; vertex < end; vertex++) {
                int corner = cornerOf[vertex];
                putEntity(pointer, xy[corner], zColor[corner], uvs[vertex], overlayLight, normal);
                pointer += ENTITY_STRIDE;
            }
        }
    }

    public static void writeQuad(long pointer, boolean entity, PoseStack.Pose pose, BakedQuad quad, QuadInstance instance, Scratch scratch) {
        Matrix4f m = pose.pose();
        int normal = entity ? packNormal(pose.transformNormal(quad.direction().getUnitVec3f(), scratch.normal)) : 0;
        int emission = quad.materialInfo().lightEmission();
        int tint = instance.getColor();
        int overlay = instance.overlayCoords();
        for (int vertex = 0; vertex < 4; vertex++) {
            Vector3fc position = quad.position(vertex);
            float x = position.x();
            float y = position.y();
            float z = position.z();
            long xy = pack(transform(m.m00(), m.m10(), m.m20(), m.m30(), x, y, z), transform(m.m01(), m.m11(), m.m21(), m.m31(), x, y, z));
            int color = ARGB.toABGR(ARGB.scaleRGB(tint, (int) instance.getBrightness(vertex)));
            long zColor = Float.floatToRawIntBits(transform(m.m02(), m.m12(), m.m22(), m.m32(), x, y, z)) & LOW | (long) color << 32;
            // Already u in the low half and v in the high one, as in the vertex
            long uv = quad.packedUV(vertex);
            int light = instance.getLightCoordsWithEmission(vertex, emission);
            if (entity) {
                putEntity(pointer, xy, zColor, uv, overlay & LOW | (long) light << 32, normal);
                pointer += ENTITY_STRIDE;
            } else {
                MemoryUtil.memPutLong(pointer, xy);
                MemoryUtil.memPutLong(pointer + 8L, zColor);
                MemoryUtil.memPutLong(pointer + 16L, uv);
                MemoryUtil.memPutInt(pointer + 24L, light);
                pointer += BLOCK_STRIDE;
            }
        }
    }

    private static void putEntity(long pointer, long xy, long zColor, long uv, long overlayLight, int normal) {
        MemoryUtil.memPutLong(pointer, xy);
        MemoryUtil.memPutLong(pointer + 8L, zColor);
        MemoryUtil.memPutLong(pointer + 16L, uv);
        MemoryUtil.memPutLong(pointer + 24L, overlayLight);
        MemoryUtil.memPutInt(pointer + 32L, normal);
    }

    // The same order of operations as JOML's transformPosition, so the result has the same bits
    private static float transform(float mx, float my, float mz, float offset, float x, float y, float z) {
        return org.joml.Math.fma(mx, x, org.joml.Math.fma(my, y, org.joml.Math.fma(mz, z, offset)));
    }

    private static int packNormal(Vector3f normal) {
        return normalByte(normal.x()) | normalByte(normal.y()) << 8 | normalByte(normal.z()) << 16;
    }

    private static int normalByte(float component) {
        return (int) (Math.clamp(component, -1.0F, 1.0F) * 127.0F) & 0xFF;
    }

    private static long pack(float low, float high) {
        return Float.floatToRawIntBits(low) & LOW | (long) Float.floatToRawIntBits(high) << 32;
    }

    private static boolean same(float a, float b) {
        return Float.floatToRawIntBits(a) == Float.floatToRawIntBits(b);
    }

    /** Working memory for one thread. */
    public static final class Scratch {
        /** Models and items are built on the render thread; anything else keeps vanilla's path. */
        public static final Scratch RENDER_THREAD = new Scratch();

        private final Vector3f normal = new Vector3f();
        private long[] xy = new long[8];
        private long[] zColor = new long[8];

        private long[] xy(int corners) {
            if (this.xy.length < corners) {
                this.xy = new long[corners];
                this.zColor = new long[corners];
            }
            return this.xy;
        }
    }
}
//?}
