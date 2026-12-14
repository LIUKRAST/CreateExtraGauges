package net.liukrast.eg.mixinExtension;

import net.minecraft.client.gui.components.EditBox;

public interface TextShadowToggle {
    void extra_gauges$setTextShadow(boolean textShadow);

    static void set(EditBox box, boolean textShadow) {
        ((TextShadowToggle) box).extra_gauges$setTextShadow(textShadow);
    }
}
