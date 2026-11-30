package io.github.soldierdonkey2.winterheart_extra_gore.client;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * A torn end: a cut surface lying on one face of a body box, ragged lumps of flesh around it and a jutting bone.
 */
final class Stumps {
    /** How far the cut surface sits off the face, clear of the skin's outer layer. */
    private static final float LIFT = 0.3F;

    /** Lumps as {across, along, width, height, depth} in shares of the face, the depth in model pixels. */
    private static final float[][] LUMPS = {
            {0.04F, 0.10F, 0.22F, 0.24F, 0.75F}, {0.70F, 0.04F, 0.24F, 0.30F, 0.45F},
            {0.80F, 0.55F, 0.17F, 0.34F, 0.90F}, {0.30F, 0.74F, 0.30F, 0.21F, 0.55F},
            {0.06F, 0.58F, 0.18F, 0.28F, 0.35F}, {0.42F, 0.08F, 0.18F, 0.16F, 0.30F},
            {0.56F, 0.62F, 0.15F, 0.18F, 1.15F}};

    private Stumps() {}

    /**
     * Draws a stump on the face of the box {x0, y0, z0, x1, y1, z1} that looks towards `out`. The bone is `bone`
     * pixels thick and reaches `reach` pixels out of the face.
     */
    static void draw(Mesh mesh, Direction out, float[] box, float bone, float reach) {
        int axis = out.getAxis().ordinal();
        int first = axis == 0 ? 2 : 0;
        int second = axis == 1 ? 2 : 1;
        float sign = out.getAxisDirection().getStep();
        float surface = (sign > 0 ? box[axis + 3] : box[axis]) + sign * LIFT;
        float a0 = box[first], a = box[first + 3] - a0;
        float b0 = box[second], b = box[second + 3] - b0;

        Gore.CUT.whole(mesh, point(axis, first, second, surface, a0, b0),
                point(axis, first, second, surface, a0, b0 + b),
                point(axis, first, second, surface, a0 + a, b0 + b),
                point(axis, first, second, surface, a0 + a, b0),
                Vec3.atLowerCornerOf(out.getNormal()));

        for (float[] lump : LUMPS) {
            prism(mesh, Gore.FLESH, axis, first, second, surface - sign * 0.1F, surface + sign * lump[4],
                    a0 + lump[0] * a, b0 + lump[1] * b, lump[2] * a, lump[3] * b);
        }
        // The bone sits a little behind the middle, with a splinter beside it and marrow on its broken end.
        float boneA = a0 + (a - bone) / 2, boneB = b0 + (b - bone) * 0.55F;
        prism(mesh, Gore.BONE, axis, first, second, surface - sign * 0.2F, surface + sign * reach, boneA, boneB, bone,
                bone);
        prism(mesh, Gore.BONE, axis, first, second, surface + sign * reach, surface + sign * (reach + 0.5F), boneA,
                boneB, bone * 0.4F, bone * 0.55F);
        float end = surface + sign * (reach + 0.02F);
        Gore.MARROW.whole(mesh, point(axis, first, second, end, boneA + bone * 0.4F, boneB),
                point(axis, first, second, end, boneA + bone * 0.4F, boneB + bone),
                point(axis, first, second, end, boneA + bone, boneB + bone),
                point(axis, first, second, end, boneA + bone, boneB),
                Vec3.atLowerCornerOf(out.getNormal()));
    }

    private static void prism(Mesh mesh, Gore gore, int axis, int first, int second, float from, float to, float a,
            float b, float width, float height) {
        float[] low = point(axis, first, second, Math.min(from, to), a, b);
        float[] high = point(axis, first, second, Math.max(from, to), a + width, b + height);
        gore.box(mesh, low[0], low[1], low[2], high[0], high[1], high[2]);
    }

    private static float[] point(int axis, int first, int second, float along, float a, float b) {
        float[] point = new float[3];
        point[axis] = along;
        point[first] = a;
        point[second] = b;
        return point;
    }
}
