package net.liukrast.eg.registry;

import net.liukrast.eg.ExtraGauges;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.ApiStatus;

public class EGCreativeModeTabs {
    private EGCreativeModeTabs() {}

    private static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, ExtraGauges.CONSTANTS.getModId());

    static {
        REGISTER.register("main_tab", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.extra_gauges"))
                .icon(EGItems.LOGIC_GAUGE.get()::getDefaultInstance)
                .displayItems((pars, out) -> {
                    out.accept(EGItems.LOGIC_GAUGE);
                    out.accept(EGItems.INT_GAUGE);
                    out.accept(EGItems.COMPARATOR_GAUGE);
                    out.accept(EGItems.COUNTER_GAUGE);
                    out.accept(EGItems.PASSIVE_GAUGE);
                    out.accept(EGItems.STRING_GAUGE);
                    out.accept(EGItems.EXPRESSION_GAUGE);
                    out.accept(EGItems.FILTER_GAUGE);
                    out.accept(EGItems.DIAL_GAUGE);
                    out.accept(EGItems.NIXIE_GAUGE);
                    out.accept(EGItems.CORNER_GAUGE);
                    out.accept(EGItems.LED_GAUGE);
                    out.accept(EGItems.OVERFLOW_GAUGE);
                    out.accept(EGItems.PULSE_GAUGE);
                    out.accept(EGBlocks.INT_SELECTOR);
                    out.accept(EGBlocks.DISPLAY_COLLECTOR);
                    out.accept(EGBlocks.LINKED_LEVER);
                    out.accept(EGBlocks.LINKED_BUTTON);
                    out.accept(EGBlocks.LINKED_ANALOG_LEVER);
                    out.accept(EGBlocks.REDSTONE_PORT);
                    out.accept(EGBlocks.ROSE_QUARTZ_PORT);
                })
                .build());
    }

    @ApiStatus.Internal
    public static void register(IEventBus modEventBus) {
        REGISTER.register(modEventBus);
    }
}
