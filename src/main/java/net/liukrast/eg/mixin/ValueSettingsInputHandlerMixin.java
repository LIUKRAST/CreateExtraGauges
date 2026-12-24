package net.liukrast.eg.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsInputHandler;
import com.simibubi.create.foundation.utility.AdventureUtil;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import net.liukrast.eg.content.logistics.board.pulse.PulsePanelBehaviour;
import net.liukrast.eg.content.logistics.link.LinkedControlBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ValueSettingsInputHandler.class, remap = false)
public class ValueSettingsInputHandlerMixin {
    @ModifyExpressionValue(
            method = "onBlockActivated",
            at = @At(value = "INVOKE", target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/ValueSettingsInputHandler;canInteract(Lnet/minecraft/world/entity/player/Player;)Z")
    )
    private static boolean canInteract(
            boolean original,
            @Local(name = "world") Level level,
            @Local(name = "pos") BlockPos pos,
            @Local(name = "player") Player player,
            @Local(argsOnly = true) PlayerInteractEvent.RightClickBlock event
    ) {
        Block block = level.getBlockState(pos).getBlock();
        return block instanceof LinkedControlBlock || extra_gauges$opensPulseMenu(level, pos, player, event)
                ? player != null && !player.isSpectator() && !AdventureUtil.isAdventure(player)
                : original;
    }

    @Unique
    private static boolean extra_gauges$opensPulseMenu(Level level, BlockPos pos, Player player, PlayerInteractEvent.RightClickBlock event) {
        if(player == null || !player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) return false;
        if(event.getHitVec() == null || !(level.getBlockEntity(pos) instanceof FactoryPanelBlockEntity be)) return false;
        FactoryPanelBlock.PanelSlot slot = FactoryPanelBlock.getTargetedSlot(pos, be.getBlockState(), event.getHitVec().getLocation());
        return be.panels.get(slot) instanceof PulsePanelBehaviour panel && panel.isActive() && panel.getMode().isInteractive();
    }
}
