package net.liukrast.eg.mixin;

import com.simibubi.create.content.kinetics.crafter.ConnectedInputHandler;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(value = ConnectedInputHandler.ConnectedInput.class, remap = false)
public interface ConnectedInputAccessor {
    @Accessor("isController")
    boolean extra_gauges$isController();

    @Accessor("data")
    List<BlockPos> extra_gauges$getData();
}
