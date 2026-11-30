package io.github.soldierdonkey2.winterheart_butchery_fixes;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.ForgeRegistries;

public final class BlueAxolotl {
    private static final ResourceLocation FRESH = Carcasses.butchery("blue_axolotl_carcass");
    private static final ResourceLocation DRAINED = Carcasses.butchery("drained_blue_axolotl_carcass");
    /** Ticks an axolotl bleeds for. */
    private static final double BLEED_TICKS = 450;

    /**
     * Swaps a fresh blue carcass that has finished bleeding for the drained one, keeping its facing, pose and
     * block entity data. Covers carcasses that got stuck before this mod too. No blood is transferred.
     */
    public static void drainIfBled(LevelAccessor level, BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        BlockState fresh = level.getBlockState(pos);
        BlockEntity entity = level.getBlockEntity(pos);
        if (!FRESH.equals(Carcasses.id(fresh)) || entity == null
                || entity.getPersistentData().getDouble(Carcasses.TIMER) < BLEED_TICKS) {
            return;
        }
        Block block = ForgeRegistries.BLOCKS.getValue(DRAINED);
        BlockState drained = block.defaultBlockState();
        for (Property<?> property : fresh.getProperties()) {
            drained = copy(fresh, drained, property);
        }
        CompoundTag data = entity.saveWithoutMetadata();
        data.getCompound("ForgeData").putBoolean(Carcasses.BLEEDING, false);
        level.setBlock(pos, drained, Block.UPDATE_ALL);
        BlockEntity replaced = level.getBlockEntity(pos);
        if (replaced != null) {
            replaced.load(data);
            replaced.setChanged();
        }
        // The first update was sent before the data was in place
        if (level instanceof Level world) {
            world.sendBlockUpdated(pos, drained, drained, Block.UPDATE_ALL);
        }
    }

    /** Copies a property by name: the two blocks don't have to share property objects. */
    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> property) {
        Property<?> target = to.getBlock().getStateDefinition().getProperty(property.getName());
        return target == null ? to : set(to, target, property.getName(from.getValue(property)));
    }

    private static <T extends Comparable<T>> BlockState set(BlockState state, Property<T> property, String value) {
        return property.getValue(value).map(parsed -> state.setValue(property, parsed)).orElse(state);
    }

    private BlueAxolotl() {
    }
}
