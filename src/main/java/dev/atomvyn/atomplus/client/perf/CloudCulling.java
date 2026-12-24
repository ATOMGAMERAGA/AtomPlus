package dev.atomvyn.atomplus.client.perf;

//? if >= 26.2 {
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * Keeps the cloud faces that can be on screen. Vanilla draws every cloud around the camera, over 50,000 faces at the
 * default cloud distance and most of them behind or beside the view. Faces keep vanilla's order, so blending is unchanged.
 */
public final class CloudCulling {
    private static final int FACE_BYTES = 3;
    private static final int TILE_SHIFT = 4;
    private static final int TILE_CELLS = 1 << TILE_SHIFT;
    private static final int TILES = 32;
    private static final int FIRST_CELL = -TILES * TILE_CELLS / 2;
    private static final float CELL_BLOCKS = 12.0F, HEIGHT_BLOCKS = 4.0F;
    private static final float EXACT = 1.001F;
    /** Kept beyond the edge of the screen, so turning the camera refills the buffer every few frames and not in each one. */
    private static final float MARGIN = 1.25F;

    /** The projection the level is drawn with, view bobbing and nausea included. */
    public static final Matrix4f projection = new Matrix4f();

    private ByteBuffer faces;
    private short[] faceTiles = new short[0];
    private int faceCount;
    private final boolean[] present = new boolean[TILES * TILES], drawn = new boolean[TILES * TILES];
    private final float[] planes = new float[16];
    private final Matrix4f matrix = new Matrix4f();
    private float offsetX, offsetY, offsetZ;

    /** Direct memory for vanilla's mesh builder to fill; hand it to {@link #accept} afterwards. */
    public ByteBuffer scratch(int bytes) {
        if (this.faces == null || this.faces.capacity() < bytes) {
            MemoryUtil.memFree(this.faces);
            this.faces = MemoryUtil.memAlloc(bytes);
        }
        return this.faces.clear();
    }

    public void accept(ByteBuffer built) {
        this.faceCount = built.position() / FACE_BYTES;
        if (this.faceTiles.length < this.faceCount)
            this.faceTiles = new short[this.faceCount];
        Arrays.fill(this.present, false);
        for (int face = 0, at = 0; face < this.faceCount; face++, at += FACE_BYTES) {
            int flags = built.get(at + 2);
            int tile = tile(built.get(at) << 1 | flags >> 7 & 1, built.get(at + 1) << 1 | flags >> 6 & 1);
            this.faceTiles[face] = (short) tile;
            this.present[tile] = true;
        }
    }

    static int tile(int cellX, int cellZ) {
        return (cellZ - FIRST_CELL >> TILE_SHIFT) * TILES + (cellX - FIRST_CELL >> TILE_SHIFT);
    }

    /** @param x camera-relative position of the camera's own cloud cell, as in vanilla's CloudInfo offset */
    public void view(Matrix4fc projection, Matrix4fc modelView, float x, float y, float z) {
        projection.mul(modelView, this.matrix);
        this.offsetX = x;
        this.offsetY = y;
        this.offsetZ = z;
    }

    /** Whether a tile that is on screen now was left out of the buffer. */
    public boolean missesVisible() {
        this.setPlanes(EXACT);
        for (int tile = 0; tile < TILES * TILES; tile++) {
            if (this.present[tile] && !this.drawn[tile] && this.isVisible(tile))
                return true;
        }
        return false;
    }

    /** Writes the faces of all tiles on screen or close to it. */
    public void write(ByteBuffer target) {
        this.setPlanes(EXACT);
        for (int tile = 0; tile < TILES * TILES; tile++) {
            this.drawn[tile] = this.present[tile] && this.isVisible(tile);
        }
        // Boxes that reach behind the camera can pass the exact planes and fail the wider ones, so this only adds tiles.
        this.setPlanes(MARGIN);
        for (int tile = 0; tile < TILES * TILES; tile++) {
            this.drawn[tile] |= this.present[tile] && this.isVisible(tile);
        }
        long source = MemoryUtil.memAddress0(this.faces), start = MemoryUtil.memAddress(target), to = start;
        for (int face = 0; face < this.faceCount; face++) {
            if (this.drawn[this.faceTiles[face]]) {
                long from = source + (long) face * FACE_BYTES;
                MemoryUtil.memPutShort(to, MemoryUtil.memGetShort(from));
                MemoryUtil.memPutByte(to + 2, MemoryUtil.memGetByte(from + 2));
                to += FACE_BYTES;
            }
        }
        target.position(target.position() + (int) (to - start));
    }

    public int faceCount() {
        return this.faceCount;
    }

    public void close() {
        MemoryUtil.memFree(this.faces);
        this.faces = null;
        this.faceCount = 0;
    }

    /** The four sides of the view, moved outwards by {@code scale}. Near and far are left to the GPU. */
    private void setPlanes(float scale) {
        Matrix4f m = this.matrix;
        for (int side = 0; side < 4; side++) {
            float sign = (side & 1) == 0 ? 1 : -1;
            boolean horizontal = side < 2;
            this.planes[side * 4] = m.m03() * scale + sign * (horizontal ? m.m00() : m.m01());
            this.planes[side * 4 + 1] = m.m13() * scale + sign * (horizontal ? m.m10() : m.m11());
            this.planes[side * 4 + 2] = m.m23() * scale + sign * (horizontal ? m.m20() : m.m21());
            this.planes[side * 4 + 3] = m.m33() * scale + sign * (horizontal ? m.m30() : m.m31());
        }
    }

    private boolean isVisible(int tile) {
        float minX = (tile % TILES * TILE_CELLS + FIRST_CELL) * CELL_BLOCKS + this.offsetX;
        float minZ = (tile / TILES * TILE_CELLS + FIRST_CELL) * CELL_BLOCKS + this.offsetZ;
        float size = TILE_CELLS * CELL_BLOCKS;
        for (int p = 0; p < 16; p += 4) {
            float a = this.planes[p], b = this.planes[p + 1], c = this.planes[p + 2];
            float farthest = a * (a > 0 ? minX + size : minX) + b * (b > 0 ? this.offsetY + HEIGHT_BLOCKS : this.offsetY)
                    + c * (c > 0 ? minZ + size : minZ) + this.planes[p + 3];
            if (farthest < 0)
                return false;
        }
        return true;
    }
}
//?}
