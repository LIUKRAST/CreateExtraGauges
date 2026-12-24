package net.liukrast.eg.content.logistics.link;

import net.liukrast.eg.registry.EGBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.system.NonnullDefault;
import org.jetbrains.annotations.Nullable;

@NonnullDefault
public class LinkedAnalogLeverBlock extends LinkedControlBlock {
    public LinkedAnalogLeverBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void use(BlockState state, Level level, BlockPos pos, @Nullable Player player) {
        if(level.isClientSide()) return;
        if(!(level.getBlockEntity(pos) instanceof LinkedAnalogLeverBlockEntity be)) return;
        if(!be.changeState(player != null && player.isShiftKeyDown())) return;
        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.2F, .25f + (be.getState() + 5) / 15f * .5f);
    }

    @Override
    protected int getPower(BlockState state, LinkedControlBlockEntity be) {
        return be.transmittedSignal;
    }

    @Override
    public BlockEntityType<? extends LinkedControlBlockEntity> getBlockEntityType() {
        return EGBlockEntityTypes.LINKED_ANALOG_LEVER.get();
    }
}
