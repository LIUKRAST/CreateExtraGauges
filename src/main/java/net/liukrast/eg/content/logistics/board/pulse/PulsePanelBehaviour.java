package net.liukrast.eg.content.logistics.board.pulse;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.platform.CatnipServices;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.PanelType;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnectionBuilder;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.liukrast.eg.networking.PulsePanelPressPacket;
import net.liukrast.eg.registry.EGItems;
import net.liukrast.eg.registry.EGPanelConnections;
import net.liukrast.eg.registry.EGPartialModels;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.List;

public class PulsePanelBehaviour extends AbstractPanelBehaviour {
    public static final int MAX_TICKS = 72000;
    public static final int MAX_REPEATS = 999;
    private static final int MAX_PENDING = 64;

    private record Change(long time, boolean value) {}

    private PulseMode mode = PulseMode.PULSE;
    private int onTicks = 20;
    private int offTicks = 20;
    private int repeats = 1;

    private boolean output;
    private boolean powered;
    private boolean connected;
    private boolean resetActive;
    private int remaining;
    private long until;
    private final List<Change> pending = new ArrayList<>();

    public PulsePanelBehaviour(PanelType<?> type, FactoryPanelBlockEntity be, FactoryPanelBlock.PanelSlot slot) {
        super(type, be, slot);
    }

    @Override
    public void addConnections(PanelConnectionBuilder builder) {
        builder.registerInput(DeployerPanelConnections.REDSTONE);
        builder.registerInput(EGPanelConnections.RESET);
        builder.registerOutput(DeployerPanelConnections.REDSTONE, () -> output);
        builder.registerOutput(DeployerPanelConnections.STRING.get(), () -> getDisplayLinkComponent(false).getString());
    }

    public PulseMode getMode() {
        return mode;
    }

    public int getOnTicks() {
        return onTicks;
    }

    public int getOffTicks() {
        return offTicks;
    }

    public int getRepeats() {
        return repeats;
    }

    public boolean isOn() {
        return output;
    }

    public void configure(PulseMode mode, int onTicks, int offTicks, int repeats) {
        boolean keepOutput = mode == this.mode && (mode == PulseMode.LATCH || mode == PulseMode.LEVER);
        this.mode = mode;
        this.onTicks = Mth.clamp(onTicks, 1, MAX_TICKS);
        this.offTicks = Mth.clamp(offTicks, 1, MAX_TICKS);
        this.repeats = Mth.clamp(repeats, 1, MAX_REPEATS);
        if(!keepOutput) {
            stop();
            if(powered && !resetActive) followInput();
        }
        blockEntity.notifyUpdate();
    }

    @Override
    public void notifiedFromInput() {
        if(!active) return;
        List<Boolean> inputs = getAllValues(DeployerPanelConnections.REDSTONE.get());
        List<Boolean> resets = getAllValues(EGPanelConnections.RESET.get());
        if(inputs == null || resets == null) return;
        boolean signal = inputs.stream().anyMatch(b -> b);
        boolean reset = resets.stream().anyMatch(b -> b);
        boolean hasInputs = !inputs.isEmpty();
        if(signal == powered && reset == resetActive && hasInputs == connected) return;
        boolean edge = signal != powered;
        boolean released = resetActive && !reset;
        boolean started = reset && !resetActive;
        powered = signal;
        connected = hasInputs;
        resetActive = reset;
        blockEntity.notifyUpdate();
        if(started) stop();
        if(reset) return;
        if(edge || released && signal) {
            if(mode == PulseMode.DELAY) followInput();
            else if(edge && signal) trigger();
        }
    }

    private void followInput() {
        if(mode != PulseMode.DELAY) return;
        boolean last = pending.isEmpty() ? output : pending.getLast().value();
        if(last == powered) return;
        if(pending.size() >= MAX_PENDING) pending.removeLast();
        else pending.add(new Change(now() + onTicks, powered));
    }

    private void trigger() {
        switch (mode) {
            case PULSE, BUTTON -> {
                if(remaining > 0) return;
                remaining = mode == PulseMode.BUTTON ? 1 : repeats;
                until = now() + onTicks;
                setOutput(true);
            }
            case LATCH, LEVER -> setOutput(!output);
            default -> {}
        }
    }

    public void press() {
        if(!active || !mode.isInteractive() || resetActive) return;
        boolean before = output;
        trigger();
        if(before == output) return;
        SoundEvent sound = mode == PulseMode.LEVER ? SoundEvents.LEVER_CLICK : SoundEvents.STONE_BUTTON_CLICK_ON;
        getWorld().playSound(null, getPos(), sound, SoundSource.BLOCKS, 0.3f, output ? 0.6f : 0.5f);
    }

    private void stop() {
        remaining = 0;
        until = 0;
        pending.clear();
        setOutput(false);
    }

