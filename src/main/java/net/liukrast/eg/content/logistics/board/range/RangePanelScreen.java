package net.liukrast.eg.content.logistics.board.range;

import com.simibubi.create.content.logistics.AddressEditBox;
import com.simibubi.create.content.trains.station.NoShadowFontWrapper;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.platform.CatnipServices;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.screen.BasicPanelScreen;
import net.liukrast.eg.content.logistics.board.StringPanelScreen;
import net.liukrast.eg.networking.RangePanelUpdatePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class RangePanelScreen<T extends AbstractPanelBehaviour & RangePanel> extends BasicPanelScreen<T> {
    private static final int ROW_HEIGHT = 24;
    private static final int TEXT_COLOR = 0x3D3C48;
    private static final int BOX_OFFSET = 38;
    private static final int BOX_WIDTH = 115;
    private static final int TAG_OFFSET = 16;
    private static final int TAG_WIDTH = 160;
    private static final int TAG_HEIGHT = 26;

    private final boolean hasText;
    private final boolean hasStatus;
    private EditBox upperBox;
    private EditBox lowerBox;
    private AddressEditBox textBox;
    private String upperValue;
    private String lowerValue;
    private String textValue;
    private boolean inverted;

    public RangePanelScreen(T behaviour) {
        super(behaviour);
        hasText = behaviour.getText() != null;
        hasStatus = behaviour.getRangeStatus() != null;
        upperValue = format(behaviour.getUpper());
        lowerValue = format(behaviour.getLower());
        textValue = hasText ? behaviour.getText() : "";
        inverted = behaviour.isInverted();
    }

    public static String format(float value) {
        return RangeFormat.format(value);
    }

    @Override
    public int getWindowWidth() {
        return 86;
    }

    @Override
    public int getWindowHeight() {
        return ROW_HEIGHT * (hasText ? 3 : 2) + (hasText ? 4 : 0) + (hasStatus ? 12 : 0) + 6;
    }

    @Override
    protected void init() {
        if(upperBox != null) upperValue = upperBox.getValue();
        if(lowerBox != null) lowerValue = lowerBox.getValue();
        if(textBox != null) textValue = textBox.getValue();
        super.init();
        int x = guiLeft;
        int y = guiTop;
        upperBox = numberBox(rowY(0), upperValue);
        lowerBox = numberBox(rowY(1), lowerValue);
        if(hasText) {
            textBox = new AddressEditBox(this, new NoShadowFontWrapper(font), x + TAG_OFFSET + 24, rowY(2) + 10, 130, 10, false);
            textBox.setTextColor(0x555555);
            textBox.setValue(textValue);
            addRenderableWidget(textBox);
        }
        if(behaviour.canInvert()) {
            IconButton flip = new IconButton(x + windowWidth - 69, y + windowHeight - 24, AllIcons.I_FLIP);
            flip.withCallback(() -> inverted = !inverted);
            flip.setToolTip(Component.translatable("extra_gauges.gui.range_panel.invert"));
            addRenderableWidget(flip);
        }
    }

    private int rowY(int row) {
        return guiTop + 20 + row * ROW_HEIGHT;
    }

    private EditBox numberBox(int y, String value) {
        EditBox box = new EditBox(font, guiLeft + BOX_OFFSET + 26, y + 7, 80, 10, Component.empty());
        box.setBordered(false);
        box.setMaxLength(16);
        box.setFilter(s -> s.matches("-?\\d*(\\.\\d*)?"));
        box.setValue(value);
        addRenderableWidget(box);
        return box;
    }

    @Override
    public void tick() {
        super.tick();
        if(textBox != null) textBox.tick();
    }

    @Override
    protected void renderWindow(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.renderWindow(graphics, mouseX, mouseY, partialTicks);
        int x = guiLeft;
        renderNumberRow(graphics, rowY(0), AllIcons.I_PRIORITY_HIGH);
        renderNumberRow(graphics, rowY(1), AllIcons.I_PRIORITY_LOW);
        if(hasText) graphics.blit(StringPanelScreen.TEXTURE, x + TAG_OFFSET, rowY(2), 0, 0, TAG_WIDTH, TAG_HEIGHT);
        int below = rowY(hasText ? 3 : 2) + (hasText ? 4 : 0);
        if(behaviour.canInvert() && inverted)
            graphics.drawString(font, Component.translatable("extra_gauges.gui.range_panel.inverted"), x + 12, below + 2, 0x9E4A4A, false);
        Component status = behaviour.getRangeStatus();
        if(status != null)
            graphics.drawString(font, status, x + 12, guiTop + windowHeight - 44, TEXT_COLOR, false);
    }

    private void renderNumberRow(GuiGraphics graphics, int y, AllIcons icon) {
        AllGuiTextures.THRESHOLD_SWITCH_MISC_INPUTS.render(graphics, guiLeft + BOX_OFFSET, y);
        icon.render(graphics, guiLeft + BOX_OFFSET + 6, y + 3);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        List<Component> tooltip = tooltipAt(mouseX, mouseY);
        if(!tooltip.isEmpty()) graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
    }

    private List<Component> tooltipAt(int mouseX, int mouseY) {
        if(overNumberRow(rowY(0), mouseX, mouseY))
            return lines(behaviour.getUpperLabel(inverted), behaviour.getUpperHint(inverted), null);
        if(overNumberRow(rowY(1), mouseX, mouseY))
            return lines(behaviour.getLowerLabel(inverted), behaviour.getLowerHint(inverted), null);
        if(hasText && textBox != null && !textBox.isFocused() && mouseX >= guiLeft + TAG_OFFSET && mouseX < guiLeft + TAG_OFFSET + TAG_WIDTH && mouseY >= rowY(2) && mouseY < rowY(2) + TAG_HEIGHT) {
            String value = textBox.getValue();
            if(value.isBlank()) return lines(behaviour.getTextLabel(), behaviour.getTextHint(), CreateLang.translate("gui.schedule.lmb_edit").style(ChatFormatting.DARK_GRAY).style(ChatFormatting.ITALIC).component());
            return lines(behaviour.getTextLabel(), Component.literal("'" + value + "'"), null);
        }
        return List.of();
    }

    private boolean overNumberRow(int y, int mouseX, int mouseY) {
        return mouseX >= guiLeft + BOX_OFFSET && mouseX < guiLeft + BOX_OFFSET + BOX_WIDTH && mouseY >= y && mouseY < y + 22;
    }

    private static List<Component> lines(Component header, @Nullable Component hint, @Nullable Component footer) {
        List<Component> lines = new ArrayList<>();
        lines.add(header.copy().withColor(ScrollInput.HEADER_RGB.getRGB()));
        if(hint != null && !hint.getString().isEmpty()) lines.add(hint.copy().withStyle(ChatFormatting.GRAY));
        if(footer != null) lines.add(footer);
        return lines;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for(EditBox box : new EditBox[]{upperBox, lowerBox}) {
            if(box == null || !overNumberRow(box.getY() - 7, (int) mouseX, (int) mouseY)) continue;
            float step = Screen.hasControlDown() ? 100 : Screen.hasShiftDown() ? 10 : 1;
            box.setValue(format(parse(box.getValue(), 0) + (float) Math.signum(scrollY) * step));
            return true;
        }
        if(textBox != null && textBox.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) return true;
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private static float parse(String value, float fallback) {
        try {
            float parsed = Float.parseFloat(value);
            return Float.isFinite(parsed) ? parsed : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void onConfirm() {
        float upper = parse(upperBox.getValue(), behaviour.getUpper());
        float lower = parse(lowerBox.getValue(), behaviour.getLower());
        String text = textBox == null ? "" : textBox.getValue();
        CatnipServices.NETWORK.sendToServer(new RangePanelUpdatePacket(behaviour.getPanelPosition(), lower, upper, inverted, text));
        super.onConfirm();
    }
}
