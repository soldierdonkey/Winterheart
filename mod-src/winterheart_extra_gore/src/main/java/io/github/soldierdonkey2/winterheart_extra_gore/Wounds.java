package io.github.soldierdonkey2.winterheart_extra_gore;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static io.github.soldierdonkey2.winterheart_extra_gore.Part.*;

/** Where on a placed corpse blood comes from. */
final class Wounds {
    /** Points on the torso, in the torso's own space. */
    private static final float[] NECK = {0, -12.3F, 0};
    private static final float[] CHEST = {0, -9, -2.4F};
    private static final float[] BELLY = {0, -4, -2.4F};
    private static final float[] MIDDLE = {0, -6, -2.4F};
    private static final float SHOULDER_X = 4.4F;
    private static final float SHOULDER_Y = -10;
    private static final float HIP_X = 2;
    private static final float HIP_Y = 0.4F;

    private Wounds() {}

    /** Where cutting a part off bleeds from. */
    static Vec3 of(BlockPos pos, BlockState corpse, Part part) {
        Stance stance = Stance.of(ButcheryCorpse.isHanging(corpse));
        Vector3f point = switch (part) {
            case HEAD -> torso(stance, NECK);
            case RIGHT_ARM -> torso(stance, new float[] {-SHOULDER_X, SHOULDER_Y, 0});
            case LEFT_ARM -> torso(stance, new float[] {SHOULDER_X, SHOULDER_Y, 0});
            case RIGHT_LEG -> torso(stance, new float[] {-HIP_X, HIP_Y, 0});
            case LEFT_LEG -> torso(stance, new float[] {HIP_X, HIP_Y, 0});
            case CHEST_SKIN, HEART -> torso(stance, CHEST);
            case STOMACH, LIVER, INTESTINES -> torso(stance, BELLY);
            case TORSO -> torso(stance, MIDDLE);
        };
        return Stance.toWorld(pos, ButcheryCorpse.facing(corpse), point);
    }

    /**
     * Every open wound of a corpse missing `removed`: on the torso where a part came off it or opened it, and with the
     * torso gone, on the end of each part left over.
     */
    static List<Vec3> open(BlockPos pos, BlockState corpse, Set<Part> removed) {
        List<Vec3> wounds = new ArrayList<>();
        if (!removed.contains(TORSO)) {
            for (Part part : List.of(HEAD, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG)) {
                if (removed.contains(part)) {
                    wounds.add(of(pos, corpse, part));
                }
            }
            if (removed.contains(CHEST_SKIN) || removed.contains(HEART)) {
                wounds.add(of(pos, corpse, HEART));
            }
            if (removed.contains(STOMACH) || removed.contains(LIVER) || removed.contains(INTESTINES)) {
                wounds.add(of(pos, corpse, STOMACH));
            }
            return wounds;
        }
        Stance stance = Stance.of(ButcheryCorpse.isHanging(corpse));
        List<Vector3f> ends = new ArrayList<>();
        if (!removed.contains(HEAD)) {
            ends.add(stance.head().toModel(0, 0.6F, 0));
        }
        if (!removed.contains(RIGHT_ARM)) {
            ends.add(stance.rightArm().toModel(0, 2, 0));
        }
        if (!removed.contains(LEFT_ARM)) {
            ends.add(stance.leftArm().toModel(0, 2, 0));
        }
        if (!removed.contains(RIGHT_LEG)) {
            ends.add(stance.rightLeg().toModel(0, -0.4F, 0));
        }
        if (!removed.contains(LEFT_LEG)) {
            ends.add(stance.leftLeg().toModel(0, -0.4F, 0));
        }
        ends.forEach(end -> wounds.add(Stance.toWorld(pos, ButcheryCorpse.facing(corpse), end)));
        return wounds;
    }

    private static Vector3f torso(Stance stance, float[] point) {
        return stance.hips().toModel(point[0], point[1], point[2]);
    }
}
