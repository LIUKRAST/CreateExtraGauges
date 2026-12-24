package net.liukrast.eg;

import net.minecraft.core.registries.Registries;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.liukrast.deployer.lib.helper.ponder.SmartPonderRegistrationHelper;
import net.liukrast.eg.content.ponder.scenes.highLogistics.*;
import net.liukrast.eg.registry.EGBlocks;
import net.liukrast.eg.registry.EGItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.lwjgl.system.NonnullDefault;

@NonnullDefault
public class ExtraGaugesPonderPlugin implements PonderPlugin {
    @Override
    public String getModId() {
        return ExtraGauges.CONSTANTS.getModId();
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        SmartPonderRegistrationHelper<Item> HELPER = SmartPonderRegistrationHelper.of(helper.withKeyFunction(BuiltInRegistries.ITEM::getKey));

        HELPER.forComponents(EGItems.LOGIC_GAUGE.get())
                .addPonder(new LogicGaugePonder());
        HELPER.forComponents(EGItems.INT_GAUGE.get())
                .addPonder(new IntGaugePonder())
                .addPonder(new IntGaugeMemoryPonder())
                .addPonder(new IntGaugeSpeedControllerPonder())
                .addPonder(new IntGaugeSequencedGearshiftPonder());
        HELPER.forComponents(EGItems.COMPARATOR_GAUGE.get())
                .addPonder(new ComparatorGaugePonder());
        HELPER.forComponents(EGItems.COUNTER_GAUGE.get())
                .addPonder(new CounterGaugePonder());
        HELPER.forComponents(EGItems.STRING_GAUGE.get())
                .addPonder(new StringGaugePonder())
                .addPonder(new StringGaugeRewritePonder());
        HELPER.forComponents(EGItems.EXPRESSION_GAUGE.get())
                .addPonder(new ExpressionGaugePonder());
        HELPER.forComponents(EGItems.FILTER_GAUGE.get())
                .addPonder(new FilterGaugePonder());
        HELPER.forComponents(EGBlocks.DISPLAY_COLLECTOR.get().asItem())
                .addPonder(new DisplayCollectorPonder());
        HELPER.forComponents(EGItems.DIAL_GAUGE.get())
                .addPonder(new DialGaugePonder());
        HELPER.forComponents(EGItems.LED_GAUGE.get())
                .addPonder(new LedGaugePonder());
        HELPER.forComponents(EGItems.OVERFLOW_GAUGE.get())
                .addPonder(new OverflowGaugePonder());
        HELPER.forComponents(EGItems.PULSE_GAUGE.get())
                .addPonder(new PulseGaugePonder());
        HELPER.forComponents(EGItems.NIXIE_GAUGE.get())
                .addPonder(new NixieGaugePonder());
        HELPER.forComponents(EGItems.CORNER_GAUGE.get())
                .addPonder(new CornerGaugePonder());
        var ext = new ExpandedCraftingPonder();
        HELPER.forComponents(EGItems.PASSIVE_GAUGE.get())
                .addPonder(new PassiveGaugePonder())
                .addPonder(ext);
        HELPER.forComponents(AllBlocks.FACTORY_GAUGE.get().asItem())
                .addPonder(ext);
        HELPER.forComponents(AllBlocks.ROTATION_SPEED_CONTROLLER.asItem())
                .addPonder(new IntGaugeSpeedControllerPonder());
        HELPER.forComponents(AllBlocks.SEQUENCED_GEARSHIFT.asItem())
                .addPonder(new IntGaugeSequencedGearshiftPonder());
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        var HELPER = helper.withKeyFunction(BuiltInRegistries.ITEM::getKey);

        HELPER.addToTag(AllCreatePonderTags.HIGH_LOGISTICS)
                .add(EGItems.LOGIC_GAUGE.get())
                .add(EGItems.INT_GAUGE.get())
                .add(EGItems.COMPARATOR_GAUGE.get())
                .add(EGItems.COUNTER_GAUGE.get())
                .add(EGItems.PASSIVE_GAUGE.get())
                .add(EGItems.EXPRESSION_GAUGE.get())
                .add(EGItems.STRING_GAUGE.get())
                .add(EGItems.FILTER_GAUGE.get())
                .add(EGItems.DIAL_GAUGE.get())
                .add(EGItems.LED_GAUGE.get())
                .add(EGItems.OVERFLOW_GAUGE.get())
                .add(EGItems.PULSE_GAUGE.get())
                .add(EGItems.NIXIE_GAUGE.get())
                .add(EGItems.CORNER_GAUGE.get())
                .add(EGBlocks.DISPLAY_COLLECTOR.get().asItem());
    }
}
