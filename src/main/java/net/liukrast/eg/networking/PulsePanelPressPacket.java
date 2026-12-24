package net.liukrast.eg.networking;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.liukrast.deployer.lib.logistics.board.PanelConfigurationPacket;
import net.liukrast.eg.content.logistics.board.pulse.PulsePanelBehaviour;
import net.liukrast.eg.registry.EGPackets;
import net.liukrast.eg.registry.EGPanels;
import net.minecraft.network.FriendlyByteBuf;
import net.liukrast.deployer.lib.network.codec.StreamCodec;
import net.liukrast.deployer.lib.network.codec.StreamCodecs;
import net.minecraft.server.level.ServerPlayer;

public class PulsePanelPressPacket extends PanelConfigurationPacket<PulsePanelBehaviour> {
    public static final StreamCodec<FriendlyByteBuf, PulsePanelPressPacket> STREAM_CODEC = StreamCodec.composite(
            StreamCodecs.FACTORY_PANEL_POSITION, packet -> packet.position,
            PulsePanelPressPacket::new
    );

    public PulsePanelPressPacket(FactoryPanelPosition position) {
        super(position, EGPanels.PULSE.get());
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return EGPackets.PULSE_PANEL_PRESS;
    }

    @Override
    protected void applySettings(ServerPlayer player, PulsePanelBehaviour panel) {
        panel.press();
    }
}
