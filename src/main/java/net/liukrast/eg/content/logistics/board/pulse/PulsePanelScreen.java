package net.liukrast.eg.content.logistics.board.pulse;

import com.simibubi.create.foundation.gui.AllGuiTextures;
import net.createmod.catnip.platform.CatnipServices;
import net.liukrast.deployer.lib.logistics.board.screen.BasicPanelScreen;
import net.liukrast.eg.networking.PulsePanelUpdatePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PulsePanelScreen extends BasicPanelScreen<PulsePanelBehaviour> {
    private static final int ROW_HEIGHT = 24;
    private static final int TEXT_COLOR = 0x3D3C48;

    private enum Field {
        ON, OFF, REPEATS;

        private int max() {
            return this == REPEATS ? PulsePanelBehaviour.MAX_REPEATS : PulsePanelBehaviour.MAX_TICKS;
        }
    }

    private record Row(Field field, EditBox box) {}

    private PulseMode mode;
    private final int[] values;
    private final List<Row> rows = new ArrayList<>();

    public PulsePanelScreen(PulsePanelBehaviour behaviour) {
        super(behaviour);
        mode = behaviour.getMode();
        values = new int[]{behaviour.getOnTicks(), behaviour.getOffTicks(), behaviour.getRepeats()};
    }

    private List<Field> fields() {
        List<Field> fields = new ArrayList<>();
        if(mode.hasOnTime()) fields.add(Field.ON);
        if(mode.hasOffTime()) fields.add(Field.OFF);
        if(mode.hasRepeats()) fields.add(Field.REPEATS);
        return fields;
    }

    @Override
    public int getWindowWidth() {
        return 86;
    }

    @Override
    public int getWindowHeight() {
        return (fields().size() + 1) * ROW_HEIGHT + 6;
    }

    private int rowY(int row) {
        return guiTop + 20 + (row + 1) * ROW_HEIGHT;
    }

    private void storeRows() {
        for(Row row : rows) values[row.field().ordinal()] = parse(row);
    }

    private int parse(Row row) {
        String text = row.box().getValue();
        return text.isEmpty() ? values[row.field().ordinal()] : Mth.clamp(Integer.parseInt(text), 1, row.field().max());
    }

    @Override
    protected void init() {
        storeRows();
        rows.clear();
        super.init();
        for(Field field : fields()) {
            EditBox box = new EditBox(font, guiLeft + 76, rowY(rows.size()) + 7, 96, 10, Component.empty());
            box.setBordered(false);
            box.setMaxLength(String.valueOf(field.max()).length());
            box.setFilter(s -> s.matches("\\d*"));
            box.setValue(String.valueOf(values[field.ordinal()]));
            addRenderableWidget(box);
            rows.add(new Row(field, box));
        }
    }

    @Override
    protected void renderWindow(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.renderWindow(graphics, mouseX, mouseY, partialTicks);
        int x = guiLeft;
        int modeY = guiTop + 20;
        graphics.drawString(font, Component.translatable("extra_gauges.gui.led_panel.mode"), x + 12, modeY + 7, TEXT_COLOR, false);
        AllGuiTextures.THRESHOLD_SWITCH_MISC_INPUTS.render(graphics, x + 68, modeY);
        graphics.drawString(font, mode.getName(), x + 76, modeY + 7, 0xFFFFFF, true);
        for(int i = 0; i < rows.size(); i++) {
            int y = rowY(i);
            graphics.drawString(font, label(rows.get(i).field()), x + 12, y + 7, TEXT_COLOR, false);
            AllGuiTextures.THRESHOLD_SWITCH_MISC_INPUTS.render(graphics, x + 68, y);
        }
    }

    private Component label(Field field) {
        if(field == Field.ON && mode == PulseMode.DELAY) return Component.translatable("extra_gauges.gui.pulse_panel.delay");
        return Component.translatable("extra_gauges.gui.pulse_panel." + field.name().toLowerCase(Locale.ROOT));
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        if(isOverRow(guiTop + 20, mouseX, mouseY)) {
            graphics.renderComponentTooltip(font, List.of(mode.getHint(),
                    Component.translatable("extra_gauges.gui.led_panel.mode.hint").withStyle(ChatFormatting.DARK_GRAY)), mouseX, mouseY);
            return;
        }
        for(int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            if(row.field() == Field.REPEATS || !isOverRow(rowY(i), mouseX, mouseY)) continue;
            graphics.renderTooltip(font, Component.translatable("extra_gauges.gui.pulse_panel.ticks",
                    parse(row), String.format(Locale.ROOT, "%.2f", parse(row) / 20f)), mouseX, mouseY);
        }
    }

    private boolean isOverRow(int y, double mouseX, double mouseY) {
        int x = guiLeft + 68;
        return mouseX >= x && mouseX < x + 115 && mouseY >= y && mouseY < y + 22;
    }

    private void cycleMode(int direction) {
        PulseMode[] modes = PulseMode.values();
        storeRows();
        rows.clear();
        mode = modes[Math.floorMod(mode.ordinal() + direction, modes.length)];
        if(minecraft != null) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
        init();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if(isOverRow(guiTop + 20, mouseX, mouseY) && (button == 0 || button == 1)) {
            cycleMode(button == 0 ? 1 : -1);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if(scrollY != 0 && isOverRow(guiTop + 20, mouseX, mouseY)) {
            cycleMode(scrollY > 0 ? -1 : 1);
            return true;
        }
        for(int i = 0; i < rows.size(); i++) {
            if(scrollY == 0 || !isOverRow(rowY(i), mouseX, mouseY)) continue;
            Row row = rows.get(i);
            int step = Screen.hasControlDown() ? 100 : Screen.hasShiftDown() ? 10 : 1;
            row.box().setValue(String.valueOf(Mth.clamp(parse(row) + (int) Math.signum(scrollY) * step, 1, row.field().max())));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onConfirm() {
        storeRows();
        CatnipServices.NETWORK.sendToServer(new PulsePanelUpdatePacket(behaviour.getPanelPosition(), mode.ordinal(), values[0], values[1], values[2]));
        super.onConfirm();
    }
}
