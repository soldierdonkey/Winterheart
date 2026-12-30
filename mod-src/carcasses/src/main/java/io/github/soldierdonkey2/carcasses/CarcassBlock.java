package io.github.soldierdonkey2.carcasses;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.List;

/** A dead animal, lying or hanging. It faces the way its belly points. The model reaches outside the block. */
public class CarcassBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<CarcassPose> POSE = EnumProperty.create("pose", CarcassPose.class);

    /** For a species without a file, or where the block entity can't be read. */
    private static final VoxelShape LYING = box(0, 0, 0, 16, 12, 16);
    private static final VoxelShape HANGING = box(2, 0, 2, 14, 16, 14);

    public CarcassBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(POSE, CarcassPose.LYING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POSE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CarcassBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        CarcassPose pose = state.getValue(POSE);
        VoxelShape shape = null;
        if (level.getBlockEntity(pos) instanceof CarcassBlockEntity carcass) {
            Species species = SpeciesFiles.get(carcass.state().species());
            shape = species == null ? null : species.hitboxes().get(pose);
        }
        return shape != null ? shape : pose == CarcassPose.HANGING ? HANGING : LYING;
    }

    /** No carcass blocks light. The default asks for the shape, which light can't read from another thread. */
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    /** Turns a point given for a carcass facing north, in pixels, into a place in the world, as the renderer does. */
    static Vec3 toWorld(BlockPos pos, BlockState state, Vec3 point) {
        double turn = Math.toRadians(180 - state.getValue(FACING).toYRot());
        return Vec3.atBottomCenterOf(pos).add(point.scale(1 / 16.0).yRot((float) turn));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
            BlockHitResult hit) {
        return Butchering.use(state, level, pos, player, hand, hit);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (state.getValue(POSE) != CarcassPose.HANGING || !(level instanceof ServerLevel server)) {
            return null;
        }
        return createTickerHelper(type, Carcasses.CARCASS_ENTITY.get(),
                (world, pos, block, carcass) -> Butchering.tick(server, pos, block, carcass));
    }

    /** However it is broken, it gives itself back as it is, with what has been cut off still missing. */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof CarcassBlockEntity carcass
                ? List.of(carcass.state().toItem()) : List.of();
    }

    /** Falls when its support goes. Other neighbours don't matter, so one placed by command without a hook stays. */
    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level,
            BlockPos pos, BlockPos neighbourPos) {
        return side == Direction.UP && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return state.getValue(POSE) != CarcassPose.HANGING || level.getBlockState(pos.above()).is(Hanging.SUPPORTS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    /** The server does this itself. The client would show a whole, fresh carcass until the server's data arrives. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.isClientSide && level.getBlockEntity(pos) instanceof CarcassBlockEntity carcass) {
            carcass.setState(CarcassState.of(stack));
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof CarcassBlockEntity carcass ? carcass.state().toItem()
                : super.getCloneItemStack(level, pos, state);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
