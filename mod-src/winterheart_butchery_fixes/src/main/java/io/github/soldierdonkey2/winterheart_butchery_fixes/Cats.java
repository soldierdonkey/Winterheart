package io.github.soldierdonkey2.winterheart_butchery_fixes;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** The cat carcass blocks. */
public final class Cats {
    /** Every cat carcass without a block tick. {@code all_black_cat_carcass} has its own and must not be here. */
    static final Set<ResourceLocation> UNTICKED = Stream.of(
                    "black", "british_shorthair", "calico", "jellie", "persian", "ragdoll", "red", "siamese",
                    "tabby", "white")
            .map(colour -> Carcasses.butchery(colour + "_cat_carcass"))
            .collect(Collectors.toUnmodifiableSet());

    /** The drained blocks of all eleven colours. */
    private static final Set<ResourceLocation> DRAINED = Stream.concat(Stream.of("all_black"),
                    UNTICKED.stream().map(id -> id.getPath().replace("_cat_carcass", "")))
            .map(colour -> Carcasses.butchery("drained_" + colour + "_cat_carcass"))
            .collect(Collectors.toUnmodifiableSet());

    private static final String IS_DRAINED = "isDrained";

    /**
     * Called after Butchery's cat tick. A cat that bled on a hook turns into the drained block without the
     * {@code isDrained} flag, and then ignores every tool until it is taken down and placed again.
     */
    public static void markDrained(LevelAccessor level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        BlockEntity entity = level.getBlockEntity(pos);
        if (level.isClientSide() || entity == null || !DRAINED.contains(Carcasses.id(state))
                || entity.getPersistentData().getBoolean(IS_DRAINED)) {
            return;
        }
        entity.getPersistentData().putBoolean(IS_DRAINED, true);
        entity.setChanged();
        if (level instanceof Level world) {
            world.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        }
    }

    private Cats() {
    }
}
