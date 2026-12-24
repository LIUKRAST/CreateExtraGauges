package net.liukrast.eg.registry;

import net.liukrast.deployer.lib.network.BasePacketPayload;
import net.liukrast.deployer.lib.network.PacketRegistry;
import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.networking.*;
import net.minecraft.network.FriendlyByteBuf;
import net.liukrast.deployer.lib.network.codec.StreamCodec;

import java.util.Locale;

public enum EGPackets implements BasePacketPayload.PacketTypeProvider {
    FACTORY_PANEL_CHANGE_SIZE(FactoryPanelChangeSizePacket.class, FactoryPanelChangeSizePacket.STREAM_CODEC),
    STRING_PANEL_UPDATE(StringPanelUpdatePacket.class, StringPanelUpdatePacket.STREAM_CODEC),
    EXPRESSION_PANEL_UPDATE(ExpressionPanelUpdatePacket.class, ExpressionPanelUpdatePacket.STREAM_CODEC),
    FILTER_PANEL_UPDATE(FilterPanelEjectPacket.class, FilterPanelEjectPacket.STREAM_CODEC),
    COMPARATOR_ADVANCED_SETUP(ComparatorAdvancedSetupPacket.class, ComparatorAdvancedSetupPacket.STREAM_CODEC),
    RANGE_PANEL_UPDATE(RangePanelUpdatePacket.class, RangePanelUpdatePacket.STREAM_CODEC),
    LED_PANEL_UPDATE(LedPanelUpdatePacket.class, LedPanelUpdatePacket.STREAM_CODEC),
    PULSE_PANEL_UPDATE(PulsePanelUpdatePacket.class, PulsePanelUpdatePacket.STREAM_CODEC),
    PULSE_PANEL_PRESS(PulsePanelPressPacket.class, PulsePanelPressPacket.STREAM_CODEC);

    private final PacketRegistry.PacketType<?> type;

    <T extends BasePacketPayload> EGPackets(Class<T> clazz, StreamCodec<? super FriendlyByteBuf, T> codec) {
        String name = this.name().toLowerCase(Locale.ROOT);
        this.type = new PacketRegistry.PacketType<>(ExtraGauges.CONSTANTS.id(name), clazz, codec);
    }

    @Override
    public PacketRegistry.PacketType<?> getType() {
        return this.type;
    }

    public static void register() {
        PacketRegistry packetRegistry = new PacketRegistry(ExtraGauges.CONSTANTS.getModId(), ExtraGauges.CONSTANTS.getProtocol());
        for (EGPackets packet : EGPackets.values()) {
            packetRegistry.registerPacket(packet.type);
        }
        packetRegistry.registerAllPackets();
    }


}
