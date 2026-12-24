package net.liukrast.eg.content.logistics;

import com.simibubi.create.content.kinetics.crafter.CrafterHelper;
import com.simibubi.create.content.kinetics.crafter.ConnectedInputHandler.ConnectedInput;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlock;
import com.simibubi.create.content.logistics.BigItemStack;
import net.liukrast.eg.mixin.ConnectedInputAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CrafterShape {
    private record Cell(int row, int column) {}

    private CrafterShape() {}

    public static List<BigItemStack> fit(Level level, BlockPos pos, List<BigItemStack> pattern) {
        List<Cell> cells = cells(level, pos);
        if(cells.isEmpty()) return pattern;
        int width = cells.stream().mapToInt(Cell::column).max().orElse(0) + 1;
        int height = cells.stream().mapToInt(Cell::row).max().orElse(0) + 1;
        if(cells.size() == width * height) return pattern;

        List<Cell> used = new ArrayList<>();
        for(int i = 0; i < pattern.size(); i++)
            if(!pattern.get(i).stack.isEmpty()) used.add(new Cell(i / width, i % width));
        Cell offset = findOffset(used, new HashSet<>(cells), width, height);
        if(offset == null) return List.of();

        List<BigItemStack> fitted = new ArrayList<>(cells.size());
        for(Cell cell : cells) {
            int row = cell.row() - offset.row();
            int column = cell.column() - offset.column();
            int index = row * width + column;
            boolean inside = row >= 0 && column >= 0 && column < width && index < pattern.size();
            fitted.add(inside ? pattern.get(index) : new BigItemStack(ItemStack.EMPTY, 0));
        }
        return fitted;
    }

    private static Cell findOffset(List<Cell> used, Set<Cell> cells, int width, int height) {
        for(int row = 0; row < height; row++)
            for(int column = 0; column < width; column++) {
                Cell offset = new Cell(row, column);
                if(used.stream().allMatch(c -> cells.contains(new Cell(c.row() + offset.row(), c.column() + offset.column()))))
                    return offset;
            }
        return null;
    }

    private static List<Cell> cells(Level level, BlockPos pos) {
        ConnectedInput input = CrafterHelper.getInput(level, pos);
        if(input == null) return List.of();
        BlockPos controller = pos;
        if(!((ConnectedInputAccessor) input).extra_gauges$isController()) {
            controller = pos.offset(((ConnectedInputAccessor) input).extra_gauges$getData().getFirst());
            input = CrafterHelper.getInput(level, controller);
            if(input == null || !((ConnectedInputAccessor) input).extra_gauges$isController()) return List.of();
        }
        BlockState state = level.getBlockState(controller);
        if(!state.hasProperty(MechanicalCrafterBlock.HORIZONTAL_FACING)) return List.of();
        Direction facing = state.getValue(MechanicalCrafterBlock.HORIZONTAL_FACING);
        Direction.Axis axis = facing.getClockWise().getAxis();
        int modifier = facing.getAxisDirection().getStep() * (axis == Direction.Axis.Z ? -1 : 1);

        List<Cell> cells = new ArrayList<>();
        for(BlockPos offset : List.copyOf(((ConnectedInputAccessor) input).extra_gauges$getData())) {
            BlockPos crafter = controller.offset(offset);
            if(CrafterHelper.getCrafter(level, crafter) == null) continue;
            cells.add(new Cell(-crafter.getY(), modifier * axis.choose(crafter.getX(), crafter.getY(), crafter.getZ())));
        }
        int top = cells.stream().mapToInt(Cell::row).min().orElse(0);
        int left = cells.stream().mapToInt(Cell::column).min().orElse(0);
        return cells.stream()
                .map(cell -> new Cell(cell.row() - top, cell.column() - left))
                .sorted(Comparator.comparingInt(Cell::row).thenComparingInt(Cell::column))
                .toList();
    }
}
