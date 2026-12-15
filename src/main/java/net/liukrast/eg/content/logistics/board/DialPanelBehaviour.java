package net.liukrast.eg.content.logistics.board;

import net.liukrast.eg.content.logistics.board.range.RangeFormat;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.LerpedFloat;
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

public class DialPanelBehaviour extends AbstractPanelBehaviour implements RangePanel {
    public final LerpedFloat needle = LerpedFloat.linear().startWithValue(0);
    private float min = 0;
    private float max = 100;
    private float value;

    public DialPanelBehaviour(PanelType<?> type, FactoryPanelBlockEntity be, FactoryPanelBlock.PanelSlot slot) {
        super(type, be, slot);
    }

    @Override
    public void addConnections(PanelConnectionBuilder builder) {
        builder.registerInput(DeployerPanelConnections.NUMBERS);
        builder.registerOutput(DeployerPanelConnections.STRING.get(), () -> RangeFormat.format(value));
    }

    public float getFraction() {
        if(max <= min) return value >= max ? 1 : 0;
        return Mth.clamp((value - min) / (max - min), 0, 1);
    }

    @Override
    public void tick() {
        super.tick();
        if(!getWorld().isClientSide()) return;
        needle.chase(getFraction(), 0.25, LerpedFloat.Chaser.EXP);
        needle.tickChaser();
    }

    @Override
    public void notifiedFromInput() {
        if(!active) return;
        List<Float> values = getAllValues(DeployerPanelConnections.NUMBERS.get());
        if(values == null) return;
        float sum = 0;
        for(float v : values) sum += v;
        if(sum == value) return;
        value = sum;
        blockEntity.notifyUpdate();
        notifyOutputs();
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
    public void setRange(float lower, float upper, boolean inverted, String text) {
        min = lower;
        max = upper;
        blockEntity.notifyUpdate();
    }

    @Override
    public Component getLowerLabel(boolean inverted) {
        return Component.translatable("extra_gauges.gui.dial_panel.min");
    }

    @Override
    public Component getLowerHint(boolean inverted) {
        return Component.translatable("extra_gauges.gui.dial_panel.min_hint");
    }

    @Override
    public Component getUpperLabel(boolean inverted) {
        return Component.translatable("extra_gauges.gui.dial_panel.max");
    }

    @Override
    public Component getUpperHint(boolean inverted) {
        return Component.translatable("extra_gauges.gui.dial_panel.max_hint");
    }

    @Override
    public Component getRangeStatus() {
        return Component.translatable("extra_gauges.gui.dial_panel.status", RangeFormat.format(value));
    }

    @Override
    public MutableComponent getDisplayLinkComponent(boolean shortVersion) {
        return Component.literal(RangeFormat.format(value));
    }

    @Override
    public void easyWrite(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        easyWriteSafe(nbt, registries);
        nbt.putFloat("Value", value);
    }

    @Override
    public void easyWriteSafe(CompoundTag nbt, HolderLookup.Provider registries) {
        nbt.putFloat("Min", min);
        nbt.putFloat("Max", max);
    }

    @Override
    public void easyRead(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        min = nbt.getFloat("Min");
        max = nbt.contains("Max") ? nbt.getFloat("Max") : 100;
        value = nbt.getFloat("Value");
    }

    @Override
    public Item getItem() {
        return EGItems.DIAL_GAUGE.get();
    }

    @Override
    public PartialModel getModel(FactoryPanelBlock.PanelState panelState, FactoryPanelBlock.PanelType panelType) {
        return EGPartialModels.DIAL_PANEL;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void displayScreen(Player player) {
        if(player instanceof LocalPlayer)
            ScreenOpener.open(new RangePanelScreen<>(this));
    }
}
