package net.liukrast.eg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.liukrast.eg.mixinExtension.TextShadowToggle;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EditBox.class)
public class EditBoxMixin implements TextShadowToggle {
    @Unique
    private boolean extra_gauges$textShadow = true;

    @Override
    public void extra_gauges$setTextShadow(boolean textShadow) {
        this.extra_gauges$textShadow = textShadow;
    }

    @WrapOperation(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)I"))
    private int extra_gauges$sequence(GuiGraphics graphics, Font font, FormattedCharSequence text, int x, int y, int color, Operation<Integer> original) {
        if (extra_gauges$textShadow) return original.call(graphics, font, text, x, y, color);
        return graphics.drawString(font, text, x, y, color, false);
    }

    @WrapOperation(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I"))
    private int extra_gauges$component(GuiGraphics graphics, Font font, Component text, int x, int y, int color, Operation<Integer> original) {
        if (extra_gauges$textShadow) return original.call(graphics, font, text, x, y, color);
        return graphics.drawString(font, text, x, y, color, false);
    }

    @WrapOperation(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)I"))
    private int extra_gauges$string(GuiGraphics graphics, Font font, String text, int x, int y, int color, Operation<Integer> original) {
        if (extra_gauges$textShadow) return original.call(graphics, font, text, x, y, color);
        return graphics.drawString(font, text, x, y, color, false);
    }
}
