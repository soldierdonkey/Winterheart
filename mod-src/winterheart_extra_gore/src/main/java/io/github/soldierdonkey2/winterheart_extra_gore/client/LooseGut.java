package io.github.soldierdonkey2.winterheart_extra_gore.client;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The gut that spills from an opened belly until the intestines are cut out: loops swinging from a hanging corpse, or
 * a still coil in and beside the belly of a sitting one.
 */
final class LooseGut {
    private static final float THICKNESS = 0.63F;

    /** In the torso's space: a loop hanging over the legs and a loose end below it, from inside the belly. */
    private static final float[][] LOOP = {
            {1.2F, -3.2F, -1.0F}, {1.3F, -2.4F, -2.8F}, {1.6F, 0.0F, -3.1F}, {1.5F, 2.8F, -3.0F},
            {0.8F, 5.0F, -2.95F}, {-0.4F, 5.5F, -2.95F}, {-1.5F, 4.2F, -3.0F}, {-1.3F, 1.2F, -3.1F},
            {-1.7F, -1.6F, -2.8F}, {-1.3F, -3.0F, -1.0F}};
    private static final float[][] END = {
            {0.2F, -2.6F, -1.0F}, {0.1F, -1.8F, -2.9F}, {-0.2F, 1.0F, -3.5F}, {0.1F, 3.6F, -3.6F},
            {0.5F, 6.4F, -3.4F}, {0.2F, 9.2F, -3.1F}};

    /** In model space, y down with the floor at 0: a coil between the legs, and one over the right leg to its side. */
    private static final float[][] COIL = {
            {1.2F, -5.2F, 0.0F}, {1.1F, -5.0F, -2.0F}, {0.6F, -3.6F, -3.3F}, {0.0F, -0.7F, -3.9F},
            {-1.0F, -0.6F, -4.9F}, {-0.8F, -0.6F, -6.3F}, {0.8F, -0.6F, -6.8F}, {1.7F, -0.6F, -5.4F},
            {0.4F, -1.6F, -4.9F}, {-0.7F, -0.6F, -5.7F}, {0.2F, -0.6F, -7.9F}, {1.9F, -0.6F, -8.5F}};
    private static final float[][] SPILL = {
            {-1.3F, -4.8F, 0.0F}, {-1.8F, -5.0F, -2.1F}, {-3.3F, -5.1F, -2.7F}, {-5.5F, -4.0F, -2.9F},
            {-6.3F, -0.9F, -3.1F}, {-7.7F, -0.6F, -2.0F}, {-7.2F, -0.6F, -0.4F}, {-5.9F, -0.6F, -0.6F},
            {-6.1F, -0.6F, -1.8F}};

    /** Where the hanging gut leaves the belly and how far below that it reaches, in y. */
    private static final float ANCHOR = -2.4F;
    private static final float REACH = 11.6F;

    private LooseGut() {}

    /** Swinging from a hanging torso. `time` is in ticks; `phase` keeps corpses from swinging together. */
    static void hanging(Mesh mesh, float time, float phase) {
        float sideways = 0.9F * (float) Math.sin(time * 0.085 + phase);
        // Only ever away from the body, so the gut doesn't pass into the legs.
        float outwards = -0.3F * (1 + (float) Math.sin(time * 0.061 + phase * 1.7));
        tube(mesh, swung(LOOP, sideways, outwards));
        tube(mesh, swung(END, sideways * 1.15F, outwards));
    }

    /** Lying still around a sitting corpse. */
    static void sitting(Mesh mesh) {
        tube(mesh, COIL);
        tube(mesh, SPILL);
    }

    /** The points moved by the swing, the lower ones further. */
    private static float[][] swung(float[][] points, float sideways, float outwards) {
        float[][] moved = new float[points.length][];
        for (int i = 0; i < points.length; i++) {
            float[] point = points[i];
            float share = (float) Math.pow(Math.max(0, point[1] - ANCHOR) / REACH, 1.3);
            moved[i] = new float[] {point[0] + sideways * share, point[1], point[2] + outwards * share};
        }
        return moved;
    }

    /** A box along each stretch between two points, reaching a little past both to close the bends. */
    private static void tube(Mesh mesh, float[][] points) {
        PoseStack pose = mesh.pose();
        Vector3f down = new Vector3f(0, 1, 0);
        for (int i = 0; i + 1 < points.length; i++) {
            Vector3f from = new Vector3f(points[i][0], points[i][1], points[i][2]);
            Vector3f along = new Vector3f(points[i + 1][0], points[i + 1][1], points[i + 1][2]).sub(from);
            float length = along.length();
            // Every other stretch is thinner, which reads as the folds of a gut.
            float half = i % 2 == 0 ? THICKNESS : THICKNESS * 0.82F;
            pose.pushPose();
            pose.translate(from.x, from.y, from.z);
            pose.mulPose(new Quaternionf().rotationTo(down, along.normalize()));
            Gore.INTESTINE.box(mesh, -half, -half * 0.6F, -half, half, length + half * 0.6F, half);
            pose.popPose();
        }
    }
}
