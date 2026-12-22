package net.liukrast.eg.compat.createfactorycontroller;

import io.github.nbcss.createfactorycontroller.api.RegisterControllerResourcesEvent;
import net.liukrast.compat.Compat;
import net.liukrast.eg.ExtraGauges;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Compat("createfactorycontroller")
public class FactoryControllerCompat {
    public FactoryControllerCompat(IEventBus modEventBus) {
        modEventBus.addListener(RegisterControllerResourcesEvent.class, event ->
                event.registerComponentType(IntSelectorComponent.TYPE));
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event ->
                event.registrar(String.valueOf(ExtraGauges.CONSTANTS.getProtocol()))
                        .playToServer(IntSelectorComponentPacket.TYPE, IntSelectorComponentPacket.STREAM_CODEC, IntSelectorComponentPacket::handle));
    }
}
