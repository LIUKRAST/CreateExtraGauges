package net.liukrast.eg.networking;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.liukrast.deployer.lib.logistics.board.PanelConfigurationPacket;
import net.liukrast.eg.content.logistics.board.pulse.PulseMode;
import net.liukrast.eg.content.logistics.board.pulse.PulsePanelBehaviour;
import net.liukrast.eg.registry.EGPackets;
import net.liukrast.eg.registry.EGPanels;
import net.minecraft.network.FriendlyByteBuf;
import net.liukrast.deployer.lib.network.codec.ByteBufCodecs;
import net.liukrast.deployer.lib.network.codec.StreamCodec;
import net.liukrast.deployer.lib.network.codec.StreamCodecs;
import net.minecraft.server.level.ServerPlayer;

public class PulsePanelUpdatePacket extends PanelConfigurationPacket<PulsePanelBehaviour> {
    public static final StreamCodec<FriendlyByteBuf, PulsePanelUpdatePacket> STREAM_CODEC = StreamCodec.composite(
            StreamCodecs.FACTORY_PANEL_POSITION, packet -> packet.position,
            ByteBufCodecs.VAR_INT, packet -> packet.mode,
            ByteBufCodecs.VAR_INT, packet -> packet.onTicks,
            ByteBufCodecs.VAR_INT, packet -> packet.offTicks,
            ByteBufCodecs.VAR_INT, packet -> packet.repeats,
            PulsePanelUpdatePacket::new
    );

    private final int mode;
    private final int onTicks;
    private final int offTicks;
    private final int repeats;

    public PulsePanelUpdatePacket(FactoryPanelPosition position, int mode, int onTicks, int offTicks, int repeats) {
        super(position, EGPanels.PULSE.get());
        this.mode = mode;
        this.onTicks = onTicks;
        this.offTicks = offTicks;
        this.repeats = repeats;
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return EGPackets.PULSE_PANEL_UPDATE;
    }

    @Override
    protected void applySettings(ServerPlayer player, PulsePanelBehaviour panel) {
        panel.configure(PulseMode.byId(mode), onTicks, offTicks, repeats);
    }
}