    private void setOutput(boolean value) {
        if(value == output) return;
        output = value;
        blockEntity.notifyUpdate();
        notifyOutputs();
    }

    private long now() {
        return getWorld().getGameTime();
    }

    @Override
    public void tick() {
        super.tick();
        if(!active || getWorld().isClientSide()) return;
        switch (mode) {
            case CLOCK -> tickClock();
            case PULSE, BUTTON -> tickPulses();
            case DELAY -> {
                while(!pending.isEmpty() && now() >= pending.getFirst().time())
                    setOutput(pending.removeFirst().value());
            }
            default -> {}
        }
    }

    private boolean isClockHeld() {
        return resetActive || connected && !powered;
    }

    private void tickClock() {
        if(!isClockHeld()) {
            if(until != 0 && now() < until) return;
            notifiedFromInput();
        }
        if(isClockHeld()) {
            if(output || until != 0) stop();
            return;
        }
        boolean next = until == 0 || !output;
        until = now() + (next ? onTicks : offTicks);
        setOutput(next);
    }

    private void tickPulses() {
        if(remaining == 0 || now() < until) return;
        if(output) {
            remaining--;
            until = now() + offTicks;
            setOutput(false);
        } else {
            until = now() + onTicks;
            setOutput(true);
        }
    }

    @Override
    public void onShortInteract(Player player, InteractionHand hand, Direction side, BlockHitResult hitResult, boolean client) {
        if(!mode.isInteractive() || player.isShiftKeyDown() || player.getItemInHand(hand).is(Tags.Items.TOOLS_WRENCH)) {
            super.onShortInteract(player, hand, side, hitResult, client);
            return;
        }
        if(client) CatnipServices.NETWORK.sendToServer(new PulsePanelPressPacket(getPanelPosition()));
    }

    @Override
    public boolean acceptsValueSettings() {
        return !mode.isInteractive() && super.acceptsValueSettings();
    }

    @Override
    public MutableComponent getTip() {
        return mode.isInteractive() ? Component.translatable("extra_gauges.pulse_panel.click_to_press") : super.getTip();
    }

    @Override
    public MutableComponent getDisplayLinkComponent(boolean shortVersion) {
        if(shortVersion) return Component.literal(output ? "✔" : "✖");
        return Component.literal(output ? "✔ True" : "✖ False");
    }

    @Override
    public BulbState getBulbState() {
        return resetActive ? BulbState.RED : output ? BulbState.GREEN : BulbState.DISABLED;
    }

    @Override
    public boolean isBulbLit() {
        return resetActive || output;
    }

    @Override
    public void easyWrite(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        easyWriteSafe(nbt, registries);
        nbt.putBoolean("Output", output);
        nbt.putBoolean("Powered", powered);
        nbt.putBoolean("Connected", connected);
        nbt.putBoolean("Reset", resetActive);
        if(clientPacket) return;
        nbt.putInt("Remaining", remaining);
        nbt.putLong("Until", until);
        nbt.putLongArray("Pending", pending.stream().mapToLong(c -> c.time() << 1 | (c.value() ? 1 : 0)).toArray());
    }

    @Override
    public void easyWriteSafe(CompoundTag nbt, HolderLookup.Provider registries) {
        nbt.putInt("Mode", mode.ordinal());
        nbt.putInt("OnTicks", onTicks);
        nbt.putInt("OffTicks", offTicks);
        nbt.putInt("Repeats", repeats);
    }

    @Override
    public void easyRead(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        mode = PulseMode.byId(nbt.getInt("Mode"));
        onTicks = nbt.contains("OnTicks") ? Mth.clamp(nbt.getInt("OnTicks"), 1, MAX_TICKS) : 20;
        offTicks = nbt.contains("OffTicks") ? Mth.clamp(nbt.getInt("OffTicks"), 1, MAX_TICKS) : 20;
        repeats = nbt.contains("Repeats") ? Mth.clamp(nbt.getInt("Repeats"), 1, MAX_REPEATS) : 1;
        output = nbt.getBoolean("Output");
        powered = nbt.getBoolean("Powered");
        connected = nbt.getBoolean("Connected");
        resetActive = nbt.getBoolean("Reset");
        if(clientPacket) return;
        remaining = nbt.getInt("Remaining");
        until = nbt.getLong("Until");
        pending.clear();
        for(long change : nbt.getLongArray("Pending")) pending.add(new Change(change >> 1, (change & 1) == 1));
    }

    @Override
    public Item getItem() {
        return EGItems.PULSE_GAUGE.get();
    }

    @Override
    public PartialModel getModel(FactoryPanelBlock.PanelState panelState, FactoryPanelBlock.PanelType panelType) {
        return EGPartialModels.PULSE_PANEL;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void displayScreen(Player player) {
        if(player instanceof LocalPlayer)
            ScreenOpener.open(new PulsePanelScreen(this));
    }
}
