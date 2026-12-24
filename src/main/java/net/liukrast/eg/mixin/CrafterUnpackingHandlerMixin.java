package net.liukrast.eg.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.impl.unpacking.CrafterUnpackingHandler;
import net.liukrast.eg.content.logistics.CrafterShape;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = CrafterUnpackingHandler.class, remap = false)
public class CrafterUnpackingHandlerMixin {
    @ModifyExpressionValue(
            method = "unpack",
            at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/logistics/stockTicker/PackageOrderWithCrafts;getCraftingInformation()Ljava/util/List;")
    )
    private List<BigItemStack> extra_gauges$fitShape(List<BigItemStack> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
        return CrafterShape.fit(level, pos, original);
    }
}
