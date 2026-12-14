package net.liukrast.eg.content.logistics.board;

import net.liukrast.eg.mixinExtension.TextShadowToggle;
import net.minecraft.util.Mth;
import net.liukrast.deployer.lib.network.Network;
import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.createmod.catnip.platform.CatnipServices;
import net.liukrast.deployer.lib.logistics.board.screen.BasicPanelScreen;
import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.content.logistics.board.comparator.ComparatorPanelScreen;
import net.liukrast.eg.networking.StringPanelUpdatePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StringPanelScreen extends BasicPanelScreen<StringPanelBehaviour> {
    public static final ResourceLocation TEXTURE = ExtraGauges.CONSTANTS.id("textures/gui/string_gauge.png");

    public static final Component JOIN = Component.translatable("extra_gauges.gui.string_panel.join");
    public static final Component REGEX = Component.translatable("extra_gauges.gui.string_panel.regex");
    public static final Component REPLACEMENT = Component.translatable("extra_gauges.gui.string_panel.replacement");
    public static final Component ORDER = Component.translatable("extra_gauges.gui.string_panel.order");

    private static final int ORDER_OFFSET = 24;
    private static final int CHIP_X = 68;
    private static final int CHIP_STEP = 12;
    private static final int CHIP_Y = 20;

    private final boolean rewriter;
    private EditBox joinBox,regexBox,replaceBox;
    private final List<Integer> order = new ArrayList<>();
    private final List<String> inputValues = new ArrayList<>();
    private final List<Character> inputLetters = new ArrayList<>();
    private boolean orderChanged;
    private int dragged = -1;

    public StringPanelScreen(StringPanelBehaviour behaviour, boolean rewriter) {
        super(behaviour, !rewriter, !rewriter);
        this.rewriter = rewriter;
        var inputs = rewriter ? null : behaviour.orderedStringInputs();
        if(inputs != null) {
            for(int i = 0; i < inputs.size(); i++) {
                order.add(i);
                inputValues.add(inputs.get(i).value());
                inputLetters.add((char) ('a' + Mth.clamp(inputs.get(i).connection().amount, 0, 25)));
            }
        }
    }

    private int contentTop() {
        return guiTop + (rewriter ? -34 : ORDER_OFFSET);
    }

    @Override
    protected void init() {
        super.init();
        int x = guiLeft;
        int y = contentTop();
        var regexText = regexBox == null ? behaviour.getRegex() : regexBox.getValue();
        regexBox = new EditBox(font, x+32, y+40+34, 130, 20, Component.empty());
        regexBox.setMaxLength(100);
        if(regexText != null) regexBox.setValue(regexText);
        regexBox.setTextColor(0xFF545454);
        TextShadowToggle.set(regexBox, false);
        regexBox.setBordered(false);
        addRenderableWidget(regexBox);
        var replaceText = replaceBox == null ? behaviour.getReplacement() : replaceBox.getValue();
        replaceBox = new EditBox(font,x+32,y+40+34+34,130,30, Component.empty());
        replaceBox.setMaxLength(100);
        if(replaceText != null) replaceBox.setValue(replaceText);
        replaceBox.setTextColor(0xFF545454);
        TextShadowToggle.set(replaceBox, false);
        replaceBox.setBordered(false);
        addRenderableWidget(replaceBox);

        if(rewriter) return;
        var joinText = joinBox == null ? behaviour.getJoin() : joinBox.getValue();
        joinBox = new EditBox(font, x+32, y+40, 130, 20, Component.empty());
        joinBox.setMaxLength(100);
        if(joinText != null) joinBox.setValue(joinText);
        joinBox.setTextColor(0xFF545454);
        TextShadowToggle.set(joinBox, false);
        joinBox.setBordered(false);
        addRenderableWidget(joinBox);
    }

    @Override
    public int getWindowWidth() {
        return 80;
    }

    @Override
    public int getWindowHeight() {
        return rewriter ? 80 : 120 + ORDER_OFFSET;
    }

    @Override
    public void onConfirm() {
        StringPanelUpdatePacket packet = new StringPanelUpdatePacket(behaviour.getPanelPosition(), joinBox == null ? "" : joinBox.getValue(), regexBox.getValue(), replaceBox.getValue(), orderChanged ? List.copyOf(order) : List.of());
        Network.sendToServer(packet);
        super.onConfirm();
    }

    private boolean isOverChip(int slot, double mouseX, double mouseY) {
        int x = guiLeft + CHIP_X + slot * CHIP_STEP;
        int y = guiTop + CHIP_Y;
        return mouseX >= x && mouseX < x + 11 && mouseY >= y && mouseY < y + 17;
    }

    private int dropSlot(double mouseX) {
        int slot = (int) Math.round((mouseX - (guiLeft + CHIP_X)) / CHIP_STEP);
        return Mth.clamp(slot, 0, order.size() - 1);
    }

    @Override
    protected void renderWindow(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.renderWindow(graphics, mouseX, mouseY, partialTicks);
        int y = contentTop();
        graphics.drawString(font, REGEX, guiLeft+20, y+24+34, 0xFF442b28, false);
        graphics.blit(TEXTURE, guiLeft+8, y+30+34, 0,0, 160, 32);
        graphics.drawString(font, REPLACEMENT, guiLeft+20, y+24+34+34, 0xFF442b28, false);
        graphics.blit(TEXTURE, guiLeft+8, y+30+34+34, 0,0, 160, 32);
        if(rewriter) return;
        graphics.drawString(font, JOIN, guiLeft+20, y+24, 0xFF442b28, false);
        graphics.blit(TEXTURE, guiLeft+8, y+30, 0,0, 160, 32);
        renderOrder(graphics, mouseX, mouseY);
    }

    private void renderOrder(GuiGraphics graphics, int mouseX, int mouseY) {
        int top = guiTop + CHIP_Y;
        graphics.blit(ComparatorPanelScreen.TEXTURE, guiLeft + 13, top, 0, 106, 54, 17);
        graphics.drawString(font, ORDER, guiLeft + 16, top + 3, 0xb57074, false);
        if(order.isEmpty()) {
            graphics.blit(ComparatorPanelScreen.TEXTURE, guiLeft + CHIP_X, top, 55, 106, 11, 17);
            graphics.drawString(font, "?", guiLeft + CHIP_X + 3, top + 3, 0xb57074, false);
            if(isOverChip(0, mouseX, mouseY))
                graphics.renderTooltip(font, Component.translatable("extra_gauges.gui.string_panel.order.empty"), mouseX, mouseY);
            return;
        }
        int hovered = -1;
        for(int slot = 0; slot < order.size(); slot++) {
            int input = order.get(slot);
            if(input == dragged) continue;
            boolean over = dragged == -1 && isOverChip(slot, mouseX, mouseY);
            if(over) hovered = input;
            int x = guiLeft + CHIP_X + slot * CHIP_STEP;
            graphics.blit(ComparatorPanelScreen.TEXTURE, x, top, 55, 106 + (over ? 18 : 0), 11, 17);
            graphics.drawString(font, String.valueOf(inputLetters.get(input)), x + 3, top + 3, 0xb57074, false);
        }
        if(dragged != -1) {
            int slot = dropSlot(mouseX);
            graphics.fill(guiLeft + CHIP_X + slot * CHIP_STEP - 1, top, guiLeft + CHIP_X + slot * CHIP_STEP, top + 17, 0xFFB57074);
            graphics.blit(ComparatorPanelScreen.TEXTURE, mouseX - 5, mouseY - 2, 55, 106, 11, 17);
            graphics.drawString(font, String.valueOf(inputLetters.get(dragged)), mouseX - 2, mouseY + 1, 0xb57074, false);
            return;
        }
        if(hovered != -1) {
            String value = inputValues.get(hovered);
            graphics.renderTooltip(font, List.of(
                    Component.literal(String.valueOf(inputLetters.get(hovered))).withStyle(BaseConfigScreen.COLOR_TITLE_C.asStyle()),
                    Component.literal(value.isEmpty() ? "\"\"" : value).withStyle(ChatFormatting.GRAY),
                    Component.translatable("extra_gauges.gui.string_panel.order.drag").withStyle(ChatFormatting.DARK_GRAY)
            ), Optional.empty(), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if(!rewriter && button == 0 && dragged == -1) {
            for(int slot = 0; slot < order.size(); slot++) {
                if(isOverChip(slot, mouseX, mouseY)) {
                    dragged = order.get(slot);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if(dragged == -1) return super.mouseReleased(mouseX, mouseY, button);
        int from = order.indexOf(dragged);
        int to = dropSlot(mouseX);
        if(from != to) {
            order.remove(from);
            order.add(to, dragged);
            orderChanged = true;
        }
        dragged = -1;
        return true;
    }
}
