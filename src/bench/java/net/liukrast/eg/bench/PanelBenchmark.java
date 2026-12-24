package net.liukrast.eg.bench;

import net.liukrast.eg.content.logistics.board.corner.CornerPanelBehaviour;
import net.liukrast.eg.content.logistics.board.nixie.NixieAxis;
import net.liukrast.eg.content.logistics.board.nixie.NixieGeometry;
import net.liukrast.eg.content.logistics.board.nixie.NixiePanelBehaviour;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnection;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlock;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import net.liukrast.deployer.lib.logistics.board.PanelBlockItem;
import net.liukrast.deployer.lib.logistics.board.ScrollOptionPanelBehaviour;
import net.liukrast.eg.content.logistics.board.DialPanelBehaviour;
import net.liukrast.eg.content.logistics.board.ExpressionPanelBehaviour;
import net.liukrast.eg.content.logistics.board.FilterPanelBehaviour;
import net.liukrast.eg.content.logistics.board.OverflowPanelBehaviour;
import net.liukrast.eg.content.logistics.board.led.LedMode;
import net.liukrast.eg.content.logistics.board.led.LedPanelBehaviour;
import net.liukrast.eg.content.logistics.board.LogicalMode;
import net.liukrast.eg.content.logistics.board.PassivePanelBehaviour;
import net.liukrast.eg.content.logistics.board.StringPanelBehaviour;
import net.liukrast.eg.registry.EGItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.world.phys.AABB;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;

@EventBusSubscriber(modid = "eg_bench")
public final class PanelBenchmark {
    private static final boolean ENABLED = Boolean.getBoolean("eg.bench");
    private static final String SCENARIO = System.getProperty("eg.bench.scenario", "stock");
    private static final String LABEL = System.getProperty("eg.bench.label", "unlabeled");
    private static final Path OUTPUT = Path.of(System.getProperty("eg.bench.out", "bench-results.txt"));
    private static final int WARMUP_TICKS = Integer.getInteger("eg.bench.warmup", 200);
    private static final int MEASURED_TICKS = Integer.getInteger("eg.bench.ticks", 1200);
    private static final int Y = -60;
    private static final UUID NETWORK = UUID.nameUUIDFromBytes("eg-bench".getBytes());

    private static final List<String> report = new ArrayList<>();
    private static final List<Runnable> sanityChecks = new ArrayList<>();
    private static final List<Runnable> preTick = new ArrayList<>();
    private static final List<Runnable> postTick = new ArrayList<>();
    private static boolean measuringScenario;
    private static int tick;
    private static long tickStart;
    private static long[] samples = new long[MEASURED_TICKS];

