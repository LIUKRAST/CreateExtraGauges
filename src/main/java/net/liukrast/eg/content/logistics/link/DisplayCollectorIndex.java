package net.liukrast.eg.content.logistics.link;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class DisplayCollectorIndex {
    private static final Map<LevelAccessor, Map<BlockPos, Set<BlockPos>>> INDEX = new WeakHashMap<>();

    private DisplayCollectorIndex() {}

    static synchronized void add(LevelAccessor level, BlockPos source, BlockPos collector) {
        INDEX.computeIfAbsent(level, l -> new HashMap<>()).computeIfAbsent(source.immutable(), s -> new HashSet<>()).add(collector.immutable());
    }

    static synchronized void remove(LevelAccessor level, BlockPos source, BlockPos collector) {
        Map<BlockPos, Set<BlockPos>> bySource = INDEX.get(level);
        if (bySource == null) return;
        Set<BlockPos> collectors = bySource.get(source);
        if (collectors == null) return;
        collectors.remove(collector);
        if (collectors.isEmpty()) bySource.remove(source);
    }

    public static synchronized List<BlockPos> collectors(LevelAccessor level, BlockPos source) {
        Map<BlockPos, Set<BlockPos>> bySource = INDEX.get(level);
        if (bySource == null) return List.of();
        Set<BlockPos> collectors = bySource.get(source);
        return collectors == null ? List.of() : List.copyOf(collectors);
    }
}
