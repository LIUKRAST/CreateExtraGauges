package net.liukrast.eg.networking;

import net.liukrast.deployer.lib.network.codec.StreamCodecs;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.liukrast.deployer.lib.logistics.board.PanelConfigurationPacket;
import net.liukrast.eg.content.logistics.board.FilterPanelBehaviour;
import net.liukrast.eg.registry.EGPackets;
import net.liukrast.eg.registry.EGPanels;
import net.minecraft.network.FriendlyByteBuf;
import net.liukrast.deployer.lib.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public class FilterPanelEjectPacket extends PanelConfigurationPacket<FilterPanelBehaviour> {
    public static final StreamCodec<FriendlyByteBuf, FilterPanelEjectPacket> STREAM_CODEC = StreamCodec.composite(
            StreamCodecs.FACTORY_PANEL_POSITION, packet -> packet.position,
            FilterPanelEjectPacket::new
    );

    public FilterPanelEjectPacket(FactoryPanelPosition position) {
        super(position, EGPanels.FILTER.get());
    }

    @Override
    protected void applySettings(ServerPlayer serverPlayer, FilterPanelBehaviour panel) {
        panel.eject();
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return EGPackets.FILTER_PANEL_UPDATE;
    }
}
