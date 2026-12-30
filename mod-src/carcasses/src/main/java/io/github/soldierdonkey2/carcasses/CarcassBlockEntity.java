package io.github.soldierdonkey2.carcasses;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class CarcassBlockEntity extends BlockEntity {
    private CarcassState state = CarcassState.DEFAULT;

    public CarcassBlockEntity(BlockPos pos, BlockState block) {
        super(Carcasses.CARCASS_ENTITY.get(), pos, block);
    }

    public CarcassState state() {
        return state;
    }

    /** Changes the state, saves it and sends it to players nearby. */
    public void setState(CarcassState state) {
        this.state = state;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** One more tick of bleeding. It is only marked to be saved: players need no count, only that it bleeds. */
    void countBleed() {
        state = state.withBleed(state.bleed() + 1);
        if (level != null) {
            level.blockEntityChanged(worldPosition);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        state = CarcassState.read(tag);
    }

    /**
     * Only a hanging carcass bleeds, so one laid down half-bled starts again. Carry On moves the data as it is, and
     * loads it before the block has its new pose, so this looks at the block in the world.
     */
    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide && state.bleed() > 0
                && level.getBlockState(worldPosition).getOptionalValue(CarcassBlock.POSE).orElse(null)
                        == CarcassPose.LYING) {
            setState(state.withBleed(0));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        state.write(tag);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** The model reaches up to a block out of its own block. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2);
    }
}
