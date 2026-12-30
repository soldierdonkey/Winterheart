package io.github.soldierdonkey2.carcasses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.soldierdonkey2.carcasses.CarcassPose;
import io.github.soldierdonkey2.carcasses.CarcassState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws the item as the lying carcass, in the state the item carries. */
public final class CarcassItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static CarcassItemRenderer instance;

    private CarcassItemRenderer(Minecraft game) {
        super(game.getBlockEntityRenderDispatcher(), game.getEntityModels());
    }

    public static CarcassItemRenderer get() {
        if (instance == null) {
            instance = new CarcassItemRenderer(Minecraft.getInstance());
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        CarcassState state = CarcassState.of(stack);
        CarcassMesh mesh = CarcassLayouts.get(state.species(), CarcassPose.LYING);
        if (mesh == null) {
            return;
        }
        // Centred, so that an animal of any shape sits in the middle of its slot.
        AABB bounds = mesh.bounds();
        Vec3 centre = bounds.getCenter();
        pose.pushPose();
        pose.translate(0.5 - centre.x, 0.5 - centre.y, 0.5 - centre.z);
        mesh.draw(state, pose, buffers, light, overlay);
        pose.popPose();
    }
}
