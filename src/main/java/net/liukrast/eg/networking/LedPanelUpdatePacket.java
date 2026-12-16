package net.liukrast.eg.networking;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.liukrast.deployer.lib.logistics.board.PanelConfigurationPacket;
import net.liukrast.eg.content.logistics.board.led.LedMode;
import net.liukrast.eg.content.logistics.board.led.LedPanelBehaviour;
import net.liukrast.eg.registry.EGPackets;
import net.liukrast.eg.registry.EGPanels;
import net.minecraft.network.FriendlyByteBuf;
import net.liukrast.deployer.lib.network.codec.ByteBufCodecs;
import net.liukrast.deployer.lib.network.codec.StreamCodec;
import net.liukrast.deployer.lib.network.codec.StreamCodecs;
import net.minecraft.server.level.ServerPlayer;

public class LedPanelUpdatePacket extends PanelConfigurationPacket<LedPanelBehaviour> {
    public static final StreamCodec<FriendlyByteBuf, LedPanelUpdatePacket> STREAM_CODEC = StreamCodec.composite(
            StreamCodecs.FACTORY_PANEL_POSITION, packet -> packet.position,
            ByteBufCodecs.VAR_INT, packet -> packet.mode,
            ByteBufCodecs.INT, packet -> packet.onColor,
            ByteBufCodecs.INT, packet -> packet.offColor,
            ComparatorAdvancedSetupPacket.INT_ARRAY_CODEC, packet -> packet.states,
            LedPanelUpdatePacket::new
    );

    private final int mode;
    private final int onColor;
    private final int offColor;
    private final int[] states;

    public LedPanelUpdatePacket(FactoryPanelPosition position, int mode, int onColor, int offColor, int[] states) {
        super(position, EGPanels.LED.get());
        this.mode = mode;
        this.onColor = onColor;
        this.offColor = offColor;
        this.states = states;
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return EGPackets.LED_PANEL_UPDATE;
    }

    @Override
    protected void applySettings(ServerPlayer player, LedPanelBehaviour panel) {
        panel.configure(LedMode.byId(mode), onColor, offColor, states);
    }
}