    private PanelBenchmark() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) return;
        ServerLevel level = event.getServer().overworld();
        for (int cx = -2; cx <= 8; cx++)
            for (int cz = -2; cz <= 8; cz++)
                level.setChunkForced(cx, cz, true);
        tick = 0;
    }

    @SubscribeEvent
    public static void onTickStart(ServerTickEvent.Pre event) {
        if (!ENABLED) return;
        if (measuringScenario) preTick.forEach(Runnable::run);
        tickStart = System.nanoTime();
    }

    @SubscribeEvent
    public static void onTickEnd(ServerTickEvent.Post event) {
        if (!ENABLED) return;
        long duration = System.nanoTime() - tickStart;
        if (measuringScenario) postTick.forEach(Runnable::run);
        tick++;
        int measuredIndex = tick - WARMUP_TICKS - 1;
        if (measuredIndex >= 0 && measuredIndex < MEASURED_TICKS) samples[measuredIndex] = duration;
        if (measuredIndex != MEASURED_TICKS - 1) return;

        MinecraftServer server = event.getServer();
        if (!measuringScenario) {
            report.add(summarize("idle", samples));
            buildScenario(server.overworld());
            measuringScenario = true;
            tick = 0;
            samples = new long[MEASURED_TICKS];
            return;
        }
        report.add(summarize(SCENARIO, samples));
        sanityChecks.forEach(Runnable::run);
        writeReport();
        server.halt(false);
    }

    private static void buildScenario(ServerLevel level) {
        switch (SCENARIO) {
            case "stock" -> buildStockNetwork(level);
            case "logic" -> buildLogicCascade(level);
            case "order" -> buildConnectionOrder(level);
            case "filter" -> buildFilterSwap(level);
            case "rewrite" -> buildAddressRewrite(level);
            case "barrel" -> buildBarrelRewrite(level);
            case "phase" -> buildPhaseProbe(level);
            case "extrareset" -> buildExtraReset(level);
            case "display" -> buildDisplayGauges(level);
            case "nixie" -> buildNixieRows(level);
            case "corner" -> buildCorners(level);
            case "kinetic" -> buildKineticControl(level);
            case "names" -> buildNames(level);
            case "ponder" -> PonderSchematics.schedule(level, preTick, report);
            default -> throw new IllegalArgumentException("Unknown scenario " + SCENARIO);
        }
    }

    private static void buildStockNetwork(ServerLevel level) {
        List<Item> items = BuiltInRegistries.ITEM.stream()
                .filter(item -> item != Items.AIR)
                .sorted(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).toString()))
                .limit(16 * 27)
                .toList();

        for (int station = 0; station < 16; station++) {
            BlockPos chestPos = new BlockPos(station * 3, Y, 0);
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
            if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)
                for (int slot = 0; slot < 27; slot++) {
                    Item item = items.get(station * 27 + slot);
                    chest.setItem(slot, new ItemStack(item, new ItemStack(item).getMaxStackSize()));
                }
            BlockPos packagerPos = chestPos.above();
            level.setBlock(packagerPos, AllBlocks.PACKAGER.getDefaultState().setValue(PackagerBlock.FACING, Direction.UP), 3);
            BlockPos linkPos = packagerPos.east();
            level.setBlock(linkPos, AllBlocks.STOCK_LINK.getDefaultState()
                    .setValue(PackagerLinkBlock.FACE, AttachFace.WALL)
                    .setValue(PackagerLinkBlock.FACING, Direction.EAST), 3);
            if (level.getBlockEntity(linkPos) instanceof PackagerLinkBlockEntity link)
                link.behaviour.freqId = NETWORK;
        }

        List<FactoryPanelBehaviour> passive = new ArrayList<>();
        PanelBlockItem passiveItem = (PanelBlockItem) EGItems.PASSIVE_GAUGE.get();
        int index = 0;
        for (int block = 0; block < 10; block++)
            for (FactoryPanelBlock.PanelSlot slot : FactoryPanelBlock.PanelSlot.values()) {
                var panel = placeCustomPanel(level, new BlockPos(block * 2, Y, 4), slot, passiveItem);
                panel.setFilter(new ItemStack(items.get((index++ * 7) % items.size())));
                passive.add(panel);
            }

        List<FactoryPanelBehaviour> vanillaTargets = new ArrayList<>();
        for (int recipe = 0; recipe < 10; recipe++) {
            var target = placeVanillaPanel(level, new BlockPos(recipe * 2, Y, 8), FactoryPanelBlock.PanelSlot.TOP_LEFT);
            target.setFilter(new ItemStack(items.get(recipe)));
            target.count = 1;
            target.upTo = true;
            target.recipeAddress = "bench";
            for (int ingredient = 0; ingredient < 3; ingredient++) {
                var slot = FactoryPanelBlock.PanelSlot.values()[ingredient + 1];
                var source = placeVanillaPanel(level, new BlockPos(recipe * 2, Y, 8), slot);
                source.setFilter(new ItemStack(items.get(100 + recipe * 3 + ingredient)));
                target.addConnection(source.getPanelPosition());
            }
            vanillaTargets.add(target);
        }

        sanityChecks.add(() -> {
            int distinct = LogisticsManager.getSummaryOfNetwork(NETWORK, false).getStacks().size();
            long passiveWithStock = passive.stream().filter(p -> p.getLevelInStorage() > 0).count();
            long satisfiedTargets = vanillaTargets.stream().filter(p -> p.satisfied).count();
            long connected = vanillaTargets.stream().filter(p -> p.targetedBy.size() == 3).count();
            report.add("  sanity: distinct items on network=" + distinct
                    + ", passive gauges seeing stock=" + passiveWithStock + "/" + passive.size()
                    + ", vanilla targets satisfied=" + satisfiedTargets + "/" + vanillaTargets.size()
                    + ", vanilla targets with 3 inputs=" + connected + "/" + vanillaTargets.size());
        });
    }

    private static void buildLogicCascade(ServerLevel level) {
        PanelBlockItem logicItem = (PanelBlockItem) EGItems.LOGIC_GAUGE.get();
        PanelBlockItem stringItem = (PanelBlockItem) EGItems.STRING_GAUGE.get();
        var slots = FactoryPanelBlock.PanelSlot.values();
        int[] next = {0};

        List<FactoryPanelBehaviour> ring = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            var panel = placeCustomPanel(level, nextPos(next), slots[next[0]++ % 4], logicItem);
            ((ScrollOptionPanelBehaviour<?>) panel).value = LogicalMode.NOR.ordinal();
            ring.add(panel);
        }
        for (int i = 0; i < 3; i++)
            ring.get((i + 1) % 3).addConnection(ring.get(i).getPanelPosition());

        List<FactoryPanelBehaviour> all = new ArrayList<>(ring);
        FactoryPanelBehaviour previous = ring.getFirst();
        for (int i = 0; i < 30; i++) {
            var panel = placeCustomPanel(level, nextPos(next), slots[next[0]++ % 4], logicItem);
            panel.addConnection(previous.getPanelPosition());
            all.add(panel);
            previous = panel;
        }

        List<FactoryPanelBehaviour> layer = List.of(previous);
        for (int depth = 0; depth < 3; depth++) {
            List<FactoryPanelBehaviour> nextLayer = new ArrayList<>();
            for (var parent : layer)
                for (int child = 0; child < 3; child++) {
                    var panel = placeCustomPanel(level, nextPos(next), slots[next[0]++ % 4], logicItem);
                    panel.addConnection(parent.getPanelPosition());
                    nextLayer.add(panel);
                }
            all.addAll(nextLayer);
            layer = nextLayer;
        }

        List<StringPanelBehaviour> strings = new ArrayList<>();
        FactoryPanelBehaviour stringSource = previous;
        for (int i = 0; i < 10; i++) {
            var panel = (StringPanelBehaviour) placeCustomPanel(level, nextPos(next), slots[next[0]++ % 4], stringItem);
            panel.addConnection(stringSource.getPanelPosition());
            panel.setFilter("", "(\\w+)", "$1!");
            strings.add(panel);
            stringSource = panel;
        }

        sanityChecks.add(() -> {
            long connected = all.stream().filter(p -> !p.targetedBy.isEmpty()).count();
            report.add("  sanity: logic panels=" + all.size() + ", with an input=" + connected
                    + ", string panels with value=" + strings.stream().filter(s -> s.value != null && !s.value.isEmpty()).count() + "/" + strings.size()
                    + ", last string value='" + strings.getLast().value + "'");
        });
    }

    private static void buildConnectionOrder(ServerLevel level) {
        PanelBlockItem stringItem = (PanelBlockItem) EGItems.STRING_GAUGE.get();
        var slots = FactoryPanelBlock.PanelSlot.values();
        var target = (StringPanelBehaviour) placeCustomPanel(level, new BlockPos(10, Y, 40), slots[0], stringItem);
        String expected = "HGFEDCBA";
        for (int i = 0; i < expected.length(); i++) {
            BlockPos pos = new BlockPos(10 + (i * 7) % 11 - 5, Y, 40 + (i * 5) % 9 - 4);
            if (pos.equals(target.getPanelPosition().pos())) pos = pos.above();
            var source = (StringPanelBehaviour) placeCustomPanel(level, pos, slots[i % 4], stringItem);
            source.setFilter("", "^$", String.valueOf(expected.charAt(i)));
            source.value = String.valueOf(expected.charAt(i));
            target.addConnection(source.getPanelPosition());
        }

        sanityChecks.add(() -> {
            target.notifiedFromInput();
            String live = target.value;
            CompoundTag tag = new CompoundTag();
            target.write(tag, level.registryAccess(), false);
            target.read(tag, level.registryAccess(), false);
            target.notifiedFromInput();
            report.add("  sanity: expected='" + expected + "', live='" + live + "', after reload='" + target.value + "'"
                    + (expected.equals(live) && expected.equals(target.value) ? " OK" : " MISMATCH"));
        });
    }

    private static void buildFilterSwap(ServerLevel level) {
        BlockPos chestPos = new BlockPos(0, Y, 60);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Items.OAK_PLANKS, 2));
            chest.setItem(1, new ItemStack(Items.BIRCH_PLANKS, 10));
        }
        BlockPos packagerPos = chestPos.above();
        level.setBlock(packagerPos, AllBlocks.PACKAGER.getDefaultState().setValue(PackagerBlock.FACING, Direction.UP), 3);
        BlockPos linkPos = packagerPos.east();
        level.setBlock(linkPos, AllBlocks.STOCK_LINK.getDefaultState()
                .setValue(PackagerLinkBlock.FACE, AttachFace.WALL)
                .setValue(PackagerLinkBlock.FACING, Direction.EAST), 3);
        if (level.getBlockEntity(linkPos) instanceof PackagerLinkBlockEntity link)
            link.behaviour.freqId = NETWORK;

        ItemStack listFilter = AllItems.FILTER.asStack();
        listFilter.set(AllDataComponents.FILTER_ITEMS, ItemContainerContents.fromItems(List.of(
                new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.BIRCH_PLANKS))));

        var filter = (FilterPanelBehaviour) placeCustomPanel(level, new BlockPos(4, Y, 60), FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.FILTER_GAUGE.get());
        filter.setFilter(listFilter);
        filter.ponder$setFilter(new ItemStack(Items.OAK_PLANKS));

        var target = placeVanillaPanel(level, new BlockPos(4, Y, 60), FactoryPanelBlock.PanelSlot.TOP_RIGHT);
        target.setFilter(new ItemStack(Items.STICK));
        target.count = 1;
        target.upTo = false;
        target.recipeAddress = "bench";
        target.addConnection(filter.getPanelPosition());
        target.targetedBy.get(filter.getPanelPosition()).amount = 4;
        target.activeCraftingArrangement = new ArrayList<>(List.of(new ItemStack(Items.OAK_PLANKS, 2), ItemStack.EMPTY, ItemStack.EMPTY, new ItemStack(Items.OAK_PLANKS, 2)));
        FactoryPanelPosition filterPos = filter.getPanelPosition();
        FactoryPanelPosition targetPos = target.getPanelPosition();

        sanityChecks.add(() -> {
            var liveFilter = (FilterPanelBehaviour) FactoryPanelBehaviour.at(level, filterPos);
            var liveTarget = FactoryPanelBehaviour.at(level, targetPos);
            boolean swapped = liveFilter.getFilter().is(Items.BIRCH_PLANKS);
            boolean arrangement = liveTarget.activeCraftingArrangement.getFirst().is(Items.BIRCH_PLANKS);
            report.add("  sanity: filter gauge item=" + BuiltInRegistries.ITEM.getKey(liveFilter.getFilter().getItem())
                    + ", first arrangement slot=" + BuiltInRegistries.ITEM.getKey(liveTarget.activeCraftingArrangement.getFirst().getItem())
                    + (swapped && arrangement ? " OK" : " MISMATCH"));
        });
    }

    private static void buildAddressRewrite(ServerLevel level) {
        BlockPos chestPos = new BlockPos(0, Y, 80);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        ItemStack box = PackageItem.containing(List.of(new ItemStack(Items.DIAMOND, 3)));
        PackageItem.addAddress(box, "Alice");
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)
            chest.setItem(0, box);
        BlockPos packagerPos = chestPos.above();
        level.setBlock(packagerPos, AllBlocks.PACKAGER.getDefaultState().setValue(PackagerBlock.FACING, Direction.UP), 3);

        BlockPos panelPos = packagerPos.north();
        level.setBlock(panelPos, AllBlocks.FACTORY_GAUGE.getDefaultState()
                .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.WALL)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), 3);
        var panel = (StringPanelBehaviour) placeCustomPanel(level, panelPos, FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.STRING_GAUGE.get());
        panel.setFilter("", "Ali(.*)", "Bob$1");

        sanityChecks.add(() -> {
            if (!(level.getBlockEntity(packagerPos) instanceof PackagerBlockEntity packager)) {
                report.add("  sanity: packager missing MISMATCH");
                return;
            }
            packager.activate();
            String address = packager.heldBox.isEmpty() ? "<no package>" : PackageItem.getAddress(packager.heldBox);
            report.add("  sanity: factory logistics loaded=" + ModList.get().isLoaded("create_factory_logistics")
                    + ", rewriter interaction=" + panel.hasInteraction("rewriter")
                    + ", package address='" + address + "' (expected 'Bobce')"
                    + ("Bobce".equals(address) ? " OK" : " MISMATCH"));
        });
    }

    private static void buildBarrelRewrite(ServerLevel level) {
        BlockPos tankPos = new BlockPos(0, Y, 100);
        level.setBlock(tankPos, AllBlocks.FLUID_TANK.getDefaultState(), 3);
        BlockPos jarPackagerPos = tankPos.above();
        Block jarPackagerBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create_factory_logistics:jar_packager"));
        boolean hasFL = jarPackagerBlock != Blocks.AIR;
        if (hasFL) {
            BlockState state = jarPackagerBlock.defaultBlockState();
            if (state.hasProperty(PackagerBlock.FACING)) state = state.setValue(PackagerBlock.FACING, Direction.UP);
            level.setBlock(jarPackagerPos, state, 3);
        }
        BlockPos a = placeBarrelStation(level, new BlockPos(6, Y, 100), true);
        BlockPos b = placeBarrelStation(level, new BlockPos(12, Y, 100), false);
        BlockPos c = placeBarrelStation(level, new BlockPos(18, Y, 100), true);

        sanityChecks.add(() -> {
            ItemStack jar = ItemStack.EMPTY;
            if (hasFL && level.getBlockEntity(tankPos) instanceof FluidTankBlockEntity tank) {
                tank.getTankInventory().fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
                if (level.getBlockEntity(jarPackagerPos) instanceof PackagerBlockEntity jarPackager) {
                    jarPackager.activate();
                    jar = jarPackager.heldBox.copy();
                    jarPackager.heldBox = ItemStack.EMPTY;
                }
            }
            report.add("  sanity: FL jar created=" + (jar.isEmpty() ? "no" : jar.getItem() + " isPackage=" + PackageItem.isPackage(jar)));
            if (!jar.isEmpty()) PackageItem.addAddress(jar, "ciaoaoaoa");
            ItemStack itemBox = PackageItem.containing(List.of(new ItemStack(Items.DIAMOND, 3)));
            PackageItem.addAddress(itemBox, "ciaoaoaoa");
            runBarrelStation(level, "A jar+item, gauge", a, jar.copy(), itemBox.copy());
            runBarrelStation(level, "B jar+item, no gauge", b, jar.copy(), itemBox.copy());
            runBarrelStation(level, "C item only, gauge", c, ItemStack.EMPTY, itemBox.copy());
        });
    }

    private static BlockPos placeBarrelStation(ServerLevel level, BlockPos barrelPos, boolean withGauge) {
        level.setBlock(barrelPos, Blocks.BARREL.defaultBlockState(), 3);
        BlockPos packagerPos = barrelPos.above();
        level.setBlock(packagerPos, AllBlocks.PACKAGER.getDefaultState().setValue(PackagerBlock.FACING, Direction.UP), 3);
        if (withGauge) {
            BlockPos panelPos = packagerPos.north();
            level.setBlock(panelPos, AllBlocks.FACTORY_GAUGE.getDefaultState()
                    .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.WALL)
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), 3);
            var panel = (StringPanelBehaviour) placeCustomPanel(level, panelPos, FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.STRING_GAUGE.get());
            panel.setFilter("", "a", "b");
        }
        return packagerPos;
    }

    private static void runBarrelStation(ServerLevel level, String name, BlockPos packagerPos, ItemStack first, ItemStack second) {
        if (level.getBlockEntity(packagerPos.below()) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, first);
            barrel.setItem(1, second);
        }
        if (!(level.getBlockEntity(packagerPos) instanceof PackagerBlockEntity packager)) {
            report.add("  " + name + ": packager missing");
            return;
        }
        packager.activate();
        ItemStack held = packager.heldBox;
        StringBuilder left = new StringBuilder();
        if (level.getBlockEntity(packagerPos.below()) instanceof BarrelBlockEntity barrel)
            for (int i = 0; i < barrel.getContainerSize(); i++)
                if (!barrel.getItem(i).isEmpty()) left.append(" ").append(barrel.getItem(i));
        report.add("  " + name + ": out=" + (held.isEmpty() ? "<nothing>" : held + " addr='" + PackageItem.getAddress(held) + "'")
                + " signAddress='" + packager.signBasedAddress + "' left in barrel:" + left);
    }

    /**
     * Checks that the end of a long chain of gauges follows its source in the same tick:
     * a chain fed by an oscillating NOR ring, and a chain fed by a gauge that flips once every 100 ticks.
     */
    private static void buildPhaseProbe(ServerLevel level) {
        PanelBlockItem logicItem = (PanelBlockItem) EGItems.LOGIC_GAUGE.get();
        var slots = FactoryPanelBlock.PanelSlot.values();
        int[] next = {0};

        List<FactoryPanelBehaviour> ring = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            var panel = placeCustomPanel(level, nextPos(next), slots[next[0]++ % 4], logicItem);
            ((ScrollOptionPanelBehaviour<?>) panel).value = LogicalMode.NOR.ordinal();
            ring.add(panel);
        }
        for (int i = 0; i < 3; i++)
            ring.get((i + 1) % 3).addConnection(ring.get(i).getPanelPosition());
        FactoryPanelBehaviour ringEnd = chain(level, logicItem, slots, next, ring.getFirst(), 30);

        // A gauge with no inputs: NOR outputs true, OR outputs false
        var steady = placeCustomPanel(level, nextPos(next), slots[next[0]++ % 4], logicItem);
        ((ScrollOptionPanelBehaviour<?>) steady).value = LogicalMode.NOR.ordinal();
        FactoryPanelBehaviour steadyEnd = chain(level, logicItem, slots, next, steady, 30);

        // Create's own Factory Gauges powered through a redstone connection: powered while their input outputs true
        var ringVanilla = placeVanillaPanel(level, nextPos(next), slots[next[0]++ % 4]);
        ringVanilla.addConnection(ringEnd.getPanelPosition());
        var steadyVanilla = placeVanillaPanel(level, nextPos(next), slots[next[0]++ % 4]);
        steadyVanilla.addConnection(steadyEnd.getPanelPosition());
        FactoryPanelPosition rv = ringVanilla.getPanelPosition(), sv = steadyVanilla.getPanelPosition();
        List<Boolean> ringVan = new ArrayList<>(), steadyVan = new ArrayList<>();

        FactoryPanelPosition r0 = ring.getFirst().getPanelPosition(), re = ringEnd.getPanelPosition();
        FactoryPanelPosition s0 = steady.getPanelPosition(), se = steadyEnd.getPanelPosition();
        List<Boolean> ringSrc = new ArrayList<>(), ringOut = new ArrayList<>(), steadySrc = new ArrayList<>(), steadyOut = new ArrayList<>();
        int[] probeTick = {0};
        preTick.add(() -> {
            if (++probeTick[0] % 100 != 0) return;
            var live = (ScrollOptionPanelBehaviour<?>) FactoryPanelBehaviour.at(level, s0);
            live.value = live.value == LogicalMode.NOR.ordinal() ? LogicalMode.OR.ordinal() : LogicalMode.NOR.ordinal();
            live.checkForRedstoneInput();
        });
        postTick.add(() -> {
            ringSrc.add(output(level, r0));
            ringOut.add(output(level, re));
            steadySrc.add(output(level, s0));
            steadyOut.add(output(level, se));
            ringVan.add(FactoryPanelBehaviour.at(level, rv).redstonePowered);
            steadyVan.add(FactoryPanelBehaviour.at(level, sv).redstonePowered);
        });

        sanityChecks.add(() -> {
            report.add("  ring  -> chain of 30: " + lagReport(ringSrc, ringOut));
            report.add("  steady-> chain of 30: " + lagReport(steadySrc, steadyOut));
            report.add("  ring chain end -> Factory Gauge powered: " + lagReport(ringOut, ringVan));
            report.add("  steady chain end -> Factory Gauge powered: " + lagReport(steadyOut, steadyVan));
            int changes = 0;
            for (int i = 1; i < ringSrc.size(); i++) if (ringSrc.get(i) != ringSrc.get(i - 1)) changes++;
            report.add("  ring source changes=" + changes + " over " + ringSrc.size() + " ticks");
        });
    }

    private static void buildDisplayGauges(ServerLevel level) {
        PanelBlockItem expressionItem = (PanelBlockItem) EGItems.EXPRESSION_GAUGE.get();
        var number = (ExpressionPanelBehaviour) placeCustomPanel(level, new BlockPos(0, Y, 100), FactoryPanelBlock.PanelSlot.TOP_LEFT, expressionItem);
        var threshold = (ExpressionPanelBehaviour) placeCustomPanel(level, new BlockPos(0, Y, 100), FactoryPanelBlock.PanelSlot.TOP_RIGHT, expressionItem);
        var dial = (DialPanelBehaviour) placeCustomPanel(level, new BlockPos(0, Y, 100), FactoryPanelBlock.PanelSlot.BOTTOM_LEFT, (PanelBlockItem) EGItems.DIAL_GAUGE.get());
        var states = (LedPanelBehaviour) placeCustomPanel(level, new BlockPos(0, Y, 100), FactoryPanelBlock.PanelSlot.BOTTOM_RIGHT, (PanelBlockItem) EGItems.LED_GAUGE.get());
        var color = (ExpressionPanelBehaviour) placeCustomPanel(level, new BlockPos(2, Y, 100), FactoryPanelBlock.PanelSlot.TOP_LEFT, expressionItem);
        var rgb = (LedPanelBehaviour) placeCustomPanel(level, new BlockPos(2, Y, 100), FactoryPanelBlock.PanelSlot.TOP_RIGHT, (PanelBlockItem) EGItems.LED_GAUGE.get());
        var onOff = (LedPanelBehaviour) placeCustomPanel(level, new BlockPos(2, Y, 100), FactoryPanelBlock.PanelSlot.BOTTOM_LEFT, (PanelBlockItem) EGItems.LED_GAUGE.get());

        threshold.setFilter("signal(a, 20, 35)");
        dial.setRange(0, 100, false, "");
        states.configure(LedMode.STATES, 0x00AA00, 0, LedPanelBehaviour.DEFAULT_STATES);
        rgb.configure(LedMode.RGB, 0x00AA00, 0, LedPanelBehaviour.DEFAULT_STATES);
        onOff.configure(LedMode.ON_OFF, 0x123456, 0, LedPanelBehaviour.DEFAULT_STATES);

        threshold.addConnection(number.getPanelPosition());
        dial.addConnection(number.getPanelPosition());
        states.addConnection(threshold.getPanelPosition());
        onOff.addConnection(threshold.getPanelPosition());
        rgb.addConnection(color.getPanelPosition());
        number.setFilter("26");
        color.setFilter("rgb(255, 128, 0)");

        int[] t = {0};
        List<String> log = new ArrayList<>();
        preTick.add(() -> {
            t[0]++;
            if(t[0] == 40) number.setFilter("10");
            if(t[0] == 80) number.setFilter("50");
            if(t[0] == 120) threshold.setFilter("signal(a, 35, 20)");
        });
        postTick.add(() -> {
            if(t[0] != 30 && t[0] != 70 && t[0] != 110 && t[0] != 150) return;
            log.add("t" + t[0] + " threshold=" + threshold.getDisplayLinkComponent(false).getString()
                    + " redstone=" + threshold.getConnectionValue(net.liukrast.deployer.lib.registry.DeployerPanelConnections.REDSTONE).orElse(null)
                    + " dial=" + dial.getFraction()
                    + " states=" + states.hex() + " onOff=" + onOff.hex() + " rgb=" + rgb.hex());
        });
        sanityChecks.add(() -> report.add("  display: " + String.join(" | ", log)));

        BlockPos chestPos = new BlockPos(0, Y, 110);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Items.COBBLESTONE, 64));
            chest.setItem(1, new ItemStack(Items.COBBLESTONE, 64));
        }
        BlockPos packagerPos = chestPos.above();
        level.setBlock(packagerPos, AllBlocks.PACKAGER.getDefaultState().setValue(PackagerBlock.FACING, Direction.UP), 3);
        BlockPos linkPos = packagerPos.east();
        level.setBlock(linkPos, AllBlocks.STOCK_LINK.getDefaultState()
                .setValue(PackagerLinkBlock.FACE, AttachFace.WALL)
                .setValue(PackagerLinkBlock.FACING, Direction.EAST), 3);
        if (level.getBlockEntity(linkPos) instanceof PackagerLinkBlockEntity link)
            link.behaviour.freqId = NETWORK;

        var overflow = (OverflowPanelBehaviour) placeCustomPanel(level, new BlockPos(4, Y, 110), FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.OVERFLOW_GAUGE.get());
        overflow.setItem(new ItemStack(Items.COBBLESTONE));
        overflow.setRange(10, 40, false, "bench");
        FactoryPanelPosition overflowPos = overflow.getPanelPosition();
        sanityChecks.add(() -> {
            var live = (OverflowPanelBehaviour) FactoryPanelBehaviour.at(level, overflowPos);
            int left = LogisticsManager.getSummaryOfNetwork(NETWORK, true).getCountOf(new ItemStack(Items.COBBLESTONE));
            boolean held = level.getBlockEntity(packagerPos) instanceof PackagerBlockEntity packager && !packager.heldBox.isEmpty();
            report.add("  overflow: cobblestone left on network=" + left + " (start 40, stop 10), packager holding a package=" + held
                    + ", gauge label=" + live.getLabel().getString() + (left <= 40 ? " OK" : " MISMATCH"));
        });
    }

    private static void buildKineticControl(ServerLevel level) {
        for(int x = 18; x <= 26; x++)
            for(int z = 18; z <= 30; z++)
                for(int y = Y; y <= Y + 2; y++)
                    level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 3);

        BlockPos motorPos = new BlockPos(19, Y, 20);
        BlockPos gearshiftPos = motorPos.east();
        BlockPos shaftPos = gearshiftPos.east();
        level.setBlock(gearshiftPos, AllBlocks.SEQUENCED_GEARSHIFT.getDefaultState().setValue(com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock.VERTICAL, false)
                .setValue(com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock.HORIZONTAL_AXIS, Direction.Axis.X), 3);
        level.setBlock(shaftPos, AllBlocks.SHAFT.getDefaultState()
                .setValue(BlockStateProperties.AXIS, Direction.Axis.X), 3);
        BlockPos controlShaft = new BlockPos(20, Y, 26);
        BlockPos controlGearshift = new BlockPos(20, Y, 28);
        level.setBlock(controlShaft.west(), AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING, Direction.EAST), 3);
        level.setBlock(controlShaft, AllBlocks.SHAFT.getDefaultState().setValue(BlockStateProperties.AXIS, Direction.Axis.X), 3);
        level.setBlock(controlGearshift, AllBlocks.SEQUENCED_GEARSHIFT.getDefaultState().setValue(com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock.VERTICAL, false)
                .setValue(com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock.HORIZONTAL_AXIS, Direction.Axis.X), 3);
        BlockPos controllerPos = new BlockPos(24, Y, 20);
        level.setBlock(controllerPos, AllBlocks.ROTATION_SPEED_CONTROLLER.getDefaultState(), 3);

        PanelBlockItem expressionItem = (PanelBlockItem) EGItems.EXPRESSION_GAUGE.get();
        PanelBlockItem integerItem = (PanelBlockItem) EGItems.INT_GAUGE.get();
        var angle = (ExpressionPanelBehaviour) placeCustomPanel(level, new BlockPos(20, Y + 1, 23), FactoryPanelBlock.PanelSlot.TOP_LEFT, expressionItem);
        var speed = (ExpressionPanelBehaviour) placeCustomPanel(level, new BlockPos(24, Y + 1, 23), FactoryPanelBlock.PanelSlot.TOP_LEFT, expressionItem);
        var angleGauge = placeCustomPanel(level, gearshiftPos.above(), FactoryPanelBlock.PanelSlot.TOP_LEFT, integerItem);
        var speedGauge = placeCustomPanel(level, controllerPos.above(), FactoryPanelBlock.PanelSlot.TOP_LEFT, integerItem);
        angle.setFilter("0");
        speed.setFilter("0");
        angleGauge.addConnection(angle.getPanelPosition());
        speedGauge.addConnection(speed.getPanelPosition());

        int[] t = {0};
        List<String> log = new ArrayList<>();
        preTick.add(() -> {
            t[0]++;
            if(t[0] == 5) {
                level.setBlock(motorPos, AllBlocks.CREATIVE_MOTOR.getDefaultState()
                        .setValue(com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING, Direction.EAST), 3);
                level.setBlock(controlGearshift.west(), AllBlocks.CREATIVE_MOTOR.getDefaultState()
                        .setValue(com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING, Direction.EAST), 3);
            }
            if(t[0] == 20) { angle.setFilter("90"); speed.setFilter("64"); }
            if(t[0] == 80) { angle.setFilter("45"); speed.setFilter("-9999"); }
            if(t[0] == 140) angle.setFilter("405");
            if(t[0] == 160) level.setBlock(motorPos, Blocks.AIR.defaultBlockState(), 3);
            if(t[0] == 270) level.setBlock(gearshiftPos.above(), Blocks.AIR.defaultBlockState(), 3);
            if(t[0] == 290) {
                var again = placeCustomPanel(level, gearshiftPos.above(), FactoryPanelBlock.PanelSlot.TOP_LEFT, integerItem);
                again.addConnection(angle.getPanelPosition());
                angle.setFilter("90");
            }
            if(t[0] == 200) level.setBlock(motorPos, AllBlocks.CREATIVE_MOTOR.getDefaultState()
                    .setValue(com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING, Direction.EAST), 3);
        });
        postTick.add(() -> {
            if(t[0] > 340) return;
            var gearshift = (com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity) level.getBlockEntity(gearshiftPos);
            var shaft = (com.simibubi.create.content.kinetics.base.KineticBlockEntity) level.getBlockEntity(shaftPos);
            var controller = (com.simibubi.create.content.kinetics.speedController.SpeedControllerBlockEntity) level.getBlockEntity(controllerPos);
            if(gearshift == null || shaft == null || controller == null) return;
            var motor = (com.simibubi.create.content.kinetics.base.KineticBlockEntity) level.getBlockEntity(motorPos);
            var cs = (com.simibubi.create.content.kinetics.base.KineticBlockEntity) level.getBlockEntity(controlShaft);
            var cg = (com.simibubi.create.content.kinetics.base.KineticBlockEntity) level.getBlockEntity(controlGearshift);
            String line = "controlGearshift=" + (cg == null ? "none" : cg.getSpeed()) + " motor=" + (motor == null ? "none" : motor.getSpeed()) + " idle=" + gearshift.isIdle() + " in=" + gearshift.getSpeed() + " state=" + gearshift.getBlockState().getValue(com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock.STATE) + " shaft=" + shaft.getSpeed() + " controller=" + controller.targetSpeed.getValue()
                    + " angle=" + gearshift.saveWithoutMetadata(level.registryAccess()).getInt("extra_gauges$angle")
;
            if(log.isEmpty() || !log.getLast().endsWith(line)) log.add("t" + t[0] + " " + line);
        });
        sanityChecks.add(() -> report.add("  kinetic: " + String.join(" | ", log)));
    }

    private static void buildNames(ServerLevel level) {
        PanelBlockItem expressionItem = (PanelBlockItem) EGItems.EXPRESSION_GAUGE.get();
        var source = (ExpressionPanelBehaviour) placeCustomPanel(level, new BlockPos(30, Y, 30), FactoryPanelBlock.PanelSlot.TOP_LEFT, expressionItem);
        var target = (ExpressionPanelBehaviour) placeCustomPanel(level, new BlockPos(30, Y, 30), FactoryPanelBlock.PanelSlot.TOP_RIGHT, expressionItem);
        source.setFilter("7");
        target.setFilter("a * 2");
        target.addConnection(source.getPanelPosition());
        source.setCustomName("  Engine throttle with a very long name that goes on  ");
        sanityChecks.add(() -> {
            CompoundTag tag = new CompoundTag();
            source.write(tag, level.registryAccess(), false);
            source.setCustomName("");
            source.read(tag, level.registryAccess(), false);
            CompoundTag safe = new CompoundTag();
            source.writeSafe(safe, level.registryAccess());
            String name = source.getCustomName();
            List<MutableComponent> tip = new ArrayList<>();
            target.addHoverInformation(tip);
            report.add("  names: name='" + name + "' length=" + name.length() + " panelName=" + source.getPanelName().getString()
                    + " safeHasName=" + safe.toString().contains("CustomName") + " hover=" + tip.stream().map(MutableComponent::getString).toList()
                    + " target=" + target.getDisplayLinkComponent(false).getString()
                    + (name.equals("Engine throttle with a very long") ? " OK" : " MISMATCH"));
        });
    }

    private static void buildNixieRows(ServerLevel level) {
        buildNixieRow(level, "floor", new BlockPos(0, Y, 130), AttachFace.FLOOR, Direction.NORTH);
        buildNixieRow(level, "wall", new BlockPos(0, Y + 4, 140), AttachFace.WALL, Direction.EAST);
        buildNixieRow(level, "ceiling", new BlockPos(0, Y + 8, 150), AttachFace.CEILING, Direction.SOUTH);
    }

    private static void buildNixieRow(ServerLevel level, String name, BlockPos start, AttachFace face, Direction facing) {
        BlockState state = AllBlocks.FACTORY_GAUGE.getDefaultState()
                .setValue(BlockStateProperties.ATTACH_FACE, face)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        PanelBlockItem nixieItem = (PanelBlockItem) EGItems.NIXIE_GAUGE.get();
        List<NixiePanelBehaviour> row = new ArrayList<>();
        NixieGeometry.Cell cell = new NixieGeometry.Cell(start, FactoryPanelBlock.PanelSlot.TOP_LEFT);
        for(int i = 0; i < 5; i++) {
            row.add(placeNixie(level, cell, state, nixieItem));
            if(i < 4) cell = nextCell(cell, state, NixieAxis.HORIZONTAL);
        }
        NixieGeometry.Cell below = nextCell(new NixieGeometry.Cell(start, FactoryPanelBlock.PanelSlot.TOP_LEFT), state, NixieAxis.VERTICAL);
        NixiePanelBehaviour lone = placeNixie(level, below, state, nixieItem);
        NixiePanelBehaviour lower = placeNixie(level, nextCell(below, state, NixieAxis.VERTICAL), state, nixieItem);

        BlockPos sourcePos = start.offset(0, 0, -6);
        if(face != AttachFace.FLOOR) sourcePos = start.below(2);
        var digits = (ExpressionPanelBehaviour) placeCustomPanel(level, sourcePos, FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.EXPRESSION_GAUGE.get());
        var seven = (ExpressionPanelBehaviour) placeCustomPanel(level, sourcePos, FactoryPanelBlock.PanelSlot.TOP_RIGHT, (PanelBlockItem) EGItems.EXPRESSION_GAUGE.get());
        digits.setFilter("31415");
        seven.setFilter("7");
        row.get(2).addConnection(digits.getPanelPosition());
        lone.addConnection(seven.getPanelPosition());

        int[] t = {0};
        List<String> log = new ArrayList<>();
        preTick.add(() -> {
            t[0]++;
            if(t[0] == 60) row.get(1).addConnection(seven.getPanelPosition());
        });
        postTick.add(() -> {
            if(t[0] != 50 && t[0] != 100) return;
            StringBuilder line = new StringBuilder("t" + t[0] + " row=");
            for(NixiePanelBehaviour n : row) line.append('[').append(n.getGlyph()).append(']');
            line.append(" axes=");
            for(NixiePanelBehaviour n : row) line.append(n.getAxis().name().charAt(0));
            line.append(" below=").append(lone.getAxis()).append('[').append(lone.getGlyph()).append(']')
                    .append(" lower=").append(lower.getAxis()).append('[').append(lower.getGlyph()).append(']');
            log.add(line.toString());
        });
        sanityChecks.add(() -> {
            String expected = "t50 row=[3][1][4][1][5] axes=HHHHH below=VERTICAL[7] lower=VERTICAL[] | t100 row=[7][3][1][4][1] axes=HHHHH below=VERTICAL[7] lower=VERTICAL[]";
            String got = String.join(" | ", log);
            report.add("  nixie " + name + ": " + got + (got.equals(expected) ? " OK" : " MISMATCH"));
        });
    }

    private static NixiePanelBehaviour placeNixie(ServerLevel level, NixieGeometry.Cell cell, BlockState state, PanelBlockItem item) {
        if(!(level.getBlockEntity(cell.pos()) instanceof FactoryPanelBlockEntity)) level.setBlock(cell.pos(), state, 3);
        var be = (FactoryPanelBlockEntity) Objects.requireNonNull(level.getBlockEntity(cell.pos()));
        item.applyToSlot(be, cell.slot(), NETWORK);
        return (NixiePanelBehaviour) be.panels.get(cell.slot());
    }

    private static NixieGeometry.Cell nextCell(NixieGeometry.Cell cell, BlockState state, NixieAxis axis) {
        net.minecraft.world.phys.Vec3 target = net.minecraft.world.phys.Vec3.atLowerCornerOf(cell.pos())
                .add(NixieGeometry.point(state, cell.slot(), 1.5 / 16)).add(NixieGeometry.step(state, axis, true));
        BlockPos pos = BlockPos.containing(target);
        net.minecraft.world.phys.Vec3 local = target.subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(pos));
        for(FactoryPanelBlock.PanelSlot slot : FactoryPanelBlock.PanelSlot.values())
            if(NixieGeometry.point(state, slot, 1.5 / 16).distanceToSqr(local) < 1e-3) return new NixieGeometry.Cell(pos, slot);
        throw new IllegalStateException("no slot at " + target);
    }

    private static void buildCorners(ServerLevel level) {
        buildCornerSignal(level, "outer", new BlockPos(60, Y, 118), false);
        buildCornerSignal(level, "inner", new BlockPos(80, Y, 118), true);
        buildCornerStock(level, new BlockPos(100, Y, 118));
        buildCornerLever(level, new BlockPos(120, Y, 118));
        buildCornerDrops(level, "support", new BlockPos(60, Y, 135), true);
        buildCornerDrops(level, "twin", new BlockPos(80, Y, 135), false);
        buildCornerSingleInput(level, new BlockPos(100, Y, 135));
        buildCornerSides(level, new BlockPos(120, Y, 135));
        checkReadWithoutLevel(level);
    }

    private static void checkReadWithoutLevel(ServerLevel level) {
        BlockPos pos = new BlockPos(60, Y, 100);
        var dial = (DialPanelBehaviour) placeCustomPanel(level, pos, FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.DIAL_GAUGE.get());
        var tag = dial.blockEntity.saveWithFullMetadata(level.registryAccess());
        var read = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(pos, dial.blockEntity.getBlockState(), tag, level.registryAccess());
        boolean ok = read instanceof FactoryPanelBlockEntity be && be.panels.get(FactoryPanelBlock.PanelSlot.TOP_LEFT) instanceof DialPanelBehaviour panel
                && panel.isActive() && be.getAllBehaviours().contains(panel);
        report.add("  read without level:" + (ok ? " OK" : " MISMATCH"));
    }

    private static void buildCornerSides(ServerLevel level, BlockPos support) {
        CornerPanelBehaviour corner = placeCorner(level, support, false);
        FactoryPanelPosition cornerPos = corner.getPanelPosition();
        var item = (PanelBlockItem) EGItems.EXPRESSION_GAUGE.get();
        var a = (ExpressionPanelBehaviour) placeCustomPanel(level, support.offset(0, -2, -6), FactoryPanelBlock.PanelSlot.TOP_LEFT, item);
        var b = (ExpressionPanelBehaviour) placeCustomPanel(level, support.offset(0, -2, -6), FactoryPanelBlock.PanelSlot.TOP_RIGHT, item);
        a.setFilter("42");
        b.setFilter("8");
        int[] t = {0};
        List<String> failed = new ArrayList<>();
        boolean[] ran = {false};
        preTick.add(() -> {
            if(++t[0] != 30) return;
            var in = (CornerPanelBehaviour) FactoryPanelBehaviour.at(level, cornerPos);
            var out = (CornerPanelBehaviour) FactoryPanelBehaviour.at(level, in.getPair());
            BlockPos dialPos = out.getPos().offset(0, 0, 6).atY(Y - 2);
            var dial = (DialPanelBehaviour) placeCustomPanel(level, dialPos, FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.DIAL_GAUGE.get());
            var second = (DialPanelBehaviour) placeCustomPanel(level, dialPos, FactoryPanelBlock.PanelSlot.TOP_RIGHT, (PanelBlockItem) EGItems.DIAL_GAUGE.get());
            dial.addConnection(out.getPanelPosition());
            in.addConnection(a.getPanelPosition());
            FactoryPanelConnection made = dial.targetedBy.get(out.getPanelPosition());
            var types = net.liukrast.deployer.lib.logistics.board.connection.ProvidesConnection.getPossibleConnections((net.liukrast.deployer.lib.logistics.board.connection.ProvidesConnection) FactoryPanelBehaviour.at(level, made), (net.liukrast.deployer.lib.logistics.board.connection.ProvidesConnection) dial);
            if(types.isEmpty() || types.iterator().next() != net.liukrast.deployer.lib.registry.DeployerPanelConnections.NUMBERS.get()) failed.add("type of early output " + types);
            if(out.canBePointed(b) == null) failed.add("input allowed on the output side");
            out.addConnection(b.getPanelPosition());
            if(!out.targetedBy.isEmpty()) failed.add("input added on the output side");
            if(in.canBePointed(b) == null) failed.add("second input allowed");
            if(in.canPoint(second) == null) failed.add("output allowed from the input side");
            second.addConnection(in.getPanelPosition());
            if(!second.targetedBy.isEmpty()) failed.add("output added from the input side");
            if(out.canPoint(second) != null) failed.add("second output refused");
            second.addConnection(out.getPanelPosition());
            if(second.targetedBy.size() != 1) failed.add("second output missing");
            BlockPos lever = support.offset(1, -2, -4);
            level.setBlock(lever, Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR), 3);
            if(in.canConnectToBlock(lever) == null || out.canConnectToBlock(lever) == null) failed.add("lever allowed as second input");
            out.addConnection(new FactoryPanelPosition(lever, FactoryPanelBlock.PanelSlot.TOP_LEFT));
            if(!out.getTargetedByExtra().isEmpty()) failed.add("lever added as second input");
            BlockPos link = dialPos.offset(1, 0, -2);
            for(int i = 0; i < 2; i++) {
                level.setBlock(link.east(i), AllBlocks.REDSTONE_LINK.getDefaultState().setValue(BlockStateProperties.FACING, Direction.UP), 3);
                FactoryPanelPosition linkPos = new FactoryPanelPosition(link.east(i), FactoryPanelBlock.PanelSlot.TOP_LEFT);
                if(in.canConnectToBlock(linkPos.pos()) == null) failed.add("output link allowed on the input side");
                if(out.canConnectToBlock(linkPos.pos()) != null) failed.add("output link " + i + " refused");
                out.addConnection(linkPos);
            }
            if(out.targetedByLinks.size() != 2) failed.add("output links=" + out.targetedByLinks.size());
            ran[0] = true;
        });
        sanityChecks.add(() -> report.add("  corner sides:" + (ran[0] && failed.isEmpty() ? " OK" : " " + failed + " MISMATCH")));
    }

    private static void buildCornerDrops(ServerLevel level, String name, BlockPos support, boolean breakSupport) {
        CornerPanelBehaviour corner = placeCorner(level, support, false);
        FactoryPanelPosition cornerPos = corner.getPanelPosition();
        int[] t = {0};
        int[] drops = {-1};
        AABB area = new AABB(support).inflate(6);
        preTick.add(() -> {
            t[0]++;
            if(t[0] != 40) return;
            var live = (CornerPanelBehaviour) FactoryPanelBehaviour.at(level, cornerPos);
            if(live == null || live.getPair() == null) return;
            level.destroyBlock(breakSupport ? support : live.getPair().pos(), true);
        });
        postTick.add(() -> {
            if(t[0] != 100) return;
            drops[0] = level.getEntitiesOfClass(ItemEntity.class, area).stream()
                    .filter(e -> e.getItem().is(EGItems.CORNER_GAUGE.get()))
                    .mapToInt(e -> e.getItem().getCount()).sum();
        });
        sanityChecks.add(() -> report.add("  corner drops " + name + ": corner gauges dropped=" + drops[0] + (drops[0] == 1 ? " OK" : " MISMATCH")));
    }

    private static void buildCornerSingleInput(ServerLevel level, BlockPos support) {
        CornerPanelBehaviour corner = placeCorner(level, support, false);
        var a = (ExpressionPanelBehaviour) placeCustomPanel(level, support.offset(0, -2, -6), FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.EXPRESSION_GAUGE.get());
        var b = (ExpressionPanelBehaviour) placeCustomPanel(level, support.offset(0, -2, -6), FactoryPanelBlock.PanelSlot.TOP_RIGHT, (PanelBlockItem) EGItems.EXPRESSION_GAUGE.get());
        a.setFilter("42");
        b.setFilter("8");
        corner.addConnection(a.getPanelPosition());
        corner.addConnection(b.getPanelPosition());
        FactoryPanelPosition cornerPos = corner.getPanelPosition();
        DialPanelBehaviour[] dial = {null};
        int[] t = {0};
        String[] got = {"none"};
        preTick.add(() -> {
            t[0]++;
            if(t[0] != 30) return;
            var live = (CornerPanelBehaviour) FactoryPanelBehaviour.at(level, cornerPos);
            if(live == null || live.getPair() == null) return;
            dial[0] = (DialPanelBehaviour) placeCustomPanel(level, live.getPair().pos().offset(0, 0, 6).atY(Y - 2), FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.DIAL_GAUGE.get());
            dial[0].setRange(0, 100, false, "");
            dial[0].addConnection(live.getPair());
        });
        postTick.add(() -> {
            if(t[0] == 80 && dial[0] != null) got[0] = dial[0].getDisplayLinkComponent(false).getString();
        });
        int inputs = corner.targetedBy.size();
        sanityChecks.add(() -> report.add("  corner single input: inputs=" + inputs + " dial=" + got[0] + (inputs == 1 && "42".equals(got[0]) ? " OK" : " MISMATCH")));
    }

    private static CornerPanelBehaviour placeCorner(ServerLevel level, BlockPos support, boolean inner) {
        for(BlockPos clear : BlockPos.betweenClosed(support.offset(-3, -2, -8), support.offset(3, 4, 8)))
            level.setBlock(clear, Blocks.AIR.defaultBlockState(), 3);
        for(BlockPos floor : BlockPos.betweenClosed(support.offset(-3, -3, -8), support.offset(3, -3, 8)))
            level.setBlock(floor, Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(support, Blocks.STONE.defaultBlockState(), 3);
        BlockPos panelPos = support.above();
        if(inner) for(Direction d : Direction.Plane.HORIZONTAL) {
            level.setBlock(panelPos.relative(d), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(panelPos.relative(d).above(), Blocks.STONE.defaultBlockState(), 3);
        }
        level.setBlock(panelPos, AllBlocks.FACTORY_GAUGE.getDefaultState()
                .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), 3);
        var be = (FactoryPanelBlockEntity) Objects.requireNonNull(level.getBlockEntity(panelPos));
        ((PanelBlockItem) EGItems.CORNER_GAUGE.get()).applyToSlot(be, FactoryPanelBlock.PanelSlot.TOP_LEFT, NETWORK);
        return (CornerPanelBehaviour) be.panels.get(FactoryPanelBlock.PanelSlot.TOP_LEFT);
    }

    private static void buildCornerSignal(ServerLevel level, String name, BlockPos support, boolean inner) {
        CornerPanelBehaviour corner = placeCorner(level, support, inner);
        var number = (ExpressionPanelBehaviour) placeCustomPanel(level, support.offset(0, -2, -6), FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.EXPRESSION_GAUGE.get());
        number.setFilter("42");
        corner.addConnection(number.getPanelPosition());
        FactoryPanelPosition cornerPos = corner.getPanelPosition();
        DialPanelBehaviour[] dial = {null};
        int[] t = {0};
        List<String> log = new ArrayList<>();
        preTick.add(() -> {
            t[0]++;
            if(t[0] == 30) {
                var live = (CornerPanelBehaviour) FactoryPanelBehaviour.at(level, cornerPos);
                if(live == null || live.getPair() == null) return;
                dial[0] = (DialPanelBehaviour) placeCustomPanel(level, live.getPair().pos().offset(0, 0, 6).atY(Y - 2), FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.DIAL_GAUGE.get());
                dial[0].setRange(0, 100, false, "");
                dial[0].addConnection(live.getPair());
            }
            if(t[0] == 70) number.setFilter("7");
        });
        postTick.add(() -> {
            if(t[0] != 60 && t[0] != 100) return;
            var live = (CornerPanelBehaviour) FactoryPanelBehaviour.at(level, cornerPos);
            var pair = live == null || live.getPair() == null ? null : FactoryPanelBehaviour.at(level, live.getPair());
            String pairInfo = pair instanceof CornerPanelBehaviour other
                    ? other.getRole() + " " + other.getPanelPosition().pos().subtract(cornerPos.pos()).toShortString() + " " + level.getBlockState(other.getPos()).getValue(FactoryPanelBlock.FACE)
                    : "none";
            log.add("t" + t[0] + " own=" + (live == null ? "gone" : live.getRole() + " toward " + live.getToward())
                    + " pair=" + pairInfo
                    + " dial=" + (dial[0] == null ? "none" : dial[0].getDisplayLinkComponent(false).getString()));
        });
        sanityChecks.add(() -> {
            String got = String.join(" | ", log);
            boolean ok = log.size() == 2 && log.get(0).endsWith("dial=42") && log.get(1).endsWith("dial=7");
            report.add("  corner " + name + ": " + got + (ok ? " OK" : " MISMATCH"));
        });
    }

    private static void buildCornerLever(ServerLevel level, BlockPos support) {
        CornerPanelBehaviour corner = placeCorner(level, support, false);
        BlockPos leverPos = support.offset(0, -2, -4);
        BlockState lever = Blocks.LEVER.defaultBlockState()
                .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        level.setBlock(leverPos, lever, 3);
        corner.addConnection(new FactoryPanelPosition(leverPos, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        FactoryPanelPosition cornerPos = corner.getPanelPosition();
        LedPanelBehaviour[] led = {null};
        int[] t = {0};
        List<String> log = new ArrayList<>();
        preTick.add(() -> {
            t[0]++;
            if(t[0] == 30) {
                var live = (CornerPanelBehaviour) FactoryPanelBehaviour.at(level, cornerPos);
                if(live == null || live.getPair() == null) return;
                led[0] = (LedPanelBehaviour) placeCustomPanel(level, live.getPair().pos().offset(0, 0, 6).atY(Y - 2), FactoryPanelBlock.PanelSlot.TOP_LEFT, (PanelBlockItem) EGItems.LED_GAUGE.get());
                led[0].configure(LedMode.ON_OFF, 0x00AA00, 0, LedPanelBehaviour.DEFAULT_STATES);
                led[0].addConnection(live.getPair());
            }
            if(t[0] == 50) setPowered(level, leverPos, true);
            if(t[0] == 90) setPowered(level, leverPos, false);
        });
        postTick.add(() -> {
            if(t[0] != 45 && t[0] != 80 && t[0] != 120) return;
            log.add("t" + t[0] + " led=" + (led[0] == null ? "none" : led[0].hex()));
        });
        sanityChecks.add(() -> {
            boolean ok = log.size() == 3 && log.get(0).endsWith("#000000") && log.get(1).endsWith("#00AA00") && log.get(2).endsWith("#000000");
            report.add("  corner lever: " + String.join(" | ", log) + (ok ? " OK" : " MISMATCH"));
        });
    }

    private static void buildCornerStock(ServerLevel level, BlockPos support) {
        CornerPanelBehaviour corner = placeCorner(level, support, false);
        FactoryPanelBehaviour source = placeVanillaPanel(level, support.offset(0, -2, -6), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        source.setFilter(new ItemStack(Items.COBBLESTONE));
        FactoryPanelPosition sourcePos = source.getPanelPosition();
        corner.addConnection(sourcePos);
        FactoryPanelPosition cornerPos = corner.getPanelPosition();
        FactoryPanelBehaviour[] target = {null};
        int[] t = {0};
        preTick.add(() -> {
            t[0]++;
            if(t[0] != 30) return;
            var live = (CornerPanelBehaviour) FactoryPanelBehaviour.at(level, cornerPos);
            if(live == null || live.getPair() == null) return;
            target[0] = placeVanillaPanel(level, live.getPair().pos().offset(0, 0, 6).atY(Y - 2), FactoryPanelBlock.PanelSlot.TOP_LEFT);
            target[0].setFilter(new ItemStack(Items.STONE));
            target[0].addConnection(live.getPair());
        });
        sanityChecks.add(() -> {
            if(target[0] == null) {
                report.add("  corner stock: target not placed MISMATCH");
                return;
            }
            var live = (CornerPanelBehaviour) FactoryPanelBehaviour.at(level, cornerPos);
            FactoryPanelConnection connection = target[0].targetedBy.values().stream().findFirst().orElse(null);
            FactoryPanelBehaviour resolved = connection == null ? null : FactoryPanelBehaviour.at(level, connection);
            boolean ok = resolved != null && resolved.getPanelPosition().equals(sourcePos) && connection.from.equals(live.getPair()) && resolved.getFilter().is(Items.COBBLESTONE);
            report.add("  corner stock: target reads from " + (resolved == null ? "nothing" : resolved.getPanelPosition().pos().toShortString() + " filter=" + resolved.getFilter().getItem())
                    + " through " + (connection == null ? "-" : connection.from.pos().toShortString()) + (ok ? " OK" : " MISMATCH"));
        });
    }

    private static void buildExtraReset(ServerLevel level) {
        PanelBlockItem counterItem = (PanelBlockItem) EGItems.COUNTER_GAUGE.get();
        probeSource(level, counterItem, new BlockPos(0, Y, 60), Blocks.LEVER, "lever");
        probeSource(level, counterItem, new BlockPos(0, Y, 64), Blocks.STONE_BUTTON, "button");
    }

    private static void probeSource(ServerLevel level, PanelBlockItem counterItem, BlockPos gaugePos, Block sourceBlock, String name) {
        var counter = placeCustomPanel(level, gaugePos, FactoryPanelBlock.PanelSlot.TOP_LEFT, counterItem);
        FactoryPanelPosition cp = counter.getPanelPosition();
        BlockPos sourcePos = gaugePos.east(2);
        level.setBlock(sourcePos.below(), Blocks.STONE.defaultBlockState(), 3);
        BlockState off = sourceBlock.defaultBlockState()
                .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        level.setBlock(sourcePos, off, 3);
        counter.addConnection(new FactoryPanelPosition(sourcePos, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        var conn = ((net.liukrast.deployer.lib.mixinExtensions.FPBExtension) counter).deployer$getExtra().get(sourcePos);
        var modes = net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour.extraModes((net.liukrast.deployer.lib.logistics.board.connection.ProvidesConnection) counter, off);
        report.add("  " + name + ": connected=" + (conn != null) + " modes=" + modes
                + " default=" + (conn == null ? null : net.liukrast.deployer.lib.logistics.board.connection.ProvidesConnection.getCurrentConnection(conn, () -> null)));
        int[] t = {0};
        List<String> log = new ArrayList<>();
        preTick.add(() -> {
            t[0]++;
            var c = (net.liukrast.eg.content.logistics.board.CounterPanelBehaviour) FactoryPanelBehaviour.at(level, cp);
            switch (t[0]) {
                case 5, 15, 45, 55 -> setPowered(level, sourcePos, true);
                case 10, 20, 50, 60 -> setPowered(level, sourcePos, false);
                case 30 -> {
                    var cc = ((net.liukrast.deployer.lib.mixinExtensions.FPBExtension) c).deployer$getExtra().get(sourcePos);
                    if (cc != null) ((net.liukrast.deployer.lib.mixinExtensions.FPCExtension) cc).deployer$setLinkMode(net.liukrast.eg.registry.EGPanelConnections.RESET.get());
                    c.checkForRedstoneInput();
                }
                default -> {}
            }
        });
        postTick.add(() -> {
            if (t[0] != 9 && t[0] != 21 && t[0] != 46 && t[0] != 61) return;
            var c = (net.liukrast.eg.content.logistics.board.CounterPanelBehaviour) FactoryPanelBehaviour.at(level, cp);
            log.add("t" + t[0] + " count=" + c.count + " bulb=" + c.getBulbState());
        });
        sanityChecks.add(() -> report.add("  " + name + ": " + String.join(", ", log)));
    }

    private static void setPowered(ServerLevel level, BlockPos pos, boolean on) {
        level.setBlock(pos, level.getBlockState(pos).setValue(BlockStateProperties.POWERED, on), 3);
    }

    private static FactoryPanelBehaviour chain(ServerLevel level, PanelBlockItem item, FactoryPanelBlock.PanelSlot[] slots, int[] next, FactoryPanelBehaviour from, int length) {
        FactoryPanelBehaviour previous = from;
        for (int i = 0; i < length; i++) {
            var panel = placeCustomPanel(level, nextPos(next), slots[next[0]++ % 4], item);
            panel.addConnection(previous.getPanelPosition());
            previous = panel;
        }
        return previous;
    }

    private static boolean output(ServerLevel level, FactoryPanelPosition pos) {
        return !FactoryPanelBehaviour.at(level, pos).redstonePowered;
    }

    private static String lagReport(List<Boolean> source, List<Boolean> out) {
        StringBuilder sb = new StringBuilder();
        for (int lag = 0; lag <= 3; lag++) {
            int same = 0, total = 0;
            for (int i = lag; i < out.size(); i++, total++) if (out.get(i).equals(source.get(i - lag))) same++;
            sb.append("lag").append(lag).append("=").append(same).append("/").append(total).append(" ");
        }
        List<Integer> misses = new ArrayList<>();
        for (int i = 0; i < out.size(); i++) if (!out.get(i).equals(source.get(i))) misses.add(i);
        if (!misses.isEmpty() && misses.size() < out.size() / 2)
            sb.append("lag0 misses at ticks ").append(misses.getFirst()).append("..").append(misses.getLast()).append(" (").append(misses.size()).append(") ");
        return sb.toString().trim();
    }

    private static BlockPos nextPos(int[] counter) {
        int block = counter[0] / 4;
        return new BlockPos((block % 20) * 2, Y, 20 + (block / 20) * 2);
    }

    private static FactoryPanelBlockEntity ensurePanelBlock(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof FactoryPanelBlockEntity)) {
            BlockState state = AllBlocks.FACTORY_GAUGE.getDefaultState()
                    .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR)
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
            level.setBlock(pos, state, 3);
        }
        return (FactoryPanelBlockEntity) Objects.requireNonNull(level.getBlockEntity(pos));
    }

    private static FactoryPanelBehaviour placeVanillaPanel(ServerLevel level, BlockPos pos, FactoryPanelBlock.PanelSlot slot) {
        var be = ensurePanelBlock(level, pos);
        be.addPanel(slot, NETWORK);
        return be.panels.get(slot);
    }

    private static FactoryPanelBehaviour placeCustomPanel(ServerLevel level, BlockPos pos, FactoryPanelBlock.PanelSlot slot, PanelBlockItem item) {
        var be = ensurePanelBlock(level, pos);
        item.applyToSlot(be, slot, NETWORK);
        return be.panels.get(slot);
    }

    private static String summarize(String name, long[] values) {
        long[] sorted = values.clone();
        Arrays.sort(sorted);
        double mean = Arrays.stream(sorted).average().orElse(0) / 1e6;
        return String.format(Locale.ROOT, "[%s] %-6s mean=%.3fms p50=%.3fms p95=%.3fms p99=%.3fms max=%.3fms",
                LABEL, name, mean,
                sorted[sorted.length / 2] / 1e6,
                sorted[(int) (sorted.length * 0.95)] / 1e6,
                sorted[(int) (sorted.length * 0.99)] / 1e6,
                sorted[sorted.length - 1] / 1e6);
    }

    private static void writeReport() {
        report.forEach(line -> System.out.println("EG-BENCH " + line));
        try {
            Files.write(OUTPUT, report, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
