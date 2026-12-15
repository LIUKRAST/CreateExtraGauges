package net.liukrast.eg.content.logistics.board.range;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public interface RangePanel {
    float getLower();

    float getUpper();

    void setRange(float lower, float upper, boolean inverted, String text);

    Component getLowerLabel();

    Component getUpperLabel();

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

    @Nullable
    default Component getRangeStatus() {
        return null;
    }
}
