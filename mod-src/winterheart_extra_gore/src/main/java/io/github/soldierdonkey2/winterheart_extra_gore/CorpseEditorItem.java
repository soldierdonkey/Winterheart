package io.github.soldierdonkey2.winterheart_extra_gore;

import io.github.soldierdonkey2.winterheart_extra_gore.client.CorpseEditorScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/** The dev item for posing corpses: using it on one, in creative, opens {@link CorpseEditorScreen}. */
final class CorpseEditorItem extends Item {
    CorpseEditorItem(Properties properties) {
        super(properties);
    }

    /** Before the block's own use, which would open Butchery's corpse inventory. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockEntity corpse = level.getBlockEntity(context.getClickedPos());
        Player player = context.getPlayer();
        if (player == null || corpse == null || !ButcheryCorpse.is(corpse)) {
            return InteractionResult.PASS;
        }
        if (!player.isCreative()) {
            if (level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("winterheart_extra_gore.editor.creative_only"), true);
            }
            return InteractionResult.FAIL;
        }
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CorpseEditorScreen.open(corpse));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
