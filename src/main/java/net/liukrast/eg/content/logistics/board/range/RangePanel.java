package net.liukrast.eg.content.logistics.board.range;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public interface RangePanel {
    float getLower();

    float getUpper();

    void setRange(float lower, float upper, boolean inverted, String text);

    Component getLowerLabel(boolean inverted);

    Component getUpperLabel(boolean inverted);

    @Nullable
    default Component getLowerHint(boolean inverted) {
        return null;
    }

    @Nullable
    default Component getUpperHint(boolean inverted) {
        return null;
    }

    default boolean isInverted() {
        return false;
    }

    default boolean canInvert() {
        return false;
    }

    @Nullable
    default String getText() {
        return null;
    }

    default Component getTextLabel() {
        return Component.empty();
    }

    default Component getTextHint() {
        return Component.empty();
    }

    @Nullable
    default Component getRangeStatus() {
        return null;
    }
}
