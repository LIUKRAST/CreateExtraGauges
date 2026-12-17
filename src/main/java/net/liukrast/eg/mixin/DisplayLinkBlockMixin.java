package net.liukrast.eg.mixin;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import net.liukrast.eg.content.logistics.link.DisplayCollectorBlockEntity;
import net.liukrast.eg.content.logistics.link.DisplayCollectorIndex;
import net.liukrast.eg.registry.EGBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(value = DisplayLinkBlock.class, remap = false)
public class DisplayLinkBlockMixin {

    @Inject(method = "forEachAttachedGatherer", at = @At("HEAD"))
    private static void forEachAttachedGatherer(LevelAccessor level, BlockPos pos, Consumer<DisplayLinkBlockEntity> callback, CallbackInfo ci) {
        for (BlockPos collectorPos : DisplayCollectorIndex.collectors(level, pos)) {
            if (!level.getBlockState(collectorPos).is(EGBlocks.DISPLAY_COLLECTOR.get()))
                continue;
            if (!(level.getBlockEntity(collectorPos) instanceof DisplayCollectorBlockEntity collector))
                continue;
            if (collector.activeSource == null || !collector.getSourcePosition().equals(pos))
                continue;
            callback.accept(collector);
        }
    }
}
