package net.liukrast.eg.content.logistics.link;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSupportBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.animation.LerpedFloat;
import net.liukrast.deployer.lib.logistics.board.connection.AbstractPanelSupportBehaviour;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnectionBuilder;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.liukrast.eg.registry.EGBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class LinkedAnalogLeverBlockEntity extends LinkedControlBlockEntity implements IHaveGoggleInformation {
    private static final int SETTLE_TICKS = 15;

    private int state;
    private int lastChange;
    private final LerpedFloat clientState = LerpedFloat.linear();

    public LinkedAnalogLeverBlockEntity(BlockPos pos, BlockState state) {
        super(EGBlockEntityTypes.LINKED_ANALOG_LEVER.get(), pos, state);
    }

    @Override
    protected FactoryPanelSupportBehaviour createPanelSupport() {
        return new AbstractPanelSupportBehaviour(this, () -> true, () -> {}) {
            @Override
            public void addConnections(PanelConnectionBuilder builder) {
                builder.registerOutput(DeployerPanelConnections.NUMBERS.get(), () -> (float) transmittedSignal);
                builder.registerOutput(DeployerPanelConnections.REDSTONE.get(), () -> transmittedSignal > 0);
            }
        };
    }

    public int getState() {
        return state;
    }

    public float getClientState(float partialTicks) {
        return clientState.getValue(partialTicks);
    }

    public boolean changeState(boolean back) {
        int previous = state;
        state = Mth.clamp(state + (back ? -1 : 1), 0, 15);
        if(previous == state) return false;
        lastChange = SETTLE_TICKS;
        sendData();
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if(level == null) return;
        if(level.isClientSide()) {
            clientState.tickChaser();
            return;
        }
        if(lastChange == 0 || --lastChange > 0) return;
        if(state == transmittedSignal) return;
        transmittedSignal = state;
        boolean powered = state > 0;
        if(getBlockState().getValue(LinkedControlBlock.POWERED) != powered)
            level.setBlock(worldPosition, getBlockState().setValue(LinkedControlBlock.POWERED, powered), 3);
        transmit(state);
        notifyUpdate();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("State", state);
        tag.putInt("ChangeTimer", lastChange);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        state = tag.getInt("State");
        lastChange = tag.getInt("ChangeTimer");
        clientState.chase(state, 0.2f, LerpedFloat.Chaser.EXP);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.translate("tooltip.analogStrength", state).forGoggles(tooltip);
        return true;
    }
}
