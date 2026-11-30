package io.github.soldierdonkey2.winterheart_extra_gore.client;

import net.minecraft.client.renderer.RenderType;

import static io.github.soldierdonkey2.winterheart_extra_gore.client.Mesh.at;

/**
 * One box of the vanilla 64x64 skin layout: its texture offset (u, v), its corner and size in model pixels, and how
 * far the outer layer is puffed out.
 */
record SkinBox(int u, int v, float x, float y, float z, int width, int height, int depth, float inflate) {
    private static final float SKIN = 64;

    void draw(Mesh mesh, RenderType type) {
        draw(mesh, type, true);
    }

    /** All faces, or all but the front (north) one, which an open torso draws pixel by pixel. */
    void draw(Mesh mesh, RenderType type, boolean front) {
        float x0 = x - inflate, y0 = y - inflate, z0 = z - inflate;
        float x1 = x + width + inflate, y1 = y + height + inflate, z1 = z + depth + inflate;
        int w = width, h = height, d = depth;
        if (front) {
            mesh.quad(type, at(x0, y0, z0), at(x0, y1, z0), at(x1, y1, z0), at(x1, y0, z0),
                    uv(u + d, v + d, w, h), 0, 0, -1);
        }
        mesh.quad(type, at(x1, y0, z1), at(x1, y1, z1), at(x0, y1, z1), at(x0, y0, z1),
                uv(u + d + w + d, v + d, w, h), 0, 0, 1);
        mesh.quad(type, at(x0, y0, z1), at(x0, y1, z1), at(x0, y1, z0), at(x0, y0, z0),
                uv(u, v + d, d, h), -1, 0, 0);
        mesh.quad(type, at(x1, y0, z0), at(x1, y1, z0), at(x1, y1, z1), at(x1, y0, z1),
                uv(u + d + w, v + d, d, h), 1, 0, 0);
        // Upper face (smallest y), then the lower one, whose texture is flipped.
        mesh.quad(type, at(x0, y0, z1), at(x0, y0, z0), at(x1, y0, z0), at(x1, y0, z1),
                uv(u + d, v, w, d), 0, -1, 0);
        mesh.quad(type, at(x0, y1, z1), at(x0, y1, z0), at(x1, y1, z0), at(x1, y1, z1),
                new float[] {(u + d + w) / SKIN, v / SKIN, (u + d + w + w) / SKIN, (v + d) / SKIN}, 0, 1, 0);
    }

    /** One texel of the front face: column from the corpse's right, row from the top. */
    void frontPixel(Mesh mesh, RenderType type, int column, int row) {
        float pixelWidth = (width + 2 * inflate) / width;
        float pixelHeight = (height + 2 * inflate) / height;
        float x0 = x - inflate + column * pixelWidth, x1 = x0 + pixelWidth;
        float y0 = y - inflate + row * pixelHeight, y1 = y0 + pixelHeight;
        float front = z - inflate;
        mesh.quad(type, at(x0, y0, front), at(x0, y1, front), at(x1, y1, front), at(x1, y0, front),
                uv(u + depth + column, v + depth + row, 1, 1), 0, 0, -1);
    }

    private static float[] uv(int left, int top, int width, int height) {
        return new float[] {left / SKIN, top / SKIN, (left + width) / SKIN, (top + height) / SKIN};
    }
}
