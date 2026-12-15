package net.liukrast.eg.content.logistics.board.led;

import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import net.createmod.catnip.platform.CatnipServices;
import net.liukrast.deployer.lib.logistics.board.screen.BasicPanelScreen;
import net.liukrast.eg.networking.LedPanelUpdatePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LedPanelScreen extends BasicPanelScreen<LedPanelBehaviour> {
    private static final int ROW_HEIGHT = 24;
    private static final int TEXT_COLOR = 0x3D3C48;
    private static final int RGB_LINES = 4;

    private LedMode mode;
    private final List<String> colors = new ArrayList<>();
    private final List<String> states = new ArrayList<>();
    private final List<EditBox> boxes = new ArrayList<>();
    private boolean rebuild;

    public LedPanelScreen(LedPanelBehaviour behaviour) {
        super(behaviour);
        mode = behaviour.getMode();
        colors.add(toHex(behaviour.getOnColor()));
        colors.add(toHex(behaviour.getOffColor()));
        for(int state : behaviour.getStates()) states.add(toHex(state));
    }

    private static String toHex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    private static int parse(String value, int fallback) {
        String hex = value.startsWith("#") ? value.substring(1) : value;
        if(hex.isEmpty() || hex.length() > 6) return fallback;
        try {
            return Integer.parseInt(hex, 16);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private List<String> editedList() {
        return mode == LedMode.STATES ? states : colors;
    }

    private int rows() {
        return switch (mode) {
            case ON_OFF -> 2;
            case STATES -> states.size() + 1;
            case RGB -> 0;
        };
    }

    @Override
    public int getWindowWidth() {
        return 86;
    }

    @Override
    public int getWindowHeight() {
        int content = mode == LedMode.RGB ? RGB_LINES * 10 + 4 : rows() * ROW_HEIGHT;
        return ROW_HEIGHT + content + 6;
    }

    private int rowY(int row) {
        return guiTop + 20 + (row + 1) * ROW_HEIGHT;
    }

    private void storeBoxes() {
        if(mode == LedMode.RGB) return;
        List<String> target = editedList();
        for(int i = 0; i < boxes.size() && i < target.size(); i++)
            target.set(i, boxes.get(i).getValue());
    }

    @Override
    protected void init() {
        storeBoxes();
        boxes.clear();
        super.init();
        int x = guiLeft;
        if(mode == LedMode.RGB) return;
        List<String> target = editedList();
        for(int i = 0; i < target.size(); i++) {
            EditBox box = new EditBox(font, x + 76, rowY(i) + 7, 96, 10, Component.empty());
            box.setBordered(false);
            box.setMaxLength(7);
            box.setFilter(s -> s.matches("#?[0-9a-fA-F]{0,6}"));
            box.setValue(target.get(i));
            addRenderableWidget(box);
            boxes.add(box);
        }
        if(mode == LedMode.STATES) {
            int y = rowY(states.size());
            IconButton add = new IconButton(x + 120, y + 2, AllIcons.I_ADD);
            add.withCallback(() -> {
                if(states.size() >= LedPanelBehaviour.MAX_STATES) return;
                storeBoxes();
                states.add(toHex(0xFFFFFF));
                rebuild = true;
            });
            add.setToolTip(Component.translatable("extra_gauges.gui.led_panel.add_state"));
            addRenderableWidget(add);
            IconButton remove = new IconButton(x + 142, y + 2, AllIcons.I_TRASH);
            remove.withCallback(() -> {
                if(states.size() <= 1) return;
                storeBoxes();
                states.removeLast();
                rebuild = true;
            });
            remove.setToolTip(Component.translatable("extra_gauges.gui.led_panel.remove_state"));
            addRenderableWidget(remove);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if(!rebuild) return;
        rebuild = false;
        init();
    }

    @Override
    protected void renderWindow(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.renderWindow(graphics, mouseX, mouseY, partialTicks);
        int x = guiLeft;
        int modeY = guiTop + 20;
        graphics.drawString(font, Component.translatable("extra_gauges.gui.led_panel.mode"), x + 12, modeY + 7, TEXT_COLOR, false);
        AllGuiTextures.THRESHOLD_SWITCH_MISC_INPUTS.render(graphics, x + 68, modeY);
        graphics.drawString(font, mode.getName(), x + 76, modeY + 7, 0xFFFFFF, true);
        if(isOverMode(mouseX, mouseY))
            graphics.renderTooltip(font, Component.translatable("extra_gauges.gui.led_panel.mode.hint"), mouseX, mouseY);

        if(mode == LedMode.RGB) {
            List<FormattedCharSequence> lines = font.split(Component.translatable("extra_gauges.gui.led_panel.rgb_hint"), windowWidth - 24);
            for(int i = 0; i < Math.min(lines.size(), RGB_LINES); i++)
                graphics.drawString(font, lines.get(i), x + 12, rowY(0) + 2 + i * 10, TEXT_COLOR, false);
            return;
        }
        for(int i = 0; i < boxes.size(); i++) {
            int y = rowY(i);
            Component label = mode == LedMode.STATES
                    ? Component.literal(String.valueOf(i))
                    : Component.translatable(i == 0 ? "extra_gauges.gui.led_panel.on" : "extra_gauges.gui.led_panel.off");
            graphics.drawString(font, label, x + 12, y + 7, TEXT_COLOR, false);
            int color = parse(boxes.get(i).getValue(), 0);
            graphics.fill(x + 47, y + 3, x + 63, y + 19, 0xFF3D3C48);
            graphics.fill(x + 48, y + 4, x + 62, y + 18, 0xFF000000 | color);
            AllGuiTextures.THRESHOLD_SWITCH_MISC_INPUTS.render(graphics, x + 68, y);
        }
        if(mode == LedMode.STATES)
            graphics.drawString(font, Component.translatable("extra_gauges.gui.led_panel.states", states.size(), LedPanelBehaviour.MAX_STATES), x + 12, rowY(states.size()) + 7, TEXT_COLOR, false);
    }

    private boolean isOverMode(double mouseX, double mouseY) {
        int x = guiLeft + 68;
        int y = guiTop + 20;
        return mouseX >= x && mouseX < x + 115 && mouseY >= y && mouseY < y + 22;
    }

    private void cycleMode(int direction) {
        storeBoxes();
        LedMode[] values = LedMode.values();
        mode = values[Math.floorMod(mode.ordinal() + direction, values.length)];
        if(minecraft != null) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
        init();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if(isOverMode(mouseX, mouseY) && (button == 0 || button == 1)) {
            cycleMode(button == 0 ? 1 : -1);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if(isOverMode(mouseX, mouseY) && scrollY != 0) {
            cycleMode(scrollY > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onConfirm() {
        storeBoxes();
        int[] stateColors = states.stream().mapToInt(s -> parse(s, 0)).toArray();
        CatnipServices.NETWORK.sendToServer(new LedPanelUpdatePacket(behaviour.getPanelPosition(), mode.ordinal(),
                parse(colors.get(0), behaviour.getOnColor()), parse(colors.get(1), behaviour.getOffColor()), stateColors));
        super.onConfirm();
    }
}
