package io.github.soldierdonkey2.winterheart_butchery_fixes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Right-click handling for the carcass blocks that lack it. */
public final class CarcassUse {
    /**
     * Schedules a block tick if the carcass is now bleeding. One saved before 5.3.1 may have none, because
     * {@code onPlace} doesn't run again. A tick already scheduled is not duplicated.
     */
    public static void ensureTicking(Level level, BlockPos pos, Block block) {
        if (!level.isClientSide && level.getBlockState(pos).is(block) && Carcasses.isBleeding(level, pos)) {
            level.scheduleTick(pos, block, 1);
        }
    }

    private CarcassUse() {
    }
}
