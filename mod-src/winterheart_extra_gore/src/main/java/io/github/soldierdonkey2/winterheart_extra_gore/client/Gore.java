package io.github.soldierdonkey2.winterheart_extra_gore.client;

import io.github.soldierdonkey2.winterheart_extra_gore.WinterheartExtraGore;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import static io.github.soldierdonkey2.winterheart_extra_gore.client.Mesh.at;

/**
 * Flesh, bone and organ surfaces from the texture atlas that python/butchery_articulation/gen_gore_textures.py
 * writes: 64x64, in 16x16 tiles.
 */
enum Gore {
    FLESH(0, 0),
    CUT(1, 0),
    BONE(2, 0),
    MARROW(3, 0),
    CAVITY(0, 1),
    HEART(1, 1),
    LIVER(2, 1),
    STOMACH(3, 1),
    INTESTINE(0, 2);

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(WinterheartExtraGore.MOD_ID, "textures/entity/gore.png");
    private static final float ATLAS = 64;
    private static final float TILE = 16;
    /** Keeps sampling inside a tile. */
    private static final float INSET = 0.05F;

    private final float left;
    private final float top;

    Gore(int column, int row) {
        this.left = column * TILE;
        this.top = row * TILE;
    }

    static RenderType type() {
        return Mesh.solid(TEXTURE);
    }

    /** The whole tile stretched over one quad, for cut surfaces with a rim. */
    void whole(Mesh mesh, float[] topLeft, float[] bottomLeft, float[] bottomRight, float[] topRight, Vec3 normal) {
        mesh.quad(type(), topLeft, bottomLeft, bottomRight, topRight, uv(0, 0, TILE, TILE),
                (float) normal.x, (float) normal.y, (float) normal.z);
    }

    /** A box from corner to corner, textured at two texels per model pixel. */
    void box(Mesh mesh, float x0, float y0, float z0, float x1, float y1, float z1) {
        float w = x1 - x0, h = y1 - y0, d = z1 - z0;
        // Shifts the sample by the box's position, so neighbouring boxes don't repeat each other.
        float shift = (Math.abs(x0 * 3 + y0 * 5 + z0 * 7)) % 8;
        face(mesh, at(x0, y0, z0), at(x0, y1, z0), at(x1, y1, z0), at(x1, y0, z0), w, h, shift, 0, 0, -1);
        face(mesh, at(x1, y0, z1), at(x1, y1, z1), at(x0, y1, z1), at(x0, y0, z1), w, h, shift, 0, 0, 1);
        face(mesh, at(x0, y0, z1), at(x0, y1, z1), at(x0, y1, z0), at(x0, y0, z0), d, h, shift, -1, 0, 0);
        face(mesh, at(x1, y0, z0), at(x1, y1, z0), at(x1, y1, z1), at(x1, y0, z1), d, h, shift, 1, 0, 0);
        face(mesh, at(x0, y0, z1), at(x0, y0, z0), at(x1, y0, z0), at(x1, y0, z1), w, d, shift, 0, -1, 0);
        face(mesh, at(x0, y1, z0), at(x0, y1, z1), at(x1, y1, z1), at(x1, y1, z0), w, d, shift, 0, 1, 0);
    }

    /** One flat quad, `width` x `height` model pixels. */
    void face(Mesh mesh, float[] topLeft, float[] bottomLeft, float[] bottomRight, float[] topRight, float width,
            float height, float shift, float nx, float ny, float nz) {
        float w = Math.min(TILE, Math.max(1, width * 2)), h = Math.min(TILE, Math.max(1, height * 2));
        float u = Math.min(shift, TILE - w), v = Math.min(shift, TILE - h);
        mesh.quad(type(), topLeft, bottomLeft, bottomRight, topRight, uv(u, v, w, h), nx, ny, nz);
    }

    private float[] uv(float u, float v, float width, float height) {
        return new float[] {(left + u + INSET) / ATLAS, (top + v + INSET) / ATLAS,
                (left + u + width - INSET) / ATLAS, (top + v + height - INSET) / ATLAS};
    }
}
