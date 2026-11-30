package io.github.soldierdonkey2.winterheart_extra_gore.client;

import io.github.soldierdonkey2.winterheart_extra_gore.Part;
import net.minecraft.client.renderer.RenderType;

import java.util.Set;

import static io.github.soldierdonkey2.winterheart_extra_gore.client.Mesh.at;

/**
 * The torso, in its own space: x -4..4, y -12 (neck) to 0 (hips), z -2 (front) to 2. The chest opens once the chest
 * skin or heart is gone, the belly once the stomach, liver or intestines are. Each half shows whichever of its organs
 * remain. A sitting corpse's belly opens less far down, as its legs pass through the bottom of the torso.
 */
final class Torso {
    private static final SkinBox BODY = new SkinBox(16, 16, -4, -12, -2, 8, 12, 4, 0);
    private static final SkinBox JACKET = new SkinBox(16, 32, -4, -12, -2, 8, 12, 4, 0.25F);

    /** The holes in the front, one text row per skin row from the neck down, columns from the corpse's right. */
    private static final String[] CHEST_HOLE = {
            "........",
            "..###...",
            ".#####..",
            ".######.",
            "..#####.",
            "........",
            "........",
            "........",
            "........",
            "........",
            "........",
            "........"};
    private static final String[] BELLY_HOLE = {
            "........",
            "........",
            "........",
            "........",
            "........",
            ".####.#.",
            ".######.",
            "..#####.",
            ".######.",
            "..##.#..",
            "........",
            "........"};

    /** The rows each half takes up, in y. */
    private static final float NECK = -11.3F;
    private static final float DIAPHRAGM = -7;
    private static final float PELVIS = -1.6F;
    /** The same for a sitting corpse, with the last row of the belly left closed. */
    private static final float SITTING_PELVIS = -3;
    private static final int SITTING_CLOSED_ROW = 9;
    /** How tall the coils of a sitting corpse are, compared with a hanging one. */
    private static final float SITTING_COILS = 0.55F;
    private static final float COILS_TOP = -4.45F;
    /** The inside of the cavity: how far it reaches to the sides and back. */
    private static final float SIDE = 3.6F;
    private static final float BACK = 1.6F;
    private static final float OPENING = -1.99F;

    private Torso() {}

    static void draw(Mesh mesh, RenderType skin, RenderType outer, Set<Part> removed, boolean sitting) {
        boolean chest = removed.contains(Part.CHEST_SKIN) || removed.contains(Part.HEART);
        boolean belly = removed.contains(Part.STOMACH) || removed.contains(Part.LIVER)
                || removed.contains(Part.INTESTINES);
        boolean[][] open = new boolean[12][8];
        for (int row = 0; row < 12; row++) {
            for (int column = 0; column < 8; column++) {
                open[row][column] = chest && CHEST_HOLE[row].charAt(column) == '#'
                        || belly && BELLY_HOLE[row].charAt(column) == '#' && !(sitting && row == SITTING_CLOSED_ROW);
            }
        }

        BODY.draw(mesh, skin, false);
        front(mesh, BODY, skin, open);
        JACKET.draw(mesh, outer, false);
        front(mesh, JACKET, outer, open);
        if (!chest && !belly) {
            return;
        }
        tornEdges(mesh, open);
        if (chest) {
            cavity(mesh, NECK, DIAPHRAGM, true, !belly);
            ribs(mesh);
            if (!removed.contains(Part.HEART)) {
                heart(mesh);
            }
        }
        if (belly) {
            cavity(mesh, DIAPHRAGM, sitting ? SITTING_PELVIS : PELVIS, !chest, true);
            if (!removed.contains(Part.LIVER)) {
                liver(mesh);
            }
            if (removed.contains(Part.STOMACH)) {
                tornStomach(mesh);
            } else {
                stomach(mesh);
            }
            if (!removed.contains(Part.INTESTINES)) {
                mesh.pose().pushPose();
                if (sitting) {
                    mesh.pose().translate(0, COILS_TOP, 0);
                    mesh.pose().scale(1, SITTING_COILS, 1);
                    mesh.pose().translate(0, -COILS_TOP, 0);
                }
                intestines(mesh);
                mesh.pose().popPose();
            }
        }
    }

