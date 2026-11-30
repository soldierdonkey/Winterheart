package io.github.soldierdonkey2.winterheart_extra_gore.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.soldierdonkey2.winterheart_extra_gore.ButcheryCorpse;
import io.github.soldierdonkey2.winterheart_extra_gore.CorpseStates;
import io.github.soldierdonkey2.winterheart_extra_gore.Part;
import io.github.soldierdonkey2.winterheart_extra_gore.Stance;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Set;

/**
 * Draws a player corpse part by part from the owner's skin, posed as in {@link Stance}, leaving out the removed parts
 * and showing what is underneath.
 */
final class CorpseRenderer implements BlockEntityRenderer<BlockEntity> {
    @Override
    public void render(BlockEntity corpse, float partialTick, PoseStack pose, MultiBufferSource buffers, int light,
            int overlay) {
        Level level = corpse.getLevel();
        // A block entity that is not in the world is a preview of a Butchery stage, as on JEI's carcass page.
        boolean placed = level != null && level.getBlockEntity(corpse.getBlockPos()) == corpse;
        Set<Part> removed = placed ? CorpseStates.removed(corpse)
                : ButcheryCorpse.removedAtStage(corpse.getBlockState());
        boolean hanging = ButcheryCorpse.isHanging(corpse.getBlockState());
        Stance stance = Stance.of(hanging);
        Direction facing = ButcheryCorpse.facing(corpse.getBlockState());

        CorpseSkins.Skin skin = CorpseSkins.of(corpse);
        RenderType base = Mesh.solid(skin.texture());
        RenderType outer = Mesh.overlay(skin.texture());
        Mesh mesh = new Mesh(pose, buffers, light);

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
        pose.scale(-1 / 16F, -1 / 16F, 1 / 16F);

        boolean torso = !removed.contains(Part.TORSO);
        boolean looseGut = torso && removed.contains(Part.STOMACH) && !removed.contains(Part.INTESTINES);
        // Stump faces are named in model axes, where y points down: DOWN is a box's upper face and UP its lower one.
        if (torso) {
            enter(pose, stance.hips(), 0);
            Torso.draw(mesh, base, outer, removed, !hanging);
            if (removed.contains(Part.HEAD)) {
                Stumps.draw(mesh, Direction.DOWN, new float[] {-2.6F, -12, -1.8F, 2.6F, -12, 1.8F}, 1.4F, 1.5F);
            }
            if (removed.contains(Part.RIGHT_ARM)) {
                Stumps.draw(mesh, Direction.WEST, new float[] {-4, -11.8F, -1.8F, -4, -8.2F, 1.8F}, 1.2F, 1.4F);
            }
            if (removed.contains(Part.LEFT_ARM)) {
                Stumps.draw(mesh, Direction.EAST, new float[] {4, -11.8F, -1.8F, 4, -8.2F, 1.8F}, 1.2F, 1.4F);
            }
            if (removed.contains(Part.RIGHT_LEG)) {
                Stumps.draw(mesh, Direction.UP, new float[] {-3.8F, 0, -1.8F, -0.2F, 0, 1.8F}, 1.3F, 1.5F);
            }
            if (removed.contains(Part.LEFT_LEG)) {
                Stumps.draw(mesh, Direction.UP, new float[] {0.2F, 0, -1.8F, 3.8F, 0, 1.8F}, 1.3F, 1.5F);
            }
            if (looseGut && hanging) {
                float time = level == null ? 0 : level.getGameTime() % 24000 + partialTick;
                LooseGut.hanging(mesh, time, Math.floorMod(corpse.getBlockPos().hashCode(), 628) / 100F);
            }
            pose.popPose();
        }
        if (looseGut && !hanging) {
            LooseGut.sitting(mesh);
        }

        if (!removed.contains(Part.HEAD)) {
            enter(pose, stance.head(), 0);
            new SkinBox(0, 0, -4, -8, -4, 8, 8, 8, 0).draw(mesh, base);
            new SkinBox(32, 0, -4, -8, -4, 8, 8, 8, 0.5F).draw(mesh, outer);
            if (!torso) {
                Stumps.draw(mesh, Direction.UP, new float[] {-2.4F, 0.2F, -1.8F, 2.4F, 0.2F, 1.8F}, 1.4F, 1.4F);
            }
            pose.popPose();
        }

        int arm = skin.slim() ? 3 : 4;
        arm(mesh, stance.rightArm(), -1, arm, base, outer, removed.contains(Part.RIGHT_ARM), torso);
        arm(mesh, stance.leftArm(), 1, arm, base, outer, removed.contains(Part.LEFT_ARM), torso);
        leg(mesh, stance.rightLeg(), new SkinBox(0, 16, -2, 0, -2, 4, 12, 4, 0),
                new SkinBox(0, 32, -2, 0, -2, 4, 12, 4, 0.25F), base, outer, removed.contains(Part.RIGHT_LEG),
                torso, hanging);
        leg(mesh, stance.leftLeg(), new SkinBox(16, 48, -2, 0, -2, 4, 12, 4, 0),
                new SkinBox(0, 48, -2, 0, -2, 4, 12, 4, 0.25F), base, outer, removed.contains(Part.LEFT_LEG),
                torso, hanging);
        pose.popPose();
    }

