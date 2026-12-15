package net.liukrast.eg.content.logistics.board.range;

import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import net.createmod.catnip.platform.CatnipServices;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.screen.BasicPanelScreen;
import net.liukrast.eg.networking.RangePanelUpdatePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class RangePanelScreen<T extends AbstractPanelBehaviour & RangePanel> extends BasicPanelScreen<T> {
    private static final DecimalFormat FORMAT = new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final int ROW_HEIGHT = 24;
    private static final int TEXT_COLOR = 0x3D3C48;

    private final boolean hasText;
    private final boolean hasStatus;
    private EditBox upperBox;
    private EditBox lowerBox;
    private EditBox textBox;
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
        return FORMAT.format(value);
    }

    @Override
    public int getWindowWidth() {
        return 86;
    }

    @Override
    public int getWindowHeight() {
        return ROW_HEIGHT * (hasText ? 3 : 2) + (hasStatus ? 12 : 0) + 6;
    }

    @Override
    protected void init() {
        if(upperBox != null) upperValue = upperBox.getValue();
        if(lowerBox != null) lowerValue = lowerBox.getValue();
        if(textBox != null) textValue = textBox.getValue();
        super.init();
        int x = guiLeft;
        int y = guiTop;
        upperBox = numberBox(x, rowY(0), upperValue);
        lowerBox = numberBox(x, rowY(1), lowerValue);
        if(hasText) {
            textBox = new EditBox(font, x + 76, rowY(2) + 7, 96, 10, Component.empty());
            textBox.setBordered(false);
            textBox.setMaxLength(256);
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

    private EditBox numberBox(int x, int y, String value) {
        EditBox box = new EditBox(font, x + 76, y + 7, 96, 10, Component.empty());
        box.setBordered(false);
        box.setMaxLength(16);
        box.setFilter(s -> s.matches("-?\\d*(\\.\\d*)?"));
        box.setValue(value);
        addRenderableWidget(box);
        return box;
    }

    @Override
    protected void renderWindow(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.renderWindow(graphics, mouseX, mouseY, partialTicks);
        int x = guiLeft;
        renderRow(graphics, x, rowY(0), behaviour.getUpperLabel());
        renderRow(graphics, x, rowY(1), behaviour.getLowerLabel());
        if(hasText) renderRow(graphics, x, rowY(2), behaviour.getTextLabel());
        if(behaviour.canInvert() && inverted)
            graphics.drawString(font, Component.translatable("extra_gauges.gui.range_panel.inverted"), x + 12, rowY(hasText ? 3 : 2) + 2, 0x9E4A4A, false);
        Component status = behaviour.getRangeStatus();
        if(status != null)
            graphics.drawString(font, status, x + 12, guiTop + windowHeight - 44, TEXT_COLOR, false);
    }

    private void renderRow(GuiGraphics graphics, int x, int y, Component label) {
        graphics.drawString(font, label, x + 12, y + 7, TEXT_COLOR, false);
        AllGuiTextures.THRESHOLD_SWITCH_MISC_INPUTS.render(graphics, x + 68, y);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for(EditBox box : new EditBox[]{upperBox, lowerBox}) {
            if(box == null || mouseY < box.getY() - 7 || mouseY >= box.getY() + 15 || mouseX < box.getX() - 8 || mouseX >= box.getX() + 107) continue;
            float step = Screen.hasControlDown() ? 100 : Screen.hasShiftDown() ? 10 : 1;
            box.setValue(format(parse(box.getValue(), 0) + (float) Math.signum(scrollY) * step));
            return true;
        }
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
