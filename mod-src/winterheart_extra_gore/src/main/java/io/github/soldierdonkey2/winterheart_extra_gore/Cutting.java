package io.github.soldierdonkey2.winterheart_extra_gore;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Takes over butchering: a right-click on a drained corpse with a cutting tool removes a random part the rules allow,
 * in place of Butchery's fixed order. A corpse given a fixed order of its own follows that, whatever the rules say.
 */
public final class Cutting {
    private Cutting() {}

    /**
     * Gives a corpse we know nothing about its uncut state as soon as a player starts breaking it, so that Butchery
     * drops it as a whole one. The break event is too late: the game has read the block state by then.
     */
    @SubscribeEvent
    public static void startBreaking(PlayerInteractEvent.LeftClickBlock event) {
        treatAsWhole(event.getLevel(), event.getPos());
    }

    private static void treatAsWhole(Level level, BlockPos pos) {
        if (!level.isClientSide && CutRules.player().isPresent()) {
            BlockEntity corpse = level.getBlockEntity(pos);
            if (corpse != null && ButcheryCorpse.is(corpse)) {
                CorpseStates.resetUnsaved(corpse);
            }
        }
    }

    /**
     * High priority: Butchery cuts from this same event at normal priority, so a click cancelled any later has already
     * been butchered by it too.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void use(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        treatAsWhole(level, event.getPos());
        Player player = event.getEntity();
        // Sneaking skips a block's own use, so it skips butchering too.
        if (event.getHand() != InteractionHand.MAIN_HAND || event.getUseBlock() == Event.Result.DENY
                || player.isSpectator() || player.isSecondaryUseActive()) {
            return;
        }
        BlockEntity corpse = level.getBlockEntity(event.getPos());
        CutRules.Corpse rules = CutRules.player().orElse(null);
        if (rules == null || corpse == null || !ButcheryCorpse.is(corpse) || !ButcheryCorpse.isDrained(corpse)
                || !rules.isTool(player.getMainHandItem())) {
            return;
        }
        // Cancelled on both sides, so Butchery never sees the click.
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (level instanceof ServerLevel server) {
            cut(server, corpse, player, rules);
        }
    }

    private static void cut(ServerLevel level, BlockEntity corpse, Player player, CutRules.Corpse rules) {
        BlockPos pos = corpse.getBlockPos();
        BlockState state = corpse.getBlockState();
        Set<Part> removed = EnumSet.noneOf(Part.class);
        removed.addAll(CorpseStates.removed(corpse));
        boolean hanging = ButcheryCorpse.isHanging(state);
        List<Part> order = CorpseStates.order(corpse);
        CutRules.Cut cut = order.stream().filter(part -> !removed.contains(part)).findFirst()
                .map(part -> rules.cutOf(hanging, part)).orElse(null);
        if (cut == null) {
            List<CutRules.Cut> possible = rules.possible(hanging, removed);
            if (possible.isEmpty()) {
                WinterheartExtraGore.LOGGER.warn("[ExtraGore] no cut is possible on the corpse at {} missing {}",
                        pos.toShortString(), removed);
                return;
            }
            cut = possible.get(level.random.nextInt(possible.size()));
        }
        ItemStack tool = player.getMainHandItem();
        int looting = ButcheryCorpse.lootingAllowed() ? tool.getEnchantmentLevel(Enchantments.MOB_LOOTING) : 0;

        List<Part> taken = cut.parts().stream().filter(removed::add).toList();
        ResourceLocation table = cut.lootTable();
        List<ItemStack> drops = new ArrayList<>();
        if (table == null) {
            drops.add(ownerHead(corpse));
        } else {
            // One Looting bonus for the whole cut, as Butchery does for the two legs of a lying corpse.
            int rolls = taken.size() * (1 + extraRolls(looting, level.random));
            for (int roll = 0; roll < rolls; roll++) {
                drops.addAll(roll(level, table, corpse, player));
            }
        }

        tool.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        Effects.cut(level, pos, state, taken);
        // The feedback of Butchery's own click.
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state.getBlock().defaultBlockState()));
        level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.NEUTRAL, 0.3F, 1);
        level.playSound(null, pos, SoundEvents.HONEY_BLOCK_STEP, SoundSource.NEUTRAL, 0.3F, 1);
        Vec3 centre = Vec3.atCenterOf(pos);
        for (ItemStack drop : drops) {
            ItemEntity item = new ItemEntity(level, centre.x, centre.y, centre.z, drop);
            item.setPickUpDelay(10);
            level.addFreshEntity(item);
        }
        CorpseStates.set(corpse, removed, order);
    }

    private static List<ItemStack> roll(ServerLevel level, ResourceLocation id, BlockEntity corpse, Player player) {
        LootTable table = level.getServer().getLootData().getLootTable(id);
        if (table == LootTable.EMPTY) {
            WinterheartExtraGore.LOGGER.warn("[ExtraGore] loot table {} is missing or empty", id);
        }
        // An empty tool, as Butchery's tables take no Fortune.
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(corpse.getBlockPos()))
                .withParameter(LootContextParams.BLOCK_STATE, corpse.getBlockState())
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, corpse)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.BLOCK);
        return table.getRandomItems(params);
    }

    /** Extra rolls of a part's table for a Looting level, with the odds in docs/features/carcass-butchering.md. */
    private static int extraRolls(int looting, RandomSource random) {
        if (looting == 2) {
            return random.nextInt(2);
        }
        if (looting == 3) {
            int ninth = random.nextInt(9);
            return ninth < 3 ? 0 : ninth < 7 ? 1 : 2;
        }
        return 0;
    }

    /** The head item Butchery's click would drop: the owner's, named after them if the corpse records a name. */
    private static ItemStack ownerHead(BlockEntity corpse) {
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        ButcheryCorpse.owner(corpse).ifPresent(owner -> {
            head.getOrCreateTag().put("SkullOwner", NbtUtils.writeGameProfile(new CompoundTag(), owner));
            if (owner.getName() != null) {
                head.setHoverName(Component.literal(owner.getName() + " Head"));
            }
        });
        return head;
    }
}
