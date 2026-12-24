package net.liukrast.eg.content.logistics.board.pulse;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum PulseMode {
    PULSE(true, true, true),
    CLOCK(true, true, false),
    DELAY(true, false, false),
    LATCH(false, false, false),
    BUTTON(true, false, false),
    LEVER(false, false, false);

    private final boolean on;
    private final boolean off;
    private final boolean repeats;

    PulseMode(boolean on, boolean off, boolean repeats) {
        this.on = on;
        this.off = off;
        this.repeats = repeats;
    }

    public boolean hasOnTime() {
        return on;
    }

    public boolean hasOffTime() {
        return off;
    }

    public boolean hasRepeats() {
        return repeats;
    }

    public boolean isInteractive() {
        return this == BUTTON || this == LEVER;
    }

    private String key() {
        return "extra_gauges.gui.pulse_panel.mode." + name().toLowerCase(Locale.ROOT);
    }

    public Component getName() {
        return Component.translatable(key());
    }

    public Component getHint() {
        return Component.translatable(key() + ".hint");
    }

    public static PulseMode byId(int id) {
        PulseMode[] values = values();
        return id >= 0 && id < values.length ? values[id] : PULSE;
    }
}
