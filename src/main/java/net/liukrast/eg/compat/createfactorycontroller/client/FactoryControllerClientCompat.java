package net.liukrast.eg.compat.createfactorycontroller.client;

import io.github.nbcss.createfactorycontroller.content.gui.widget.ComponentWidgetRegistry;
import net.liukrast.compat.Compat;
import net.liukrast.eg.compat.createfactorycontroller.IntSelectorComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Compat(value = "createfactorycontroller", dist = Dist.CLIENT)
public class FactoryControllerClientCompat {
    public FactoryControllerClientCompat(IEventBus modEventBus) {
        modEventBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(() ->
                ComponentWidgetRegistry.register(IntSelectorComponent.class, IntSelectorWidget::new)));
    }
}
