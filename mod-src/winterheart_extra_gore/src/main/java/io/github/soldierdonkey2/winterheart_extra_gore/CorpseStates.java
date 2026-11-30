package io.github.soldierdonkey2.winterheart_extra_gore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Attaches a {@link CorpseState} to Butchery's corpse block entity. It saves into the block's NBT (so structure
 * templates keep it) and reaches clients with the block entity's own update packet.
 */
public final class CorpseStates {
    public static final Capability<CorpseState> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});
    private static final ResourceLocation KEY = new ResourceLocation(WinterheartExtraGore.MOD_ID, "corpse");

    private CorpseStates() {}

    static void register(RegisterCapabilitiesEvent event) {
        event.register(CorpseState.class);
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<BlockEntity> event) {
        if (!ButcheryCorpse.is(event.getObject())) {
            return;
        }
        Provider provider = new Provider();
        event.addCapability(KEY, provider);
        event.addListener(provider.holder::invalidate);
    }

    /** The parts missing from a placed corpse. One with no saved state of ours is whole, whatever its block state. */
    public static Set<Part> removed(BlockEntity corpse) {
        CorpseState state = corpse.getCapability(CAPABILITY).orElse(null);
        return state != null && state.isSaved() ? state.removed() : Set.of();
    }

    /** The order fixed for the parts left on a placed corpse, first cut first; empty if the rules decide. */
    public static List<Part> order(BlockEntity corpse) {
        CorpseState state = corpse.getCapability(CAPABILITY).orElse(null);
        return state != null && state.isSaved() ? List.copyOf(state.order()) : List.of();
    }

    /**
     * Saves a state on a placed corpse, moves its block state to match and sends both to clients. A corpse with no part
     * left is removed.
     */
    public static void set(BlockEntity corpse, Collection<Part> removed, List<Part> order) {
        corpse.getCapability(CAPABILITY).ifPresent(state -> {
            state.set(removed, order);
            Level level = corpse.getLevel();
            if (level != null && state.removed().size() == Part.values().length) {
                level.removeBlock(corpse.getBlockPos(), false);
            } else {
                changed(corpse, state.removed());
            }
        });
    }

    /** Removes the saved state of a placed corpse, making it whole. */
    public static void clear(BlockEntity corpse) {
        corpse.getCapability(CAPABILITY).ifPresent(state -> {
            state.clear();
            changed(corpse, state.removed());
        });
    }

    /** Gives a corpse with no saved state the block state of an uncut one, as it counts as whole. */
    static void resetUnsaved(BlockEntity corpse) {
        corpse.getCapability(CAPABILITY).filter(state -> !state.isSaved()).ifPresent(state -> {
            if (ButcheryCorpse.counting(corpse.getBlockState(), state.removed()) != corpse.getBlockState()) {
                changed(corpse, state.removed());
            }
        });
    }

    private static void changed(BlockEntity corpse, Set<Part> removed) {
        corpse.setChanged();
        Level level = corpse.getLevel();
        if (level != null) {
            BlockPos pos = corpse.getBlockPos();
            BlockState before = corpse.getBlockState();
            BlockState after = ButcheryCorpse.counting(before, removed);
            if (after != before) {
                level.setBlock(pos, after, Block.UPDATE_ALL);
            }
            level.sendBlockUpdated(pos, before, after, Block.UPDATE_ALL);
        }
    }

    private static final class Provider implements ICapabilitySerializable<CompoundTag> {
        private final CorpseState state = new CorpseState();
        private final LazyOptional<CorpseState> holder = LazyOptional.of(() -> state);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
            return CAPABILITY.orEmpty(capability, holder);
        }

        @Override
        public CompoundTag serializeNBT() {
            return state.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            state.deserializeNBT(tag);
        }
    }
}
