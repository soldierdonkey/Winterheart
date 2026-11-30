package io.github.soldierdonkey2.winterheart_butchery_fixes;

import net.mcreator.butchery.procedures.CatcarcassOnTickUpdateProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The cat carcasses that are bleeding in one level. Their blocks never tick, so Butchery's cat tick procedure
 * is called from here, once per game tick for each of them, while their chunk ticks blocks.
 */
public final class CatBleeds extends SavedData {
    private static final String NAME = WinterheartButcheryFixes.MOD_ID + "_cat_bleeds";
    private static final String POSITIONS = "positions";

    private final Set<BlockPos> positions = new LinkedHashSet<>();

    /** Starts ticking the carcass at {@code pos} if it is one of ours and bleeding. */
    public static void track(ServerLevel level, BlockPos pos) {
        if (needsTick(level, pos)) {
            CatBleeds bleeds = get(level);
            if (bleeds.positions.add(pos.immutable())) {
                bleeds.setDirty();
            }
        }
    }

    static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        CatBleeds bleeds = get(level);
        if (bleeds.positions.isEmpty()) {
            return;
        }
        for (BlockPos pos : bleeds.positions.toArray(BlockPos[]::new)) {
            // Like a block tick: progress pauses while the chunk isn't ticking
            if (!level.isLoaded(pos) || !level.shouldTickBlocksAt(pos)) {
                continue;
            }
            if (needsTick(level, pos)) {
                CatcarcassOnTickUpdateProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
            }
            if (!needsTick(level, pos)) {
                bleeds.positions.remove(pos);
                bleeds.setDirty();
            }
        }
    }

    private static boolean needsTick(ServerLevel level, BlockPos pos) {
        return Cats.UNTICKED.contains(Carcasses.id(level.getBlockState(pos))) && Carcasses.isBleeding(level, pos);
    }

    private static CatBleeds get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(CatBleeds::load, CatBleeds::new, NAME);
    }

    private static CatBleeds load(CompoundTag tag) {
        CatBleeds bleeds = new CatBleeds();
        for (long packed : tag.getLongArray(POSITIONS)) {
            bleeds.positions.add(BlockPos.of(packed));
        }
        return bleeds;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLongArray(POSITIONS, positions.stream().mapToLong(BlockPos::asLong).toArray());
        return tag;
    }
}
