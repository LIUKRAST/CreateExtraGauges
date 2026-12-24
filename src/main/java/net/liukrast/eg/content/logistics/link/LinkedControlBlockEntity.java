package net.liukrast.eg.content.logistics.link;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSupportBehaviour;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.liukrast.eg.registry.EGBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

public class LinkedControlBlockEntity extends SmartBlockEntity {
    public int transmittedSignal;
    private LinkBehaviour link;

    public FactoryPanelSupportBehaviour panelSupport;

    public LinkedControlBlockEntity(BlockPos pos, BlockState state) {
        this(EGBlockEntityTypes.LINKED_CONTROL.get(), pos, state);
    }

    protected LinkedControlBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(panelSupport = createPanelSupport());
        behaviours.add(link = createLink());
    }

    protected FactoryPanelSupportBehaviour createPanelSupport() {
        return new FactoryPanelSupportBehaviour(
                this,
                () -> true,
                () -> transmittedSignal > 0,
                () -> {}
        );
    }

    protected LinkBehaviour createLink() {
        Pair<ValueBoxTransform, ValueBoxTransform> slots =
                ValueBoxTransform.Dual.makeSlots(LinkedControlFrequencySlot::new); //TODO: REPLACE WITH FREQUENCY SLOTS POSITION
        return LinkBehaviour.transmitter(this, slots, () -> transmittedSignal);
    }

    public void transmit(int strength) {
        transmittedSignal = strength;
        link.notifySignalChange();
        panelSupport.notifyPanels();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        tag.putInt("Signal", transmittedSignal);
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        transmittedSignal = tag.getInt("Signal");
    }

    @Override
    public void remove() {
        super.remove();
        panelSupport.notifyPanels();
    }
}