    /** Moves to a joint, `outwards` pixels further to the side it is on. The caller pops the pose. */
    private static void enter(PoseStack pose, Stance.Joint joint, float outwards) {
        pose.pushPose();
        pose.translate(joint.x() + Math.signum(joint.x()) * outwards, -joint.up(), joint.back());
        pose.mulPose(Axis.ZP.rotationDegrees(joint.zTurn()));
        pose.mulPose(Axis.YP.rotationDegrees(joint.yTurn()));
        pose.mulPose(Axis.XP.rotationDegrees(joint.xTurn()));
    }

    /** side is -1 for the corpse's right and 1 for its left. */
    private static void arm(Mesh mesh, Stance.Joint joint, int side, int width, RenderType base, RenderType outer,
            boolean gone, boolean torso) {
        if (gone) {
            return;
        }
        enter(mesh.pose(), joint, width / 2F);
        float x = -width / 2F;
        new SkinBox(side < 0 ? 40 : 32, side < 0 ? 16 : 48, x, 0, -2, width, 12, 4, 0).draw(mesh, base);
        new SkinBox(side < 0 ? 40 : 48, side < 0 ? 32 : 48, x, 0, -2, width, 12, 4, 0.25F).draw(mesh, outer);
        if (!torso) {
            float inner = -side * width / 2F;
            Stumps.draw(mesh, side < 0 ? Direction.EAST : Direction.WEST,
                    new float[] {inner, 0.2F, -1.8F, inner, 3.8F, 1.8F}, 1.2F, 1.2F);
        }
        mesh.pose().popPose();
    }

    private static void leg(Mesh mesh, Stance.Joint joint, SkinBox box, SkinBox layer, RenderType base, RenderType outer,
            boolean gone, boolean torso, boolean hanging) {
        // Sitting, the missing leg leaves a torn end sticking forwards out of the hips.
        if (gone && (hanging || !torso)) {
            return;
        }
        enter(mesh.pose(), joint, 0);
        if (gone) {
            Gore.FLESH.box(mesh, -1.7F, 0, -1.7F, 1.7F, 1.2F, 1.7F);
            Stumps.draw(mesh, Direction.UP, new float[] {-1.7F, 0, -1.7F, 1.7F, 1.2F, 1.7F}, 1.3F, 1.4F);
        } else {
            box.draw(mesh, base);
            layer.draw(mesh, outer);
            if (!torso) {
                Stumps.draw(mesh, Direction.DOWN, new float[] {-1.8F, 0, -1.8F, 1.8F, 0, 1.8F}, 1.3F, 1.5F);
            }
        }
        mesh.pose().popPose();
    }
}
