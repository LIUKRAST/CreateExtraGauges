package net.liukrast.eg.bench;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.liukrast.deployer.lib.logistics.board.PanelBlockItem;
import net.liukrast.eg.content.logistics.board.DialPanelBehaviour;
import net.liukrast.eg.content.logistics.board.OverflowPanelBehaviour;
import net.liukrast.eg.content.logistics.board.corner.CornerPanelBehaviour;
import net.liukrast.eg.content.logistics.board.led.LedMode;
import net.liukrast.eg.content.logistics.board.led.LedPanelBehaviour;
import net.liukrast.eg.content.logistics.board.nixie.NixieAxis;
import net.liukrast.eg.content.logistics.board.nixie.NixieGeometry;
import net.liukrast.eg.content.logistics.board.nixie.NixiePanelBehaviour;
import net.liukrast.eg.content.logistics.board.pulse.PulseMode;
import net.liukrast.eg.content.logistics.board.pulse.PulsePanelBehaviour;
import net.liukrast.eg.registry.EGItems;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

final class PonderSchematics {
    private static final Path OUT = Path.of(System.getProperty("eg.bench.ponderOut", "../src/main/resources/assets/extra_gauges/ponder/high_logistics"));
    private static final Vec3i SIZE = new Vec3i(9, 5, 9);
    private static final int SETTLE_TICKS = 60;
    private static final UUID NETWORK = UUID.nameUUIDFromBytes("eg-ponder".getBytes());

    private record Job(String name, Consumer<ServerLevel> build, Consumer<ServerLevel> late, Consumer<ServerLevel> describe) {}

    private PonderSchematics() {}

    static void schedule(ServerLevel level, List<Runnable> preTick, List<String> report) {
        List<Job> jobs = List.of(
                new Job("dial_gauge", PonderSchematics::dial, l -> {}, l -> {}),
                new Job("led_gauge", PonderSchematics::led, l -> {}, l -> {}),
                new Job("overflow_gauge", PonderSchematics::overflow, l -> {}, l -> {}),
                new Job("pulse_gauge", PonderSchematics::pulse, l -> {}, l -> {}),
                new Job("nixie_gauge", PonderSchematics::nixie, PonderSchematics::nixieLone, l -> describeNixie(l, report)),
                new Job("corner_gauge", PonderSchematics::corner, l -> {}, l -> describeCorners(l, report))
        );
        int[] t = {0};
        preTick.add(() -> {
            int index = t[0] / SETTLE_TICKS;
            int phase = t[0] % SETTLE_TICKS;
            t[0]++;
            if(index >= jobs.size()) return;
            Job job = jobs.get(index);
            if(phase == 0) {
                clear(level);
                job.build().accept(level);
            }
            if(phase == SETTLE_TICKS / 2) job.late().accept(level);
            if(phase == SETTLE_TICKS - 1) {
                job.describe().accept(level);
                save(level, job.name(), report);
            }
        });
    }

    private static void clear(ServerLevel level) {
        for(BlockPos pos : BlockPos.betweenClosed(-3, -1, -3, SIZE.getX() + 2, SIZE.getY() + 3, SIZE.getZ() + 2))
            level.setBlock(pos, pos.getY() < 0 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16);
    }

