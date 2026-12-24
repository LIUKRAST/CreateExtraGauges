package net.liukrast.eg.registry;

import net.liukrast.eg.content.logistics.board.corner.CornerPanelBehaviour;
import net.liukrast.eg.content.logistics.board.nixie.NixiePanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.PanelType;
import net.liukrast.deployer.lib.registry.DeployerRegistries;
import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.content.logistics.board.*;
import net.liukrast.eg.content.logistics.board.comparator.ComparatorPanelBehaviour;
import net.liukrast.eg.content.logistics.board.led.LedPanelBehaviour;
import net.liukrast.eg.content.logistics.board.pulse.PulsePanelBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.ApiStatus;

public class EGPanels {
    private EGPanels() {}
    private static final DeferredRegister<PanelType<?>> REGISTER = DeferredRegister.create(DeployerRegistries.PANEL, ExtraGauges.CONSTANTS.getModId());

    public static final DeferredHolder<PanelType<?>, PanelType<LogicPanelBehaviour>> LOGIC = REGISTER.register("logic", () -> new PanelType<>(LogicPanelBehaviour::new, LogicPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<IntPanelBehaviour>> INT = REGISTER.register("integer", () -> new PanelType<>(IntPanelBehaviour::new, IntPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<ComparatorPanelBehaviour>> COMPARATOR = REGISTER.register("comparator", () -> new PanelType<>(ComparatorPanelBehaviour::new, ComparatorPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<CounterPanelBehaviour>> COUNTER = REGISTER.register("counter", () -> new PanelType<>(CounterPanelBehaviour::new, CounterPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<PassivePanelBehaviour>> PASSIVE = REGISTER.register("passive", () -> new PanelType<>(PassivePanelBehaviour::new, PassivePanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<StringPanelBehaviour>> STRING = REGISTER.register("string", () -> new PanelType<>(StringPanelBehaviour::new, StringPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<ExpressionPanelBehaviour>> EXPRESSION = REGISTER.register("expression", () -> new PanelType<>(ExpressionPanelBehaviour::new, ExpressionPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<FilterPanelBehaviour>> FILTER = REGISTER.register("filter", () -> new PanelType<>(FilterPanelBehaviour::new, FilterPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<CornerPanelBehaviour>> CORNER = REGISTER.register("corner", () -> new PanelType<>(CornerPanelBehaviour::new, CornerPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<NixiePanelBehaviour>> NIXIE = REGISTER.register("nixie", () -> new PanelType<>(NixiePanelBehaviour::new, NixiePanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<DialPanelBehaviour>> DIAL = REGISTER.register("dial", () -> new PanelType<>(DialPanelBehaviour::new, DialPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<LedPanelBehaviour>> LED = REGISTER.register("led", () -> new PanelType<>(LedPanelBehaviour::new, LedPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<OverflowPanelBehaviour>> OVERFLOW = REGISTER.register("overflow", () -> new PanelType<>(OverflowPanelBehaviour::new, OverflowPanelBehaviour.class));
    public static final DeferredHolder<PanelType<?>, PanelType<PulsePanelBehaviour>> PULSE = REGISTER.register("pulse", () -> new PanelType<>(PulsePanelBehaviour::new, PulsePanelBehaviour.class));

    @ApiStatus.Internal
    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
