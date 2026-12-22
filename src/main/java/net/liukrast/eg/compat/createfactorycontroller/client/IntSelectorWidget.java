package net.liukrast.eg.compat.createfactorycontroller.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nbcss.createfactorycontroller.content.block.FactoryControllerMenu;
import io.github.nbcss.createfactorycontroller.content.component.VirtualComponentPosition;
import io.github.nbcss.createfactorycontroller.content.gui.screen.controller.FactoryControllerScreen;
import io.github.nbcss.createfactorycontroller.content.gui.widget.VirtualComponentWidget;
import net.liukrast.eg.compat.createfactorycontroller.IntSelectorComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.stream.Stream;

public record IntSelectorWidget(IntSelectorComponent behaviour) implements VirtualComponentWidget {
    private static final int CELL = 16;
    private static final int INSET = 3;
    private static final int FACE = 10;
    private static final int TEXTURE_SIZE = 32;
    private static final float LABEL_SCALE = 0.5f;

    @Override
    public VirtualComponentPosition position() {
        return behaviour.position();
    }

    @Override
    public void renderBack(RenderingParameters params) {}

    @Override
    public void renderFront(RenderingParameters params) {
        params.graphics().blit(behaviour.getTexture(), position().x() * CELL + INSET, position().y() * CELL + INSET,
                INSET, INSET, FACE, FACE, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    @Override
    public void renderOverlay(RenderingParameters params) {
        if (!params.renderOverlay()) return;
        Font font = Minecraft.getInstance().font;
        Component label = Component.literal(Integer.toString(behaviour.getValue()));
        int width = font.width(label);
        float scale = Math.min(LABEL_SCALE, (CELL - 1f) / width);
        PoseStack ms = params.graphics().pose();
        ms.pushPose();
        ms.translate((position().x() + .5f) * CELL, (position().y() + .5f) * CELL, 200);
        ms.scale(scale, scale, 1);
        params.addBatchRenderedLabel8xOutline(label.getVisualOrderText(), -width / 2f, -font.lineHeight / 2f + .5f, 0xFFFFFFFF, 0x000000);
        ms.popPose();
    }

    @Override
    public List<FormattedCharSequence> getTooltip(FactoryControllerMenu menu, boolean selected) {
        return Stream.of(
                behaviour.getName().copy().withColor(behaviour.getColor()),
                Component.translatable("createfactorycontroller.arithmetic_tube.output",
                        Component.literal(Integer.toString(behaviour.getValue())).withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.GRAY),
                Component.translatable("createfactorycontroller.gui." + (selected ? "drag_to_relocate" : "action_configure")).withStyle(ChatFormatting.GRAY),
                Component.translatable("createfactorycontroller.gui.action_remove_component").withStyle(ChatFormatting.DARK_GRAY)
        ).map(Component::getVisualOrderText).toList();
    }

    @Override
    public boolean onClick(FactoryControllerScreen screen, ItemStack carried, double mouseX, double mouseY, int button) {
        if (!carried.isEmpty()) return false;
        screen.clearSelection();
        IntSelectorComponentScreen.open(screen, behaviour);
        return true;
    }

    @Override
    public void remove(FactoryControllerScreen screen) {
        screen.sendRemoveComponent(position());
    }
}
