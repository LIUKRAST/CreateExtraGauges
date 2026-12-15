package net.liukrast.eg.content.logistics.board.nixie;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class NixieGeometry {
    private static final double EPSILON = 1e-3;

    private NixieGeometry() {}

    public static Vec3 point(BlockState state, FactoryPanelBlock.PanelSlot slot, double height) {
        Vec3 vec = new Vec3(.25 + slot.xOffset * .5, height, .25 + slot.yOffset * .5);
        vec = VecHelper.rotateCentered(vec, 180, Direction.Axis.Y);
        vec = VecHelper.rotateCentered(vec, Mth.RAD_TO_DEG * FactoryPanelBlock.getXRot(state) + 90, Direction.Axis.X);
        vec = VecHelper.rotateCentered(vec, Mth.RAD_TO_DEG * FactoryPanelBlock.getYRot(state), Direction.Axis.Y);
        return vec;
    }

    public static Vec3 outward(BlockState state) {
        return point(state, FactoryPanelBlock.PanelSlot.BOTTOM_LEFT, 1).subtract(point(state, FactoryPanelBlock.PanelSlot.BOTTOM_LEFT, 0));
    }

    public static Vec3 up(BlockState state) {
        return point(state, FactoryPanelBlock.PanelSlot.TOP_LEFT, 0).subtract(point(state, FactoryPanelBlock.PanelSlot.BOTTOM_LEFT, 0));
    }

    public static Vec3 right(BlockState state) {
        Vec3 right = point(state, FactoryPanelBlock.PanelSlot.TOP_RIGHT, 0).subtract(point(state, FactoryPanelBlock.PanelSlot.TOP_LEFT, 0));
        return up(state).cross(outward(state)).dot(right) < 0 ? right.reverse() : right;
    }

    public static Vec3 step(BlockState state, NixieAxis axis, boolean forward) {
        Vec3 step = axis == NixieAxis.HORIZONTAL ? right(state) : up(state).reverse();
        return forward ? step : step.reverse();
    }

    public record Cell(BlockPos pos, FactoryPanelBlock.PanelSlot slot) {}

    @Nullable
    public static Cell neighbour(BlockGetter level, BlockPos pos, FactoryPanelBlock.PanelSlot slot, NixieAxis axis, boolean forward) {
        BlockState state = level.getBlockState(pos);
        if(!(state.getBlock() instanceof FactoryPanelBlock)) return null;
        Vec3 target = Vec3.atLowerCornerOf(pos).add(point(state, slot, 1.5 / 16)).add(step(state, axis, forward));
        BlockPos targetPos = BlockPos.containing(target);
        BlockState targetState = level.getBlockState(targetPos);
        if(!(targetState.getBlock() instanceof FactoryPanelBlock)) return null;
        if(targetState.getValue(FactoryPanelBlock.FACE) != state.getValue(FactoryPanelBlock.FACE)) return null;
        if(targetState.getValue(FactoryPanelBlock.FACING) != state.getValue(FactoryPanelBlock.FACING)) return null;
        if(!(level.getBlockEntity(targetPos) instanceof FactoryPanelBlockEntity)) return null;
        Vec3 local = target.subtract(Vec3.atLowerCornerOf(targetPos));
        for(FactoryPanelBlock.PanelSlot candidate : FactoryPanelBlock.PanelSlot.values())
            if(point(targetState, candidate, 1.5 / 16).distanceToSqr(local) < EPSILON)
                return new Cell(targetPos, candidate);
        return null;
    }
}
