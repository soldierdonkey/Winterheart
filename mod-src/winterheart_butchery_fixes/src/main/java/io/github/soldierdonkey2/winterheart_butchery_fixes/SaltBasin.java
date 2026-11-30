package io.github.soldierdonkey2.winterheart_butchery_fixes;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public final class SaltBasin {
    private static final ResourceLocation BASIN = Carcasses.butchery("basin");
    private static final String EVAPORATING = "basinEvaporating";
    /** Stage {@code s} is checked when the timer is {@code s} times this. */
    private static final int STAGE_TICKS = 1000;
    private static final int LAST_STAGE = 6;

    /**
     * Called after Butchery's basin tick. If the timer has reached the current stage's check and the stage has
     * not moved on, the check failed (or was missed long ago), so the timer goes back one stage's worth of
     * ticks and the check comes round again. Nothing else about the basin changes.
     */
    public static void rewindMissedCheck(LevelAccessor level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        BlockEntity entity = level.getBlockEntity(pos);
        if (!BASIN.equals(Carcasses.id(state)) || entity == null
                || !entity.getPersistentData().getBoolean(EVAPORATING)
                || !(state.getBlock().getStateDefinition().getProperty("blockstate") instanceof IntegerProperty property)) {
            return;
        }
        int stage = state.getValue(property);
        if (stage >= 1 && stage <= LAST_STAGE
                && entity.getPersistentData().getDouble(Carcasses.TIMER) >= stage * STAGE_TICKS) {
            entity.getPersistentData().putDouble(Carcasses.TIMER, (stage - 1) * STAGE_TICKS);
            entity.setChanged();
        }
    }

    private SaltBasin() {
    }
}
