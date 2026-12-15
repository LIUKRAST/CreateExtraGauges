package net.liukrast.eg.content.logistics.board.led;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.gui.ScreenOpener;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.PanelType;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnectionBuilder;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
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

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class LedPanelBehaviour extends AbstractPanelBehaviour {
    public static final int MAX_STATES = 8;
    public static final int[] DEFAULT_STATES = {0x000000, 0x33DD33, 0xFFAA00, 0xFF2222};

    private LedMode mode = LedMode.ON_OFF;
    private int onColor = 0x33DD33;
    private int offColor = 0x000000;
    private int[] states = DEFAULT_STATES.clone();
    private float input;
    private int color = offColor;

    public LedPanelBehaviour(PanelType<?> type, FactoryPanelBlockEntity be, FactoryPanelBlock.PanelSlot slot) {
        super(type, be, slot);
    }

    @Override
    public void addConnections(PanelConnectionBuilder builder) {
        builder.registerInput(DeployerPanelConnections.NUMBERS);
        builder.registerInput(DeployerPanelConnections.REDSTONE);
        builder.registerOutput(DeployerPanelConnections.STRING.get(), this::hex);
    }

    public LedMode getMode() {
        return mode;
    }

    public int getOnColor() {
        return onColor;
    }

    public int getOffColor() {
        return offColor;
    }

    public int[] getStates() {
        return states.clone();
    }

    public int getColor() {
        return color;
    }

    public String hex() {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    private int computeColor() {
        return switch (mode) {
            case ON_OFF -> input != 0 ? onColor : offColor;
            case STATES -> states.length == 0 ? 0 : states[Mth.clamp((int) Math.floor(input), 0, states.length - 1)];
            case RGB -> ((int) input) & 0xFFFFFF;
        };
    }

    @Override
    public void notifiedFromInput() {
        if(!active) return;
        List<Boolean> redstone = getAllValues(DeployerPanelConnections.REDSTONE.get());
        List<Float> numbers = getAllValues(DeployerPanelConnections.NUMBERS.get());
        if(redstone == null || numbers == null) return;
        float sum = 0;
        for(boolean powered : redstone) if(powered) sum++;
        for(float value : numbers) sum += value;
        input = sum;
        refresh();
    }

    private void refresh() {
        int result = computeColor() & 0xFFFFFF;
        if(result == color) return;
        color = result;
        blockEntity.notifyUpdate();
        notifyOutputs();
    }

    public void configure(LedMode mode, int onColor, int offColor, int[] states) {
        this.mode = mode;
        this.onColor = onColor & 0xFFFFFF;
        this.offColor = offColor & 0xFFFFFF;
        this.states = Arrays.stream(states).limit(MAX_STATES).map(c -> c & 0xFFFFFF).toArray();
        if(this.states.length == 0) this.states = new int[]{0};
        blockEntity.notifyUpdate();
        refresh();
    }

    @Override
    public MutableComponent getDisplayLinkComponent(boolean shortVersion) {
        return Component.literal(hex());
    }

    @Override
    public void easyWrite(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        easyWriteSafe(nbt, registries);
        nbt.putFloat("Input", input);
        nbt.putInt("Color", color);
    }

    @Override
    public void easyWriteSafe(CompoundTag nbt, HolderLookup.Provider registries) {
        nbt.putInt("Mode", mode.ordinal());
        nbt.putInt("OnColor", onColor);
        nbt.putInt("OffColor", offColor);
        nbt.putIntArray("States", states);
    }

    @Override
    public void easyRead(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        mode = LedMode.byId(nbt.getInt("Mode"));
        onColor = nbt.contains("OnColor") ? nbt.getInt("OnColor") : 0x33DD33;
        offColor = nbt.getInt("OffColor");
        states = nbt.contains("States") ? nbt.getIntArray("States") : DEFAULT_STATES.clone();
        if(states.length == 0) states = new int[]{0};
        input = nbt.getFloat("Input");
        color = nbt.getInt("Color");
    }

    @Override
    public Item getItem() {
        return EGItems.LED_GAUGE.get();
    }

    @Override
    public PartialModel getModel(FactoryPanelBlock.PanelState panelState, FactoryPanelBlock.PanelType panelType) {
        return EGPartialModels.LED_PANEL;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void displayScreen(Player player) {
        if(player instanceof LocalPlayer)
            ScreenOpener.open(new LedPanelScreen(this));
    }
}
