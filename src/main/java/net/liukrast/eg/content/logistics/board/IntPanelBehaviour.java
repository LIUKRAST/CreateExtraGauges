package net.liukrast.eg.content.logistics.board;

import com.simibubi.create.content.logistics.factoryBoard.*;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.liukrast.deployer.lib.logistics.board.PanelType;
import net.liukrast.deployer.lib.logistics.board.ScrollOptionPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnectionBuilder;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.liukrast.eg.registry.EGItems;
import net.liukrast.eg.registry.EGPartialModels;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;

import com.simibubi.create.content.kinetics.speedController.SpeedControllerBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import net.liukrast.deployer.lib.logistics.board.connection.PanelInteractionBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class IntPanelBehaviour extends ScrollOptionPanelBehaviour<IntOperationMode> {
    public static final String KINETIC = "kinetic";

    public IntPanelBehaviour(PanelType<?> type, FactoryPanelBlockEntity be, FactoryPanelBlock.PanelSlot slot) {
        super(Component.translatable("create.logistics.int_operation"), type, be, slot, IntOperationMode.class);
    }

    /* IMPL */

    @Override
    public void addConnections(PanelConnectionBuilder builder) {
        builder.registerBoth(DeployerPanelConnections.NUMBERS, () -> (float)count);
        builder.registerInput(DeployerPanelConnections.REDSTONE);
        builder.registerOutput(DeployerPanelConnections.STRING.get(), () -> getDisplayLinkComponent(false).getString());
    }

    @Override
    public Item getItem() {
        return EGItems.INT_GAUGE.get();
    }

    @Override
    public PartialModel getModel(FactoryPanelBlock.PanelState panelState, FactoryPanelBlock.PanelType panelType) {
        return hasInteraction(KINETIC) ? EGPartialModels.INT_PANEL_KINETIC : EGPartialModels.INT_PANEL;
    }

    @Override
    public void addInteractions(PanelInteractionBuilder builder) {
        builder.registerEntity(KINETIC, be -> be instanceof SpeedControllerBlockEntity || be instanceof SequencedGearshiftBlockEntity);
    }

    @Override
    public void tick() {
        super.tick();
        if(getWorld().isClientSide() || !active || !hasInteraction(KINETIC)) return;
        if(getInteractionBlockEntity(KINETIC) instanceof SpeedControllerBlockEntity controller)
            controller.targetSpeed.setValue(count);
    }

    @Override
    public boolean hasValueBox() {
        return !hasInteraction(KINETIC);
    }

    @Override
    public void addHoverInformation(List<MutableComponent> tooltip) {
        if(!hasInteraction(KINETIC)) {
            super.addHoverInformation(tooltip);
            return;
        }
        BlockEntity attached = getInteractionBlockEntity(KINETIC);
        if(attached instanceof SpeedControllerBlockEntity)
            tooltip.add(Component.translatable("extra_gauges.integer_gauge.control_speed", count));
        else if(attached instanceof SequencedGearshiftBlockEntity)
            tooltip.add(Component.translatable("extra_gauges.integer_gauge.control_angle", count));
    }

    @Nullable
    public static Integer attachedValue(Level level, BlockPos pos) {
        for(Direction direction : Direction.values()) {
            if(!(level.getBlockEntity(pos.relative(direction)) instanceof FactoryPanelBlockEntity panels)) continue;
            if(FactoryPanelBlock.connectedDirection(panels.getBlockState()) != direction) continue;
            for(FactoryPanelBehaviour panel : panels.panels.values())
                if(panel instanceof IntPanelBehaviour integer && integer.isActive())
                    return integer.count;
        }
        return null;
    }

    /* DATA */
    @Override
    public void easyWrite(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        super.easyWrite(nbt, registries, clientPacket);
        nbt.putInt("Count", count);
        nbt.putBoolean("RedstonePowered", redstonePowered);
    }

    @Override
    public void easyRead(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        super.easyRead(nbt, registries, clientPacket);
        count = nbt.getInt("Count");
        redstonePowered = nbt.getBoolean("RedstonePowered");
    }

    /* UPDATE */

    @Override
    public void notifiedFromInput() {
        if(!active)
            return;
        List<Boolean> flagList = getAllValues(DeployerPanelConnections.REDSTONE.get());
        if(flagList == null) return;

        boolean flagged = flagList.stream().anyMatch(bl -> bl);

        int result;
        if(!flagged) {
            List<Float> countList = getAllValues(DeployerPanelConnections.NUMBERS.get());
            if(countList == null) return;
            result = get().process(countList.stream().map(f -> (int)(float)f));
        } else if(get() == IntOperationMode.MEMORY) {
            if(redstonePowered != flagged) {
                this.redstonePowered = flagged;
                blockEntity.notifyUpdate();
            }
            return;
        }
        else result = 0;

        //End logical mode
        if(result == count && flagged == redstonePowered)
            return;

        this.redstonePowered = flagged;
        count = result;
        blockEntity.notifyUpdate();
        notifyOutputs();
    }

    @Override
    public BulbState getBulbState() {
        return redstonePowered ? BulbState.RED : get() == IntOperationMode.MEMORY ? BulbState.GREEN : BulbState.DISABLED;
    }

    /* RENDER */

    /* DISPLAY LINK */
    @Override
    public MutableComponent getDisplayLinkComponent(boolean shortened) {
        String text = shortened ? formatNumber(count) : String.valueOf(count);
        return Component.literal(text);
    }

    private static String formatNumber(int number){
        boolean negative = number < 0;
        number = Math.abs(number);
        if (number >= 1000000) return (negative ? "-":"") + String.format("%.1fM", number / 1000000f);
        if (number >=1000) return (negative ? "-":"") + String.format("%.1fK", number / 1000f);
        return (negative ? "-":"") + number;
    }
}