    private static void front(Mesh mesh, SkinBox box, RenderType type, boolean[][] open) {
        for (int row = 0; row < 12; row++) {
            for (int column = 0; column < 8; column++) {
                if (!open[row][column]) {
                    box.frontPixel(mesh, type, column, row);
                }
            }
        }
    }

    /** A ragged lip of raw flesh on the skin side of every edge of a hole. */
    private static void tornEdges(Mesh mesh, boolean[][] open) {
        int[][] sides = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int row = 1; row < 11; row++) {
            for (int column = 1; column < 7; column++) {
                if (!open[row][column]) {
                    continue;
                }
                for (int[] side : sides) {
                    if (open[row + side[1]][column + side[0]]) {
                        continue;
                    }
                    // Two halves of different widths, so the lip isn't a straight line.
                    for (int half = 0; half < 2; half++) {
                        float width = 0.18F + 0.14F * ((column * 7 + row * 3 + half * 5 + side[0] + 2) % 4);
                        float x = -4 + column + (side[0] > 0 ? 1 : side[0] < 0 ? -width : half * 0.5F);
                        float y = -12 + row + (side[1] > 0 ? 1 : side[1] < 0 ? -width : half * 0.5F);
                        float w = side[0] == 0 ? 0.5F : width, h = side[1] == 0 ? 0.5F : width;
                        Gore.FLESH.box(mesh, x, y, -2.42F + 0.04F * half, x + w, y + h, -1.9F);
                    }
                }
            }
        }
    }

    /** The walls of one half, facing inwards. */
    private static void cavity(Mesh mesh, float top, float bottom, boolean ceiling, boolean floor) {
        float height = bottom - top, depth = BACK - OPENING;
        Gore.CAVITY.face(mesh, at(-SIDE, top, BACK), at(-SIDE, bottom, BACK), at(SIDE, bottom, BACK),
                at(SIDE, top, BACK), 2 * SIDE, height, 0, 0, 0, -1);
        Gore.CAVITY.face(mesh, at(-SIDE, top, OPENING), at(-SIDE, bottom, OPENING), at(-SIDE, bottom, BACK),
                at(-SIDE, top, BACK), depth, height, 2, 1, 0, 0);
        Gore.CAVITY.face(mesh, at(SIDE, top, BACK), at(SIDE, bottom, BACK), at(SIDE, bottom, OPENING),
                at(SIDE, top, OPENING), depth, height, 4, -1, 0, 0);
        if (ceiling) {
            Gore.CAVITY.face(mesh, at(-SIDE, top, OPENING), at(-SIDE, top, BACK), at(SIDE, top, BACK),
                    at(SIDE, top, OPENING), 2 * SIDE, depth, 6, 0, 1, 0);
        }
        if (floor) {
            Gore.CAVITY.face(mesh, at(-SIDE, bottom, BACK), at(-SIDE, bottom, OPENING), at(SIDE, bottom, OPENING),
                    at(SIDE, bottom, BACK), 2 * SIDE, depth, 8, 0, -1, 0);
        }
        // Spine down the back wall.
        for (float y = top + 0.2F; y + 0.9F < bottom; y += 1.25F) {
            Gore.BONE.box(mesh, -0.65F, y, 0.9F, 0.65F, y + 0.9F, BACK);
        }
    }

    /** The ribs over the heart, on the corpse's left, are snapped off to show what lies behind. */
    private static void ribs(Mesh mesh) {
        float[] rows = {-10.6F, -9.35F, -8.1F};
        for (int row = 0; row < rows.length; row++) {
            float y = rows[row];
            for (int side = -1; side <= 1; side += 2) {
                // Each rib drops a little from the breastbone outwards, then runs back to the spine.
                if (side < 0 || row == 0) {
                    box(mesh, Gore.BONE, side, 0.35F, y, -1.9F, 1.8F, y + 0.4F, -1.5F);
                }
                float from = side < 0 || row == 0 ? 1.8F : 2.4F + 0.2F * row;
                box(mesh, Gore.BONE, side, from, y + 0.2F, -1.85F, 3.1F, y + 0.6F, -1.45F);
                box(mesh, Gore.BONE, side, 3.1F, y + 0.35F, -1.8F, SIDE, y + 0.75F, BACK);
            }
        }
        // The breastbone, broken below the top ribs.
        Gore.BONE.box(mesh, -0.4F, -11.0F, -1.95F, 0.4F, -9.9F, -1.5F);
        Gore.BONE.box(mesh, -0.5F, -9.9F, -1.9F, 0F, -9.4F, -1.5F);
    }

    /** A box mirrored to one side of the body. */
    private static void box(Mesh mesh, Gore gore, int side, float x0, float y0, float z0, float x1, float y1,
            float z1) {
        gore.box(mesh, Math.min(side * x0, side * x1), y0, z0, Math.max(side * x0, side * x1), y1, z1);
    }

    private static void heart(Mesh mesh) {
        Gore.HEART.box(mesh, -0.1F, -10.0F, -1.7F, 2.4F, -7.9F, 0.4F);
        Gore.HEART.box(mesh, 0.5F, -7.9F, -1.45F, 1.9F, -7.25F, 0.2F);
        Gore.HEART.box(mesh, 0.1F, -11.1F, -1.0F, 0.8F, -10.0F, -0.3F);
        Gore.HEART.box(mesh, 1.3F, -10.6F, -0.9F, 1.9F, -10.0F, -0.3F);
    }

    /** Upper belly, to the corpse's right. */
    private static void liver(Mesh mesh) {
        Gore.LIVER.box(mesh, -3.45F, -6.85F, -1.85F, -0.1F, -5.15F, 0.8F);
        Gore.LIVER.box(mesh, -3.25F, -5.15F, -1.65F, -1.6F, -4.45F, 0.6F);
        Gore.LIVER.box(mesh, -0.1F, -6.65F, -1.6F, 0.75F, -5.85F, 0.6F);
    }

    /** Upper belly, to the corpse's left. */
    private static void stomach(Mesh mesh) {
        Gore.STOMACH.box(mesh, 0.85F, -6.5F, -1.8F, 3.0F, -4.7F, 0.4F);
        Gore.STOMACH.box(mesh, 0.15F, -5.4F, -1.6F, 0.85F, -4.5F, 0.1F);
        Gore.STOMACH.box(mesh, 1.5F, -7.0F, -1.3F, 2.3F, -6.5F, -0.4F);
    }

    /** What is left where the stomach was ripped out: the ragged ends it hung from. */
    private static void tornStomach(Mesh mesh) {
        Gore.STOMACH.box(mesh, 1.6F, -7.0F, -1.7F, 2.3F, -6.2F, -1.0F);
        Gore.STOMACH.box(mesh, 1.95F, -6.2F, -1.6F, 2.2F, -5.2F, -1.3F);
        Gore.STOMACH.box(mesh, 0.1F, -4.9F, -1.5F, 1.0F, -4.4F, -0.8F);
        Gore.FLESH.box(mesh, 2.7F, -6.2F, -0.6F, SIDE, -5.2F, 0.5F);
        Gore.FLESH.box(mesh, 1.2F, -5.6F, 0.6F, 2.4F, -4.9F, BACK);
    }

    /** Coils across the lower belly, with gaps between them and a second layer behind. */
    private static void intestines(Mesh mesh) {
        Gore.INTESTINE.box(mesh, -2.9F, -4.45F, -1.8F, 2.4F, -3.75F, -1.0F);
        Gore.INTESTINE.box(mesh, 1.9F, -4.2F, -1.55F, 2.95F, -3.0F, -0.7F);
        Gore.INTESTINE.box(mesh, -2.2F, -3.55F, -1.97F, 2.6F, -2.85F, -1.15F);
        Gore.INTESTINE.box(mesh, -2.95F, -3.4F, -1.6F, -1.95F, -2.0F, -0.75F);
        Gore.INTESTINE.box(mesh, -2.3F, -2.55F, -1.85F, 2.7F, -1.85F, -1.0F);
        Gore.INTESTINE.box(mesh, -1.4F, -4.2F, -0.8F, 0.2F, -2.0F, 0.4F);
        Gore.INTESTINE.box(mesh, 0.5F, -4.0F, -0.6F, 3.2F, -3.1F, 0.7F);
        Gore.INTESTINE.box(mesh, -3.2F, -4.1F, -0.5F, -1.2F, -3.2F, 0.8F);
    }
}
