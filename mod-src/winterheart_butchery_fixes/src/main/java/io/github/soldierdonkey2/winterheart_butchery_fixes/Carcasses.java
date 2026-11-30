package io.github.soldierdonkey2.winterheart_butchery_fixes;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/** Reads Butchery's block IDs and the bleeding data in a block entity's persistent data. */
public final class Carcasses {
    /** Boolean: the carcass is bleeding. */
    public static final String BLEEDING = "isBleeding";
    /** Double: ticks bled, or ticks a salt basin has been evaporating. */
    public static final String TIMER = "Timer";

    public static ResourceLocation butchery(String path) {
        return new ResourceLocation("butchery", path);
    }

    public static ResourceLocation id(BlockState state) {
        return ForgeRegistries.BLOCKS.getKey(state.getBlock());
    }

    public static boolean isBleeding(LevelAccessor level, BlockPos pos) {
        BlockEntity entity = level.getBlockEntity(pos);
        return entity != null && entity.getPersistentData().getBoolean(BLEEDING);
    }

    private Carcasses() {
    }
}
