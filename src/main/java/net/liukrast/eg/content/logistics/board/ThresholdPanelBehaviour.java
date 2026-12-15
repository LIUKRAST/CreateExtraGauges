package net.liukrast.eg.content.logistics.board;

import net.liukrast.eg.content.logistics.board.range.RangeFormat;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.gui.ScreenOpener;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.PanelType;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnectionBuilder;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.liukrast.eg.content.logistics.board.range.RangePanel;
import net.liukrast.eg.content.logistics.board.range.RangePanelScreen;
import net.liukrast.eg.registry.EGItems;
import net.liukrast.eg.registry.EGPartialModels;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;

public class ThresholdPanelBehaviour extends AbstractPanelBehaviour implements RangePanel {
    private float min = 0;
    private float max = 15;
    private boolean inverted;
    private float input;
    private int output;

    public ThresholdPanelBehaviour(PanelType<?> type, FactoryPanelBlockEntity be, FactoryPanelBlock.PanelSlot slot) {
        super(type, be, slot);
    }

    @Override
    public void addConnections(PanelConnectionBuilder builder) {
        builder.registerInput(DeployerPanelConnections.NUMBERS);
        builder.registerOutput(DeployerPanelConnections.NUMBERS, () -> (float) output);
        builder.registerOutput(DeployerPanelConnections.REDSTONE, () -> output > 0);
        builder.registerOutput(DeployerPanelConnections.STRING.get(), () -> String.valueOf(output));
    }

    public static int translate(float value, float min, float max, boolean inverted) {
        int strength;
        if(max <= min) strength = value >= max ? 15 : 0;
        else strength = Math.round(Mth.clamp((value - min) / (max - min), 0, 1) * 15);
        return inverted ? 15 - strength : strength;
    }

    @Override
    public void notifiedFromInput() {
        if(!active) return;
        List<Float> values = getAllValues(DeployerPanelConnections.NUMBERS.get());
        if(values == null) return;
        float sum = 0;
        for(float value : values) sum += value;
        int result = translate(sum, min, max, inverted);
        boolean outputChanged = result != output;
        if(!outputChanged && sum == input) return;
        input = sum;
        output = result;
        blockEntity.notifyUpdate();
        if(outputChanged) notifyOutputs();
    }

    @Override
    public float getLower() {
        return min;
    }

    @Override
    public float getUpper() {
        return max;
    }

    @Override
    public boolean isInverted() {
        return inverted;
    }

    @Override
    public boolean canInvert() {
        return true;
    }

    @Override
    public void setRange(float lower, float upper, boolean inverted, String text) {
        min = lower;
        max = upper;
        this.inverted = inverted;
        blockEntity.notifyUpdate();
        int result = translate(input, min, max, inverted);
        if(result == output) return;
        output = result;
        notifyOutputs();
    }

    @Override
    public Component getLowerLabel(boolean inverted) {
        return Component.translatable("extra_gauges.gui.threshold_panel.up_to", inverted ? 15 : 0);
    }

    @Override
    public Component getLowerHint(boolean inverted) {
        return Component.translatable("extra_gauges.gui.threshold_panel.between");
    }

    @Override
    public Component getUpperLabel(boolean inverted) {
        return Component.translatable("extra_gauges.gui.threshold_panel.from", inverted ? 0 : 15);
    }

    @Override
    public Component getUpperHint(boolean inverted) {
        return Component.translatable("extra_gauges.gui.threshold_panel.between");
    }

    @Override
    public Component getRangeStatus() {
        return Component.translatable("extra_gauges.gui.threshold_panel.status", RangeFormat.format(input), output);
    }

    @Override
    public BulbState getBulbState() {
        return output > 0 ? BulbState.GREEN : BulbState.DISABLED;
    }

    @Override
    public boolean isBulbLit() {
        return output > 0;
    }

    @Override
    public MutableComponent getDisplayLinkComponent(boolean shortVersion) {
        return Component.literal(String.valueOf(output));
    }

    @Override
    public void easyWrite(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        easyWriteSafe(nbt, registries);
        nbt.putFloat("Input", input);
        nbt.putInt("Output", output);
    }

    @Override
    public void easyWriteSafe(CompoundTag nbt, HolderLookup.Provider registries) {
        nbt.putFloat("Min", min);
        nbt.putFloat("Max", max);
        nbt.putBoolean("Inverted", inverted);
    }

    @Override
    public void easyRead(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        min = nbt.getFloat("Min");
        max = nbt.contains("Max") ? nbt.getFloat("Max") : 15;
        inverted = nbt.getBoolean("Inverted");
        input = nbt.getFloat("Input");
        output = nbt.getInt("Output");
    }

    @Override
    public Item getItem() {
        return EGItems.THRESHOLD_GAUGE.get();
    }

    @Override
    public PartialModel getModel(FactoryPanelBlock.PanelState panelState, FactoryPanelBlock.PanelType panelType) {
        return EGPartialModels.THRESHOLD_PANEL;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void displayScreen(Player player) {
        if(player instanceof LocalPlayer)
            ScreenOpener.open(new RangePanelScreen<>(this));
    }
}
