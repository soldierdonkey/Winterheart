package io.github.soldierdonkey2.winterheart_butchery_fixes;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Starts a piglin brute corpse bleeding, as a cleaver click does on other carcasses (see
 * {@code docs/features/carcass-butchering.md}, "Bleeding"). Butchery's block tick does the rest. Not covered:
 * {@code Instant Bleeding} (the brute always bleeds over time) and the blood puddle without a grate.
 */
public final class BruteBleeding {
    private static final TagKey<Item> FORGE_CLEAVER = ItemTags.create(new ResourceLocation("forge", "cleaver"));
    private static final TagKey<Item> COMMON_CLEAVER = ItemTags.create(new ResourceLocation("c", "cleaver"));
    private static final int HANGING = 1;

    public static void click(BlockState state, Level level, BlockPos pos, Player player) {
        ItemStack held = player.getMainHandItem();
        BlockEntity entity = level.getBlockEntity(pos);
        if (level.isClientSide || entity == null || !(held.is(FORGE_CLEAVER) || held.is(COMMON_CLEAVER))
                || !(state.getBlock().getStateDefinition().getProperty("blockstate") instanceof IntegerProperty pose)
                || state.getValue(pose) != HANGING || entity.getPersistentData().getBoolean(Carcasses.BLEEDING)) {
            return;
        }
        player.swing(InteractionHand.MAIN_HAND, true);
        level.playSound(null, pos, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.BLOCKS, 1, 1);
        level.playSound(null, pos, SoundEvents.HONEY_BLOCK_HIT, SoundSource.BLOCKS, 1, 1);
        entity.getPersistentData().putBoolean(Carcasses.BLEEDING, true);
        entity.setChanged();
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
    }

    private BruteBleeding() {
    }
}
