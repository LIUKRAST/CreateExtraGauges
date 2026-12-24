package net.liukrast.eg.registry;

import net.minecraft.core.registries.Registries;
import net.liukrast.eg.ExtraGauges;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import org.jetbrains.annotations.ApiStatus;

public class EGCreativeModeTabs {
    private EGCreativeModeTabs() {}

    private static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExtraGauges.CONSTANTS.getModId());

    static {
        REGISTER.register("main_tab", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.extra_gauges"))
                .icon(EGItems.LOGIC_GAUGE.get()::getDefaultInstance)
                .displayItems((pars, out) -> {
                    out.accept(EGItems.LOGIC_GAUGE.get());
                    out.accept(EGItems.INT_GAUGE.get());
                    out.accept(EGItems.COMPARATOR_GAUGE.get());
                    out.accept(EGItems.COUNTER_GAUGE.get());
                    out.accept(EGItems.PASSIVE_GAUGE.get());
                    out.accept(EGItems.STRING_GAUGE.get());
                    out.accept(EGItems.EXPRESSION_GAUGE.get());
                    out.accept(EGItems.FILTER_GAUGE.get());
                    out.accept(EGItems.DIAL_GAUGE.get());
                    out.accept(EGItems.NIXIE_GAUGE.get());
                    out.accept(EGItems.CORNER_GAUGE.get());
                    out.accept(EGItems.LED_GAUGE.get());
                    out.accept(EGItems.OVERFLOW_GAUGE.get());
                    out.accept(EGItems.PULSE_GAUGE.get());
                    out.accept(EGBlocks.INT_SELECTOR.get());
                    out.accept(EGBlocks.DISPLAY_COLLECTOR.get());
                    out.accept(EGBlocks.LINKED_LEVER.get());
                    out.accept(EGBlocks.LINKED_BUTTON.get());
                    out.accept(EGBlocks.LINKED_ANALOG_LEVER.get());
                    out.accept(EGBlocks.REDSTONE_PORT.get());
                    out.accept(EGBlocks.ROSE_QUARTZ_PORT.get());
                })
                .build());
    }

    @ApiStatus.Internal
    public static void register(IEventBus modEventBus) {
        REGISTER.register(modEventBus);
    }
}
