package net.liukrast.eg.registry;

import net.liukrast.deployer.lib.logistics.board.connection.ConnectionLine;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnection;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.liukrast.deployer.lib.registry.DeployerRegistries;
import net.liukrast.eg.ExtraGauges;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import org.jetbrains.annotations.ApiStatus;

public class EGPanelConnections {
    private EGPanelConnections() {}
    private static final DeferredRegister<PanelConnection<?>> REGISTER = DeferredRegister.create(DeployerRegistries.PANEL_CONNECTION_KEY, ExtraGauges.CONSTANTS.getModId());

    public static final RegistryObject<PanelConnection<Boolean>> RESET = REGISTER.register("reset", () -> new PanelConnection<Boolean>(on -> ConnectionLine.pack(on ? 0xE5602F : 0x6E2812))
            .readsFrom(DeployerPanelConnections.REDSTONE, on -> on));

    @ApiStatus.Internal
    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
