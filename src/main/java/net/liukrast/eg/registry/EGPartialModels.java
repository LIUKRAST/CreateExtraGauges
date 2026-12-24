package net.liukrast.eg.registry;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.liukrast.eg.ExtraGauges;
import org.jetbrains.annotations.ApiStatus;

public class EGPartialModels {
    private EGPartialModels() {}
    public static final PartialModel LOGIC_PANEL = block("logic_gauge");
    public static final PartialModel INT_PANEL = block("integer_gauge");
    public static final PartialModel INT_PANEL_KINETIC = block("integer_gauge_kinetic");
    public static final PartialModel COMPARATOR_PANEL = block("comparator_gauge");
    public static final PartialModel COUNTER_PANEL = block("counter_gauge");
    public static final PartialModel PASSIVE_PANEL = block("passive_gauge");
    public static final PartialModel STRING_PANEL = block("string_gauge");
    public static final PartialModel EXPRESSION_PANEL = block("expression_gauge");
    public static final PartialModel FILTER_PANEL = block("filter_gauge");
    public static final PartialModel DIAL_PANEL = block("dial_gauge");
    public static final PartialModel[] CORNER_PANELS = {
            block("corner_gauge"),
            block("corner_gauge_90"),
            block("corner_gauge_180"),
            block("corner_gauge_270")
    };
    public static final PartialModel CORNER_CABLE_OUTER = block("corner_gauge_cable_outer");
    public static final PartialModel CORNER_CABLE_INNER = block("corner_gauge_cable_inner");
    public static final PartialModel NIXIE_PANEL = block("nixie_gauge");
    public static final PartialModel NIXIE_TUBE = block("nixie_gauge_tube");
    public static final PartialModel DIAL_NEEDLE = block("dial_gauge_needle");
    public static final PartialModel LED_PANEL = block("led_gauge");
    public static final PartialModel LED_LIGHT = block("led_gauge_light");
    public static final PartialModel OVERFLOW_PANEL = block("overflow_gauge");
    public static final PartialModel PULSE_PANEL = block("pulse_gauge");

    private static PartialModel block(String path) {
        return PartialModel.of(ExtraGauges.CONSTANTS.id("block/" + path));
    }

    @ApiStatus.Internal
    public static void init() {}
}
