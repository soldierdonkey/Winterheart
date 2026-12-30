package io.github.soldierdonkey2.carcasses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.soldierdonkey2.carcasses.CarcassState;
import io.github.soldierdonkey2.carcasses.Carcasses;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * A carcass layout in one pose, as quads. They are in blocks, for a carcass facing north, with the origin at the
 * bottom centre of its block.
 */
final class CarcassMesh {
    private static final RenderType GORE = RenderType.entityCutoutNoCull(
            new ResourceLocation(Carcasses.MOD_ID, "textures/entity/gore.png"));
    /** In texels. Keeps a face from picking up its neighbour in the texture along its edge. */
    private static final float EDGE = 0.02F;

    /** What must hold for a quad to be drawn. A null {@code drained} means either; bleeding counts as drained. */
    record When(Set<String> present, Set<String> gone, Boolean drained) {
        boolean holds(CarcassState state) {
            if (drained != null && drained != (state.drained() || state.bleed() > 0)) {
                return false;
            }
            for (String part : present) {
                if (state.removed().contains(part)) {
                    return false;
                }
            }
            return state.removed().containsAll(gone);
        }
    }

    /** Quads with the same condition, 8 numbers a vertex: position, texture, normal. */
    private record Group(When when, float[] vertices) {}

    private final RenderType hideType;
    private final List<Group> hide;
    private final List<Group> gore;
    private final AABB bounds;

    private CarcassMesh(ResourceLocation texture, List<Group> hide, List<Group> gore, AABB bounds) {
        hideType = RenderType.entityCutoutNoCull(texture);
        this.hide = hide;
        this.gore = gore;
        this.bounds = bounds;
    }

    /** Draws hide first, then gore: two batches. The pose stack must be at the bottom centre, turned to the facing. */
    void draw(CarcassState state, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        draw(hide, hideType, state, pose, buffers, light, overlay);
        draw(gore, GORE, state, pose, buffers, light, overlay);
    }

    private static void draw(List<Group> groups, RenderType type, CarcassState state, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        VertexConsumer buffer = null;
        PoseStack.Pose last = pose.last();
        for (Group group : groups) {
            if (!group.when.holds(state)) {
                continue;
            }
            if (buffer == null) {
                buffer = buffers.getBuffer(type);
            }
            float[] v = group.vertices;
            for (int i = 0; i < v.length; i += 8) {
                buffer.vertex(last.pose(), v[i], v[i + 1], v[i + 2]).color(255, 255, 255, 255).uv(v[i + 3], v[i + 4])
                        .overlayCoords(overlay).uv2(light).normal(last.normal(), v[i + 5], v[i + 6], v[i + 7])
                        .endVertex();
            }
        }
    }

    /** How far the whole, fresh animal reaches, in blocks. */
    AABB bounds() {
        return bounds;
    }

    /** Size of the whole, fresh animal, in pixels, to compare with tools/preview_layout.py. */
    String describe() {
        int quads = 0;
        for (List<Group> groups : List.of(hide, gore)) {
            for (Group group : groups) {
                quads += group.when.holds(CarcassState.DEFAULT) ? group.vertices.length / 32 : 0;
            }
        }
        return String.format(Locale.ROOT, "%d quads, [%.1f %.1f %.1f] to [%.1f %.1f %.1f]", quads, bounds.minX * 16,
                bounds.minY * 16, bounds.minZ * 16, bounds.maxX * 16, bounds.maxY * 16, bounds.maxZ * 16);
    }

    static final class Builder {
        private final ResourceLocation texture;
        private final List<Group> hide = new ArrayList<>();
        private final List<Group> gore = new ArrayList<>();
        private AABB bounds;

        Builder(ResourceLocation texture) {
            this.texture = texture;
        }

        /** Adds a quad given in pose space: pixels, with x and y pointing the other way than in blocks. */
        void add(boolean isHide, When when, Vector3f[] corners, Vector3f normal, float[] uv, float[] textureSize) {
            float u = Math.signum(uv[2] - uv[0]) * EDGE;
            float v = Math.signum(uv[3] - uv[1]) * EDGE;
            float[] us = {uv[0] + u, uv[0] + u, uv[2] - u, uv[2] - u};
            float[] vs = {uv[1] + v, uv[3] - v, uv[3] - v, uv[1] + v};
            float[] vertices = new float[32];
            for (int i = 0; i < 4; i++) {
                float x = -corners[i].x / 16;
                float y = -corners[i].y / 16;
                float z = corners[i].z / 16;
                float[] vertex = {x, y, z, us[i] / textureSize[0], vs[i] / textureSize[1], -normal.x, -normal.y,
                        normal.z};
                System.arraycopy(vertex, 0, vertices, 8 * i, 8);
                if (when.holds(CarcassState.DEFAULT)) {
                    AABB point = new AABB(x, y, z, x, y, z);
                    bounds = bounds == null ? point : bounds.minmax(point);
                }
            }
            (isHide ? hide : gore).add(new Group(when, vertices));
        }

        CarcassMesh build() {
            AABB size = bounds == null ? new AABB(0, 0, 0, 1, 1, 1) : bounds;
            return new CarcassMesh(texture, merge(hide), merge(gore), size);
        }

        /** Joins neighbours with the same condition, so that it is checked once. */
        private static List<Group> merge(List<Group> groups) {
            List<Group> merged = new ArrayList<>();
            int end;
            for (int start = 0; start < groups.size(); start = end) {
                When when = groups.get(start).when;
                end = start;
                while (end < groups.size() && groups.get(end).when.equals(when)) {
                    end++;
                }
                float[] vertices = new float[32 * (end - start)];
                for (int i = start; i < end; i++) {
                    System.arraycopy(groups.get(i).vertices, 0, vertices, 32 * (i - start), 32);
                }
                merged.add(new Group(when, vertices));
            }
            return List.copyOf(merged);
        }
    }
}