    private static void save(ServerLevel level, String name, List<String> report) {
        StructureTemplate template = new StructureTemplate();
        template.fillFromWorld(level, BlockPos.ZERO, SIZE, false, null);
        CompoundTag tag = template.save(new CompoundTag());
        try {
            Files.createDirectories(OUT);
            NbtIo.writeCompressed(tag, OUT.resolve(name + ".nbt").toFile());
            report.add("  ponder schematic " + name + " saved");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static BlockState state(ServerLevel level, String text) {
        try {
            return BlockStateParser.parseForBlock(level.holderLookup(Registries.BLOCK), text, false).blockState();
        } catch (Exception e) {
            throw new IllegalArgumentException(text, e);
        }
    }

    private static void set(ServerLevel level, int x, int y, int z, String text) {
        level.setBlock(new BlockPos(x, y, z), state(level, text), 3);
    }

    private static void basePlate(ServerLevel level) {
        for(int x = 0; x < SIZE.getX(); x++)
            for(int z = 0; z < SIZE.getZ(); z++)
                set(level, x, 0, z, (x + z) % 2 == 0 ? "minecraft:snow_block" : "minecraft:white_concrete");
    }

    private static void girders(ServerLevel level, int z, int top) {
        set(level, 1, 1, z, "create:metal_girder[axis=y,top=true,bottom=true,x=false,z=false]");
        for(int y = 2; y <= top; y++)
            set(level, 1, y, z, "create:metal_girder[axis=z,top=" + (y < top) + ",bottom=true,x=false,z=true]");
    }

    private static void wall(ServerLevel level) {
        basePlate(level);
        for(int z = 1; z <= 7; z++) {
            set(level, 1, 1, z, "create:andesite_scaffolding[bottom=false,distance=0]");
            set(level, 1, 2, z, "create:cardboard_block[axis=z]");
            set(level, 1, 3, z, "create:cardboard_block[axis=z]");
        }
        girders(level, 0, 3);
        girders(level, 8, 3);
    }

    private static BlockState gaugeState(AttachFace face, Direction facing) {
        return AllBlocks.FACTORY_GAUGE.getDefaultState()
                .setValue(BlockStateProperties.ATTACH_FACE, face)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
    }

    private static FactoryPanelBehaviour panel(ServerLevel level, BlockPos pos, BlockState state, FactoryPanelBlock.PanelSlot slot, PanelBlockItem item) {
        if(!(level.getBlockEntity(pos) instanceof FactoryPanelBlockEntity)) level.setBlock(pos, state, 3);
        var be = (FactoryPanelBlockEntity) Objects.requireNonNull(level.getBlockEntity(pos));
        item.applyToSlot(be, slot, NETWORK);
        return be.panels.get(slot);
    }

    private static FactoryPanelBehaviour onWall(ServerLevel level, int x, int y, int z, FactoryPanelBlock.PanelSlot slot, PanelBlockItem item) {
        return panel(level, new BlockPos(x, y, z), gaugeState(AttachFace.WALL, Direction.EAST), slot, item);
    }

    private static PanelBlockItem item(net.minecraftforge.registries.RegistryObject<?> item) {
        return (PanelBlockItem) item.get();
    }

    private static void dial(ServerLevel level) {
        wall(level);
        set(level, 2, 2, 7, "extra_gauges:integer_selector[face=wall,facing=east]");
        var dial = (DialPanelBehaviour) onWall(level, 2, 2, 4, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.DIAL_GAUGE));
        dial.setRange(0, 100, false, "");
    }

    private static void led(ServerLevel level) {
        wall(level);
        set(level, 2, 3, 7, "minecraft:lever[face=wall,facing=east,powered=false]");
        set(level, 2, 2, 7, "extra_gauges:integer_selector[face=wall,facing=east]");
        var onOff = (LedPanelBehaviour) onWall(level, 2, 3, 4, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.LED_GAUGE));
        onOff.configure(LedMode.ON_OFF, 0x00AA00, 0, LedPanelBehaviour.DEFAULT_STATES);
        var states = (LedPanelBehaviour) onWall(level, 2, 2, 4, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.LED_GAUGE));
        states.configure(LedMode.STATES, 0x00AA00, 0, LedPanelBehaviour.DEFAULT_STATES);
        onWall(level, 2, 3, 2, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.EXPRESSION_GAUGE));
        var rgb = (LedPanelBehaviour) onWall(level, 2, 2, 2, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.LED_GAUGE));
        rgb.configure(LedMode.RGB, 0x00AA00, 0, LedPanelBehaviour.DEFAULT_STATES);
    }

    private static void overflow(ServerLevel level) {
        wall(level);
        var overflow = (OverflowPanelBehaviour) onWall(level, 2, 2, 4, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.OVERFLOW_GAUGE));
        overflow.setRange(32, 64, false, "");
        set(level, 2, 2, 7, "minecraft:lever[face=wall,facing=east,powered=false]");
        set(level, 5, 1, 4, "minecraft:barrel[facing=up,open=false]");
        set(level, 5, 2, 4, "create:packager[facing=up,powered=false,linked=true]");
        set(level, 6, 2, 4, "create:stock_link[face=wall,facing=east,powered=false,waterlogged=false]");
    }

    private static void pulse(ServerLevel level) {
        wall(level);
        set(level, 2, 2, 7, "minecraft:lever[face=wall,facing=east,powered=false]");
        onWall(level, 2, 2, 4, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.PULSE_GAUGE));
        onWall(level, 2, 2, 2, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.LED_GAUGE));
        var lever = (PulsePanelBehaviour) onWall(level, 2, 3, 4, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.PULSE_GAUGE));
        lever.configure(PulseMode.LEVER, 20, 20, 1);
        onWall(level, 2, 3, 2, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.LED_GAUGE));
    }

    private static void nixie(ServerLevel level) {
        wall(level);
        BlockState state = gaugeState(AttachFace.WALL, Direction.EAST);
        PanelBlockItem nixie = item(EGItems.NIXIE_GAUGE);
        NixieGeometry.Cell cell = new NixieGeometry.Cell(new BlockPos(2, 3, 6), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        for(int i = 0; i < 6; i++) {
            panel(level, cell.pos(), state, cell.slot(), nixie);
            if(i < 5) cell = step(cell, state, NixieAxis.HORIZONTAL);
        }
        onWall(level, 2, 2, 2, FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.STRING_GAUGE));
        set(level, 2, 2, 7, "minecraft:lever[face=wall,facing=east,powered=false]");
    }

    private static void nixieLone(ServerLevel level) {
        BlockState state = gaugeState(AttachFace.WALL, Direction.EAST);
        NixieGeometry.Cell below = step(new NixieGeometry.Cell(new BlockPos(2, 3, 6), FactoryPanelBlock.PanelSlot.TOP_LEFT), state, NixieAxis.VERTICAL);
        panel(level, below.pos(), state, below.slot(), item(EGItems.NIXIE_GAUGE));
    }

    private static FactoryPanelBlock.PanelSlot slotToward(BlockState state, Direction a, Direction b) {
        Vec3 faceCenter = NixieGeometry.point(state, FactoryPanelBlock.PanelSlot.TOP_LEFT, 1.5 / 16)
                .add(NixieGeometry.point(state, FactoryPanelBlock.PanelSlot.BOTTOM_RIGHT, 1.5 / 16)).scale(.5);
        Vec3 wanted = Vec3.atLowerCornerOf(a.getNormal()).add(Vec3.atLowerCornerOf(b.getNormal()));
        for(FactoryPanelBlock.PanelSlot slot : FactoryPanelBlock.PanelSlot.values()) {
            Vec3 offset = NixieGeometry.point(state, slot, 1.5 / 16).subtract(faceCenter);
            if(offset.dot(wanted) > 0.24) return slot;
        }
        throw new IllegalStateException("no slot toward " + a + " " + b);
    }

    private static NixieGeometry.Cell step(NixieGeometry.Cell cell, BlockState state, NixieAxis axis) {
        Vec3 target = Vec3.atLowerCornerOf(cell.pos()).add(NixieGeometry.point(state, cell.slot(), 1.5 / 16)).add(NixieGeometry.step(state, axis, true));
        BlockPos pos = BlockPos.containing(target);
        Vec3 local = target.subtract(Vec3.atLowerCornerOf(pos));
        for(FactoryPanelBlock.PanelSlot slot : FactoryPanelBlock.PanelSlot.values())
            if(NixieGeometry.point(state, slot, 1.5 / 16).distanceToSqr(local) < 1e-3) return new NixieGeometry.Cell(pos, slot);
        throw new IllegalStateException("no slot at " + target);
    }

    private static void describeNixie(ServerLevel level, List<String> report) {
        List<String> cells = new ArrayList<>();
        for(BlockPos pos : BlockPos.betweenClosed(0, 0, 0, SIZE.getX() - 1, SIZE.getY() - 1, SIZE.getZ() - 1)) {
            if(!(level.getBlockEntity(pos) instanceof FactoryPanelBlockEntity be)) continue;
            be.panels.forEach((slot, behaviour) -> {
                if(!(behaviour instanceof NixiePanelBehaviour cell)) return;
                cells.add(pos.toShortString() + " " + slot + " " + cell.getAxis() + " row=" + cell.row().size());
            });
        }
        report.add("  nixie cells: " + String.join(" | ", cells));
        for(BlockPos pos : BlockPos.betweenClosed(0, 0, 0, SIZE.getX() - 1, SIZE.getY() - 1, SIZE.getZ() - 1)) {
            if(!(level.getBlockEntity(pos) instanceof FactoryPanelBlockEntity be)) continue;
            for(var entry : be.panels.entrySet()) {
                if(!(entry.getValue() instanceof NixiePanelBehaviour cell) || cell.row().size() != 6) continue;
                List<String> order = new ArrayList<>();
                cell.row().forEach(n -> order.add(n.getPos().toShortString() + " " + n.getPanelPosition().slot()));
                report.add("  nixie row order: " + String.join(" -> ", order));
                return;
            }
        }
    }

    private static void corner(ServerLevel level) {
        basePlate(level);
        for(int z = 1; z <= 5; z++)
            for(int y = 1; y <= 3; y++)
                set(level, 1, y, z, "create:cardboard_block[axis=z]");
        girders(level, 0, 3);
        set(level, 6, 1, 3, "minecraft:lever[face=floor,facing=west,powered=false]");
        BlockState floor = gaugeState(AttachFace.FLOOR, Direction.NORTH);
        panel(level, new BlockPos(2, 1, 3), floor, slotToward(floor, Direction.WEST, Direction.SOUTH), item(EGItems.CORNER_GAUGE));
        BlockState wall = gaugeState(AttachFace.WALL, Direction.EAST);
        panel(level, new BlockPos(2, 3, 5), wall, slotToward(wall, Direction.SOUTH, Direction.DOWN), item(EGItems.CORNER_GAUGE));
        var led = (LedPanelBehaviour) panel(level, new BlockPos(1, 2, 6), gaugeState(AttachFace.WALL, Direction.SOUTH), FactoryPanelBlock.PanelSlot.TOP_LEFT, item(EGItems.LED_GAUGE));
        led.configure(LedMode.ON_OFF, 0x00AA00, 0, LedPanelBehaviour.DEFAULT_STATES);
    }

    private static void describeCorners(ServerLevel level, List<String> report) {
        for(BlockPos pos : BlockPos.betweenClosed(0, 0, 0, SIZE.getX() - 1, SIZE.getY() - 1, SIZE.getZ() - 1)) {
            if(!(level.getBlockEntity(pos) instanceof FactoryPanelBlockEntity be)) continue;
            BlockState state = level.getBlockState(pos);
            be.panels.forEach((slot, behaviour) -> {
                if(!(behaviour instanceof CornerPanelBehaviour corner)) {
                    report.add("  panel " + pos.toShortString() + " " + slot + " " + behaviour.getClass().getSimpleName());
                    return;
                }
                FactoryPanelPosition pair = corner.getPair();
                report.add("  panel " + pos.toShortString() + " " + slot + " face=" + state.getValue(BlockStateProperties.ATTACH_FACE)
                        + " facing=" + state.getValue(BlockStateProperties.HORIZONTAL_FACING) + " role=" + corner.getRole()
                        + " toward=" + corner.getToward() + " cable=" + corner.drawsCable()
                        + " pair=" + (pair == null ? "none" : pair.pos().toShortString() + " " + pair.slot()));
            });
        }
    }
}
