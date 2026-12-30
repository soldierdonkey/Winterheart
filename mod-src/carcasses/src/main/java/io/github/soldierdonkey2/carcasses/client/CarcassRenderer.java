package io.github.soldierdonkey2.carcasses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.soldierdonkey2.carcasses.CarcassBlock;
import io.github.soldierdonkey2.carcasses.CarcassBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.state.BlockState;

final class CarcassRenderer implements BlockEntityRenderer<CarcassBlockEntity> {
    @Override
    public void render(CarcassBlockEntity carcass, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        BlockState block = carcass.getBlockState();
        CarcassMesh mesh = CarcassLayouts.get(carcass.state().species(), block.getValue(CarcassBlock.POSE));
        if (mesh == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - block.getValue(CarcassBlock.FACING).toYRot()));
        mesh.draw(carcass.state(), pose, buffers, light, overlay);
        pose.popPose();
    }
}
