package net.liukrast.eg.networking;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.liukrast.deployer.lib.network.BlockEntityConfigurationPacket;
import net.liukrast.eg.content.logistics.board.range.RangePanel;
import net.liukrast.eg.registry.EGPackets;
import net.minecraft.network.FriendlyByteBuf;
import net.liukrast.deployer.lib.network.codec.ByteBufCodecs;
import net.liukrast.deployer.lib.network.codec.StreamCodec;
import net.liukrast.deployer.lib.network.codec.StreamCodecs;
import net.minecraft.server.level.ServerPlayer;

public class RangePanelUpdatePacket extends BlockEntityConfigurationPacket<FactoryPanelBlockEntity> {
    public static final StreamCodec<FriendlyByteBuf, RangePanelUpdatePacket> STREAM_CODEC = StreamCodec.composite(
            StreamCodecs.FACTORY_PANEL_POSITION, packet -> packet.position,
            ByteBufCodecs.FLOAT, packet -> packet.lower,
            ByteBufCodecs.FLOAT, packet -> packet.upper,
            ByteBufCodecs.BOOL, packet -> packet.inverted,
            ByteBufCodecs.stringUtf8(256), packet -> packet.text,
            RangePanelUpdatePacket::new
    );

    private final FactoryPanelPosition position;
    private final float lower;
    private final float upper;
    private final boolean inverted;
    private final String text;

    public RangePanelUpdatePacket(FactoryPanelPosition position, float lower, float upper, boolean inverted, String text) {
        super(position.pos());
        this.position = position;
        this.lower = lower;
        this.upper = upper;
        this.inverted = inverted;
        this.text = text;
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return EGPackets.RANGE_PANEL_UPDATE;
    }

    @Override
    protected void applySettings(ServerPlayer player, FactoryPanelBlockEntity be) {
        FactoryPanelBehaviour behaviour = be.panels.get(position.slot());
        if(!(behaviour instanceof RangePanel panel)) return;
        if(!Float.isFinite(lower) || !Float.isFinite(upper)) return;
        panel.setRange(Math.min(lower, upper), Math.max(lower, upper), inverted, text);
    }
}
