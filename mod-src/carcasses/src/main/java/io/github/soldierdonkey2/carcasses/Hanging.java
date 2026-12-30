package io.github.soldierdonkey2.carcasses;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;

/** Hanging a carcass from a hook, rope or chain. */
final class Hanging {
    static final TagKey<Block> SUPPORTS =
            TagKey.create(Registries.BLOCK, new ResourceLocation(Carcasses.MOD_ID, "hanging_supports"));

    private Hanging() {}

    /**
     * Hangs the held carcass below the clicked support. PASS means it is no support, and the click goes on. FAIL ends
     * it, so that a carcass that can't hang isn't laid against the support instead.
     */
    static InteractionResult use(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockState support = level.getBlockState(context.getClickedPos());
        if (player == null || player.isSecondaryUseActive() || !support.is(SUPPORTS)) {
            return InteractionResult.PASS;
        }
        CarcassState state = CarcassState.of(stack);
        Species species = SpeciesFiles.get(state.species());
        if (species == null || !species.canHang()) {
            return InteractionResult.FAIL;
        }
        BlockPos pos = context.getClickedPos().below();
        if (!level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.below())) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("carcasses.hang.no_room"), true);
            }
            return InteractionResult.FAIL;
        }
        VoxelShape shape = species.hitboxes().get(CarcassPose.HANGING);
        if (!level.isUnobstructed(null, shape.move(pos.getX(), pos.getY(), pos.getZ()))
                || !player.mayUseItemAt(pos, Direction.DOWN, stack)) {
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server) {
            Direction facing = support.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING)
                    .orElse(player.getDirection().getOpposite());
            BlockState block = Carcasses.CARCASS.get().defaultBlockState()
                    .setValue(CarcassBlock.POSE, CarcassPose.HANGING).setValue(CarcassBlock.FACING, facing);
            if (!hang(server, pos, block, state, player)) {
                return InteractionResult.FAIL;
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean hang(ServerLevel level, BlockPos pos, BlockState block, CarcassState state,
            Player player) {
        BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlock(pos, block, Block.UPDATE_ALL_IMMEDIATE)) {
            return false;
        }
        // Item.useOn reports a placed block to other mods by itself, but this runs before it.
        if (ForgeEventFactory.onBlockPlace(player, before, Direction.DOWN)) {
            before.restore(true, false);
            return false;
        }
        if (level.getBlockEntity(pos) instanceof CarcassBlockEntity carcass) {
            carcass.setState(state);
        }
        CarcassEffects.hang(level, pos);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, block));
        return true;
    }
}
