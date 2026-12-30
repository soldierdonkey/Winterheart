package io.github.soldierdonkey2.carcasses;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** What a click with a tool does to a carcass: it starts to bleed, or loses the next cut. */
final class Butchering {
    private Butchering() {}

    static InteractionResult use(BlockState block, Level level, BlockPos pos, Player player, InteractionHand hand,
            BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !(level.getBlockEntity(pos) instanceof CarcassBlockEntity carcass)) {
            return InteractionResult.PASS;
        }
        CarcassState state = carcass.state();
        Species species = SpeciesFiles.get(state.species());
        if (species == null) {
            return InteractionResult.PASS;
        }
        CarcassPose pose = block.getValue(CarcassBlock.POSE);
        ItemStack tool = player.getItemInHand(hand);
        if (!state.drained() && species.bleeding().isPresent()) {
            if (pose != CarcassPose.HANGING || state.bleed() > 0 || !species.bleeding().get().isTool(tool)) {
                return InteractionResult.PASS;
            }
            if (level instanceof ServerLevel server) {
                carcass.setState(state.withBleed(1));
                CarcassEffects.startBleeding(server, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        List<Species.Cut> cuts = species.possible(pose, state.removed()).stream().filter(cut -> cut.isTool(tool))
                .toList();
        if (cuts.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            Species.Cut cut = cuts.get(level.random.nextInt(cuts.size()));
            if (!cut(server, pos, block, carcass, species, cut, player, tool, hit)) {
                return InteractionResult.FAIL;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean cut(ServerLevel level, BlockPos pos, BlockState block, CarcassBlockEntity carcass,
            Species species, Species.Cut cut, Player player, ItemStack tool,
            BlockHitResult hit) {
        LootTable table = level.getServer().getLootData().getLootTable(cut.lootTable());
        if (table == LootTable.EMPTY) {
            Carcasses.LOGGER.error("[Carcasses] {} can't be cut: there is no loot table {}", species.id(),
                    cut.lootTable());
            return false;
        }
        // A block's loot, plus the player, so that Looting works; Forge allows extra parameters. There is no
        // THIS_ENTITY, as loot that other mods add to living cows would then be added to every cut.
        List<ItemStack> loot = table.getRandomItems(new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, block)
                .withParameter(LootContextParams.BLOCK_ENTITY, carcass)
                .withParameter(LootContextParams.TOOL, tool)
                .withParameter(LootContextParams.KILLER_ENTITY, player)
                .create(LootContextParamSets.BLOCK));
        tool.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(InteractionHand.MAIN_HAND));

        CarcassPose pose = block.getValue(CarcassBlock.POSE);
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(block));
        CarcassEffects.cut(level, pos, CarcassBlock.toWorld(pos, block, cut.wounds().get(pose)));

        Set<String> removed = new HashSet<>(carcass.state().removed());
        removed.addAll(cut.parts());
        if (species.isUsedUp(pose, removed)) {
            level.removeBlock(pos, false);
        } else {
            carcass.setState(carcass.state().withRemoved(removed));
        }
        // In front of the place that was clicked: an item that starts inside the carcass is flung blocks away.
        // Not Block.popResource, which obeys the rule about block drops.
        Vec3 out = hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.2));
        for (ItemStack stack : loot) {
            ItemEntity item = new ItemEntity(level, out.x, out.y - 0.125, out.z, stack);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
        return true;
    }

    /** Every tick of a hanging carcass. The count is saved with the chunk, so it stops and goes on with it. */
    static void tick(ServerLevel level, BlockPos pos, BlockState block, CarcassBlockEntity carcass) {
        CarcassState state = carcass.state();
        if (state.bleed() == 0 || state.drained()) {
            return;
        }
        Species species = SpeciesFiles.get(state.species());
        if (species == null || species.bleeding().isEmpty()) {
            return;
        }
        Species.Bleeding bleeding = species.bleeding().get();
        if (state.bleed() >= bleeding.ticks()) {
            carcass.setState(state.withDrained());
            return;
        }
        carcass.countBleed();
        CarcassEffects.drip(level, pos, CarcassBlock.toWorld(pos, block, bleeding.wound()));
    }
}
