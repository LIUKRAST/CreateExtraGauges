package net.liukrast.eg.compat.createfactorycontroller;

import io.github.nbcss.createfactorycontroller.content.component.VirtualComponentPosition;
import io.github.nbcss.createfactorycontroller.content.helper.ControllerAccessor;
import net.liukrast.eg.ExtraGauges;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.lwjgl.system.NonnullDefault;

@NonnullDefault
public record IntSelectorComponentPacket(BlockPos controller, int x, int y, int value) implements CustomPacketPayload {
    public static final Type<IntSelectorComponentPacket> TYPE = new Type<>(ExtraGauges.CONSTANTS.id("int_selector_component"));
    public static final StreamCodec<RegistryFriendlyByteBuf, IntSelectorComponentPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, IntSelectorComponentPacket::controller,
            ByteBufCodecs.INT, IntSelectorComponentPacket::x,
            ByteBufCodecs.INT, IntSelectorComponentPacket::y,
            ByteBufCodecs.INT, IntSelectorComponentPacket::value,
            IntSelectorComponentPacket::new
    );

    @Override
    public Type<IntSelectorComponentPacket> type() {
        return TYPE;
    }

    void handle(IPayloadContext context) {
        var blockEntity = ControllerAccessor.getBlockEntity(context.player(), controller);
        if (blockEntity != null && blockEntity.componentAt(new VirtualComponentPosition(x, y)) instanceof IntSelectorComponent selector)
            selector.setValue(value);
    }
}
