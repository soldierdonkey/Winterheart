package io.github.soldierdonkey2.winterheart_extra_gore.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws quads and boxes in model pixels, in the axes of vanilla's player model: x to the corpse's left, y down,
 * z to its back. The pose stack must already be scaled to match.
 */
final class Mesh {
    private final PoseStack pose;
    private final MultiBufferSource buffers;
    private final int light;

    Mesh(PoseStack pose, MultiBufferSource buffers, int light) {
        this.pose = pose;
        this.buffers = buffers;
        this.light = light;
    }

    PoseStack pose() {
        return pose;
    }

    /**
     * A flat quad. Corners go top left, bottom left, bottom right, top right as the texture sees them, each
     * {x, y, z}; uv is {u0, v0, u1, v1} from 0 to 1.
     */
    void quad(RenderType type, float[] topLeft, float[] bottomLeft, float[] bottomRight, float[] topRight, float[] uv,
            float nx, float ny, float nz) {
        // Fetched for every quad: asking for another render type ends the batch of a shared buffer.
        VertexConsumer buffer = buffers.getBuffer(type);
        vertex(buffer, topLeft, uv[0], uv[1], nx, ny, nz);
        vertex(buffer, bottomLeft, uv[0], uv[3], nx, ny, nz);
        vertex(buffer, bottomRight, uv[2], uv[3], nx, ny, nz);
        vertex(buffer, topRight, uv[2], uv[1], nx, ny, nz);
    }

    private void vertex(VertexConsumer buffer, float[] at, float u, float v, float nx, float ny, float nz) {
        buffer.vertex(pose.last().pose(), at[0], at[1], at[2])
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(pose.last().normal(), nx, ny, nz)
                .endVertex();
    }

    static float[] at(float x, float y, float z) {
        return new float[] {x, y, z};
    }

    static RenderType solid(ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    static RenderType overlay(ResourceLocation texture) {
        return RenderType.entityTranslucent(texture);
    }
}
