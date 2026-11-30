package net.liukrast.eg.content.logistics.board;

import net.liukrast.eg.registry.EGPanelConnections;
import com.google.common.collect.ImmutableList;
import com.simibubi.create.content.logistics.factoryBoard.*;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.utility.CreateLang;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.data.Pair;
import net.liukrast.deployer.lib.blockEntity.behaviour.advancedValueSettings.AdvancedValueSettingsBehaviour;
import net.liukrast.deployer.lib.blockEntity.behaviour.advancedValueSettings.RowData;
import net.liukrast.deployer.lib.logistics.board.NumericalScrollPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.PanelType;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnectionBuilder;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.liukrast.eg.registry.EGItems;
import net.liukrast.eg.registry.EGPartialModels;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;
import java.util.function.Function;

public class CounterPanelBehaviour extends NumericalScrollPanelBehaviour implements AdvancedValueSettingsBehaviour {
    private boolean resetActive;
    private boolean inputPowered;

    public CounterPanelBehaviour(PanelType<?> type, FactoryPanelBlockEntity be, FactoryPanelBlock.PanelSlot slot) {
        super(Component.translatable("create.logistics.counter_threshold"), type, be, slot);
        between(0, Integer.MAX_VALUE);
    }

    @Override
    public void addConnections(PanelConnectionBuilder builder) {
        builder.registerOutput(DeployerPanelConnections.REDSTONE, this::limitReached);
        builder.registerOutput(DeployerPanelConnections.NUMBERS, () -> (float)count);
        builder.registerInput(DeployerPanelConnections.REDSTONE);
        builder.registerInput(EGPanelConnections.RESET);
        builder.registerOutput(DeployerPanelConnections.STRING.get(), () -> getDisplayLinkComponent(false).getString());
    }

    @Override
    public String formatValue() {
        if(value == 0) return formatter.apply(count);
        return formatter.apply(count) + "/" + formatter.apply(value);
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        ImmutableList<Component> rows = ImmutableList.of(
                Component.literal(""),
                Component.literal(""),
                Component.literal(""),
                Component.literal("")
        );
        ValueSettingsFormatter formatter = new ValueSettingsFormatter(this::formatSettings);
        return new ValueSettingsBoard(label, 256, 32, rows, formatter);
    }

    @Override
    public List<RowData> getRowData() {
        return List.of(new RowData(Component.translatable("extra_gauges.counter_panel.threshold"), 0, Integer.MAX_VALUE));
    }

    @Override
    public MutableComponent formatSettings(ValueSettings settings) {
        return CreateLang.number(settings.row()*256 + settings.value()).component();
    }

    @Override
    public Function<ValueSettings, Pair<Integer, String>> getFormatter() {
        return vs -> Pair.of(0, Integer.toString(vs.row()*256 + vs.value()));
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlHeld) {
        int value = valueSetting.value();
        if (!valueSetting.equals(getValueSettings()))
            playFeedbackSound(this);
        setValue(valueSetting.row()*256 + value);
    }

    @Override
    public void setValueSettings(Player player, int row, double value, boolean b) {
        var valueSettings = getValueSettings();
        if (valueSettings.row() != row || valueSettings.value() != value)
            playFeedbackSound(this);
        setValue(row * 256 + (int)value);
    }

    @Override
    public void easyWrite(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        super.easyWrite(nbt, registries, clientPacket);
        nbt.putInt("Count", count);
        nbt.putBoolean("Reset", resetActive);
        nbt.putBoolean("InputPowered", inputPowered);
    }

    @Override
    public void easyRead(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        super.easyRead(nbt, registries, clientPacket);
        count = nbt.getInt("Count");
        resetActive = nbt.getBoolean("Reset");
        inputPowered = nbt.contains("InputPowered") ? nbt.getBoolean("InputPowered") : !nbt.getBoolean("RedstonePowered");
    }

    @Override
    public Item getItem() {
        return EGItems.COUNTER_GAUGE.asItem();
    }

    @Override
    public BulbState getBulbState() {
        return resetActive ? BulbState.RED : limitReached() ? BulbState.GREEN : BulbState.DISABLED;
    }

    @Override
    public boolean isBulbLit() {
        return getBulbState() != BulbState.DISABLED;
    }

    private boolean limitReached() {
        return value != 0 && count >= value;
    }

    @Override
    public PartialModel getModel(FactoryPanelBlock.PanelState panelState, FactoryPanelBlock.PanelType panelType) {
        return EGPartialModels.COUNTER_PANEL;
    }

    @Override
    public void notifiedFromInput() {
        if(!active)
            return;
        List<Boolean> match = getAllValues(DeployerPanelConnections.REDSTONE.get());
        List<Boolean> resets = getAllValues(EGPanelConnections.RESET.get());
        if(match == null || resets == null) return;
        boolean reset = resets.stream().anyMatch(b -> b);
        boolean changed = reset != resetActive;
        resetActive = reset;
        if(reset && count != 0) {
            count = 0;
            changed = true;
        }
        boolean shouldPower = match.stream().anyMatch(b -> b);
        if(shouldPower != inputPowered) {
            inputPowered = shouldPower;
            if(shouldPower && !reset) {
                if (count >= value && value != 0) count = 0;
                else count++;
            }
            changed = true;
        }
        if(!changed) return;
        blockEntity.notifyUpdate();
        notifyOutputs();
    }

    @Override
    public MutableComponent getDisplayLinkComponent(boolean shortened) {
        if(shortened) return Component.literal(String.valueOf(count));
        return Component.literal(count + "/").append(value == 0
                ? Component.translatable("extra_gauges.counter_panel.no_limit")
                : Component.literal(String.valueOf(value)));
    }
}
