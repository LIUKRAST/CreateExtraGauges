package net.liukrast.eg.content.logistics.board;

import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.api.ExpressionFunctions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class FunctionIndexScreen extends Screen {
    public static final ResourceLocation TEXTURE = ExtraGauges.CONSTANTS.id("textures/gui/function_index.png");

    private static final int WIDTH = 206;
    private static final int HEIGHT = 236;
    private static final int CONTENT_X = 14;
    private static final int CONTENT_WIDTH = 178;
    private static final int CONTENT_TOP = 44;
    private static final int CONTENT_BOTTOM = 206;
    private static final int FOOTER_Y = 212;
    private static final int GAP = 4;

    private static final int SIGNATURE_COLOR = 0x2F5F9E;
    private static final int TEXT_COLOR = 0x6E6A66;
    private static final int HINT_COLOR = 0x9A958F;
    private static final int HOVER_COLOR = 0x1A2F5F9E;

    private record Block(@Nullable ExpressionFunctions.Entry entry, List<FormattedCharSequence> lines, List<Integer> colors) {
        int height() {
            return lines.size() * 9;
        }
    }

    private final ExpressionPanelScreen parent;
    private final List<List<Block>> pages = new ArrayList<>();
    private int page;

    public FunctionIndexScreen(ExpressionPanelScreen parent) {
        super(Component.translatable("expression_gauge.function_index.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        pages.clear();
        List<Block> blocks = new ArrayList<>();

        List<FormattedCharSequence> intro = new ArrayList<>();
        intro.addAll(font.split(Component.translatable("expression_gauge.function_index.operators"), CONTENT_WIDTH));
        intro.addAll(font.split(Component.translatable("expression_gauge.function_index.hint"), CONTENT_WIDTH));
        blocks.add(new Block(null, intro, intro.stream().map(l -> HINT_COLOR).toList()));

        for(var entry : ExpressionFunctions.entries()) {
            List<FormattedCharSequence> lines = new ArrayList<>();
            List<Integer> colors = new ArrayList<>();
            lines.add(Component.literal(entry.signature()).getVisualOrderText());
            colors.add(SIGNATURE_COLOR);
            for(var line : font.split(Component.translatable(entry.descriptionKey()), CONTENT_WIDTH - 6)) {
                lines.add(line);
                colors.add(TEXT_COLOR);
            }
            blocks.add(new Block(entry, lines, colors));
        }

        List<Block> current = new ArrayList<>();
        int used = 0;
        for(Block block : blocks) {
            if(!current.isEmpty() && used + block.height() > CONTENT_BOTTOM - CONTENT_TOP) {
                pages.add(current);
                current = new ArrayList<>();
                used = 0;
            }
            current.add(block);
            used += block.height() + GAP;
        }
        if(!current.isEmpty()) pages.add(current);
        page = Math.clamp(page, 0, pages.size() - 1);
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int left = left();
        int top = top();
        graphics.blit(TEXTURE, left, top, 24, 19, WIDTH, HEIGHT);

        int y = top + CONTENT_TOP;
        for(Block block : pages.get(page)) {
            int x = left + CONTENT_X;
            if(block.entry() != null && isOver(mouseX, mouseY, x - 2, y - 1, CONTENT_WIDTH + 4, block.height() + 1))
                graphics.fill(x - 2, y - 1, x + CONTENT_WIDTH + 2, y + block.height(), HOVER_COLOR);
            for(int i = 0; i < block.lines().size(); i++) {
                int indent = block.entry() != null && i > 0 ? 6 : 0;
                graphics.drawString(font, block.lines().get(i), x + indent, y + i * 9, block.colors().get(i), false);
            }
            y += block.height() + GAP;
        }

        String pageText = (page + 1) + " / " + pages.size();
        graphics.drawString(font, pageText, left + (WIDTH - font.width(pageText)) / 2, top + FOOTER_Y, HINT_COLOR, false);
        if(page > 0)
            graphics.drawString(font, "<", left + CONTENT_X, top + FOOTER_Y, isOverPrevious(mouseX, mouseY) ? SIGNATURE_COLOR : HINT_COLOR, false);
        if(page < pages.size() - 1)
            graphics.drawString(font, ">", left + WIDTH - CONTENT_X - font.width(">"), top + FOOTER_Y, isOverNext(mouseX, mouseY) ? SIGNATURE_COLOR : HINT_COLOR, false);
    }

    private static boolean isOver(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    private boolean isOverPrevious(double mouseX, double mouseY) {
        return isOver(mouseX, mouseY, left() + CONTENT_X - 3, top() + FOOTER_Y - 3, 12, 14);
    }

    private boolean isOverNext(double mouseX, double mouseY) {
        return isOver(mouseX, mouseY, left() + WIDTH - CONTENT_X - 9, top() + FOOTER_Y - 3, 12, 14);
    }

    private void turnPage(int delta) {
        int next = Math.clamp(page + delta, 0, pages.size() - 1);
        if(next == page) return;
        page = next;
        playClick();
    }

    private void playClick() {
        if(minecraft != null)
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if(button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if(page > 0 && isOverPrevious(mouseX, mouseY)) {
            turnPage(-1);
            return true;
        }
        if(page < pages.size() - 1 && isOverNext(mouseX, mouseY)) {
            turnPage(1);
            return true;
        }
        int x = left() + CONTENT_X;
        int y = top() + CONTENT_TOP;
        for(Block block : pages.get(page)) {
            if(block.entry() != null && isOver(mouseX, mouseY, x - 2, y - 1, CONTENT_WIDTH + 4, block.height() + 1)) {
                playClick();
                parent.insertFunction(block.entry().name());
                onClose();
                return true;
            }
            y += block.height() + GAP;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if(scrollY != 0) turnPage(scrollY < 0 ? 1 : -1);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if(keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_PAGE_UP) {
            turnPage(-1);
            return true;
        }
        if(keyCode == GLFW.GLFW_KEY_RIGHT || keyCode == GLFW.GLFW_KEY_PAGE_DOWN) {
            turnPage(1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if(minecraft != null) minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
