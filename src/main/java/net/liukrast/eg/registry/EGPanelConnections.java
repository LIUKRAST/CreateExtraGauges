package net.liukrast.eg.registry;

import net.liukrast.deployer.lib.logistics.board.connection.ConnectionLine;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnection;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.liukrast.deployer.lib.registry.DeployerRegistries;
import net.liukrast.eg.ExtraGauges;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.ApiStatus;

public class EGPanelConnections {
    private EGPanelConnections() {}
    private static final DeferredRegister<PanelConnection<?>> REGISTER = DeferredRegister.create(DeployerRegistries.PANEL_CONNECTION, ExtraGauges.CONSTANTS.getModId());

    public static final DeferredHolder<PanelConnection<?>, PanelConnection<Boolean>> RESET = REGISTER.register("reset", () -> new PanelConnection<Boolean>(on -> ConnectionLine.pack(on ? 0xD97757 : 0x6B3324))
            .readsFrom(DeployerPanelConnections.REDSTONE, on -> on));

    @ApiStatus.Internal
    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
