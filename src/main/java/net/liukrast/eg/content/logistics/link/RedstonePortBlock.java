package net.liukrast.eg.content.logistics.link;

import net.liukrast.eg.registry.EGBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.lwjgl.system.NonnullDefault;

@NonnullDefault
public class RedstonePortBlock extends PortBlock<RedstonePortBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public RedstonePortBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(POWERED));
    }

    public void updateSignalIn(BlockState state, Level level, BlockPos pos) {
        if(level.isClientSide) return;
        if(!state.getValue(OUTPUT)) return;
        boolean old = state.getValue(POWERED);
        if(old == level.hasNeighborSignal(pos)) return;
        level.setBlock(pos, state.setValue(POWERED, !old), 3);
        withBlockEntityDo(level, pos, port -> port.panelSupport.notifyPanels());
    }

    public void updateSignalOut(BlockState state, Level level, BlockPos pos) {
        if(level.isClientSide) return;
        if(state.getValue(OUTPUT)) return;
        int powerFromPanels = getBlockEntityOptional(level, pos).map(be -> {
                    if (be.panelSupport == null)
                        return 0;
                    Boolean tri = be.panelSupport.shouldBePoweredTristate();
                    if (tri == null)
                        return -1;
                    return tri ? 15 : 0;
                })
                .orElse(0);

        // Suppress update if an input panel exists but is not loaded
        if (powerFromPanels == -1)
            return;

        boolean previouslyPowered = state.getValue(POWERED);
        if (previouslyPowered != powerFromPanels > 0) {
            level.setBlock(pos, state.cycle(POWERED), 3);
            for (Direction direction : Direction.values()) {
                level.updateNeighborsAt(pos.relative(direction), this);
            }
        }

    }


    @Override
    public int getDirectSignal(BlockState blockState, BlockGetter blockAccess, BlockPos pos, Direction side) {
        if(side.getAxis().isHorizontal() && blockState.getValue(FACE) != AttachFace.WALL)
            return 0;
        if(side == Direction.UP && blockState.getValue(FACE) == AttachFace.CEILING)
            return 0;
        if(side == Direction.DOWN && blockState.getValue(FACE) == AttachFace.FLOOR)
            return 0;

        if(blockState.getValue(FACE) != AttachFace.WALL)
            return getSignal(blockState, blockAccess, pos, side);

        if(side != blockState.getValue(FACING))
            return 0;

        return getSignal(blockState, blockAccess, pos, side);
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return !state.getValue(OUTPUT) && state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    public Class<RedstonePortBlockEntity> getBlockEntityClass() {
        return RedstonePortBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RedstonePortBlockEntity> getBlockEntityType() {
        return EGBlockEntityTypes.REDSTONE_PORT.get();
    }
}
