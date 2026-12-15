package net.liukrast.eg.content.logistics.board.led;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum LedMode {
    ON_OFF,
    STATES,
    RGB;

    public Component getName() {
        return Component.translatable("extra_gauges.gui.led_panel.mode." + name().toLowerCase(Locale.ROOT));
    }

    public static LedMode byId(int id) {
        LedMode[] values = values();
        return id >= 0 && id < values.length ? values[id] : ON_OFF;
    }
}
