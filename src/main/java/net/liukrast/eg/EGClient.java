package net.liukrast.eg;

import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.createmod.ponder.foundation.PonderIndex;
import net.liukrast.deployer.lib.DeployerClient;
import net.liukrast.deployer.lib.helper.ClientRegisterHelpers;
import net.liukrast.deployer.lib.logistics.board.screen.OutputSlot;
import net.liukrast.eg.content.logistics.board.DisplayGaugeRenderer;
import net.liukrast.eg.content.logistics.board.PassivePanelBehaviour;
import net.liukrast.eg.content.logistics.board.ShowSourceIdOverlay;
import net.liukrast.eg.registry.EGBlockEntityTypes;
import net.liukrast.eg.registry.EGPanels;
import net.liukrast.eg.registry.EGPartialModels;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class EGClient {
    private EGClient() {}

    static void init(IEventBus bus) {
        EGPartialModels.init();
        bus.addListener(EGClient::fMLClientSetup);
        bus.addListener(EGBlockEntityTypes::registerRenderers);
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new BaseConfigScreen(parent, ExtraGauges.CONSTANTS.getModId())));
    }

    private static void fMLClientSetup(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new ExtraGaugesPonderPlugin());
        ClientRegisterHelpers.registerGaugeSlot(EGPanels.PASSIVE.get(), (a,b) -> new OutputSlot.Item<>(a,b, PassivePanelBehaviour::getFilter));
        ClientRegisterHelpers.registerPanelRenderer(DisplayGaugeRenderer::render);
        ClientRegisterHelpers.registerSpecialHovering(() -> DeployerClient.SELECTED_CONNECTION != null, new ShowSourceIdOverlay());
    }

}
