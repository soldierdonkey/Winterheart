package io.github.soldierdonkey2.winterheart_extra_gore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * How a corpse is posed: where each part is attached and how it is turned. Shared by the renderer and by the effects,
 * which need to know where in the world a wound is. The two poses were matched by eye to the corpse in a running game.
 * <p>
 * Model space is that of vanilla's player model, in pixels: x to the corpse's left, y down, z to its back, with the
 * origin in the middle of the bottom of the block.
 */
public record Stance(Joint hips, Joint head, Joint rightArm, Joint leftArm, Joint rightLeg, Joint leftLeg) {
    /**
     * x is to the corpse's left, `up` above the bottom of the block and `back` behind its middle, in model pixels; the
     * angles are degrees, applied x first. The torso hangs off the hips.
     */
    public record Joint(float x, float up, float back, float xTurn, float yTurn, float zTurn) {
        /** A point given in this joint's own space, in model space. */
        public Vector3f toModel(float localX, float localY, float localZ) {
            Quaternionf turn = new Quaternionf().rotationZYX((float) Math.toRadians(zTurn),
                    (float) Math.toRadians(yTurn), (float) Math.toRadians(xTurn));
            return turn.transform(new Vector3f(localX, localY, localZ)).add(x, -up, back);
        }
    }

    /** Slumped sitting on the floor, legs spread forwards. The arms' x is that of the side of the torso. */
    private static final Stance LYING = new Stance(
            new Joint(0, 1.7F, 1.5F, 8.5F, 0, 0),
            new Joint(0, 13.6F, -0.3F, 18, 0, 0),
            new Joint(-4, 13.6F, -0.2F, 3.5F, 0, 0),
            new Joint(4, 13.6F, -0.2F, 3.5F, 0, 0),
            new Joint(-2, 2.2F, 1.1F, -89, 22, 0),
            new Joint(2, 2.2F, 1.1F, -89, -22, 0));
    /** Hanging by the neck from the hook above. */
    private static final Stance HANGING = new Stance(
            new Joint(0, 8, 0.75F, 5, 0, 0),
            new Joint(0, 20, -0.3F, 40, 0, 0),
            new Joint(-4, 19.85F, -0.1F, 0, 0, 0),
            new Joint(4, 19.85F, -0.1F, 0, 0, 0),
            new Joint(-2, 8, 0.75F, 0, 0, 1.3F),
            new Joint(2, 8, 0.75F, 0, 0, -1.3F));

    public static Stance of(boolean hanging) {
        return hanging ? HANGING : LYING;
    }

    /** Where a model space point is in the world, for a corpse at `pos` facing `facing`. */
    public static Vec3 toWorld(BlockPos pos, Direction facing, Vector3f model) {
        double turn = Math.toRadians(180 - facing.toYRot());
        double x = -model.x / 16, z = model.z / 16;
        return new Vec3(pos.getX() + 0.5 + x * Math.cos(turn) + z * Math.sin(turn),
                pos.getY() - model.y / 16,
                pos.getZ() + 0.5 - x * Math.sin(turn) + z * Math.cos(turn));
    }
}
