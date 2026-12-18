package net.liukrast.eg.content.logistics.board;

import net.liukrast.eg.mixinExtension.TextShadowToggle;
import net.liukrast.deployer.lib.network.Network;
import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.platform.CatnipServices;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnection;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.screen.BasicPanelScreen;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.api.ExpressionFunctions;
import net.liukrast.eg.networking.ExpressionPanelUpdatePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ExpressionPanelScreen extends BasicPanelScreen<ExpressionPanelBehaviour> {
    public static final ResourceLocation TEXTURE = ExtraGauges.CONSTANTS.id("textures/gui/expression_gauge.png");

    private EditBox expressionBox;
    private final char[] variables;
    /** Source of each variable, same order as {@link #variables}: tooltip lines shown when hovering its letter */
    private final List<List<Component>> variableTooltips = new ArrayList<>();
    private static final DecimalFormat VALUE_FORMAT = new DecimalFormat("0.##");
    private String error = null;

    public ExpressionPanelScreen(ExpressionPanelBehaviour behaviour) {
        super(behaviour);
        variables = behaviour.getInputs();
        collectVariableSources();
    }

    private void collectVariableSources() {
        variableTooltips.clear();
        var inputs = behaviour.getAllValuesWithSource(DeployerPanelConnections.NUMBERS.get());
        if(inputs == null) return;
        var level = net.minecraft.client.Minecraft.getInstance().level;
        for(var input : inputs) {
            char letter = (char)('a' + input.connection().amount);
            List<Component> lines = new ArrayList<>();
            lines.add(Component.literal(String.valueOf(letter)).withStyle(BaseConfigScreen.COLOR_TITLE_C.asStyle()));
            lines.add(sourceName(level, input.connection()).copy().withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("expression_gauge.variable.value", VALUE_FORMAT.format(input.value())).withStyle(ChatFormatting.DARK_GRAY));
            variableTooltips.add(lines);
        }
    }

    private static Component sourceName(net.minecraft.client.multiplayer.ClientLevel level, FactoryPanelConnection connection) {
        if(level == null) return Component.empty();
        FactoryPanelBehaviour source = FactoryPanelBehaviour.at(level, connection.from);
        if(source instanceof AbstractPanelBehaviour panel) return panel.getPanelName();
        if(source != null && !source.getFilter().isEmpty()) return source.getFilter().getHoverName();
        if(source != null) return com.simibubi.create.AllBlocks.FACTORY_GAUGE.get().getName();
        return level.getBlockState(connection.from.pos()).getBlock().getName();
    }

    private int variableAt(double mouseX, double mouseY) {
        int y = guiTop + 70;
        if(mouseY < y || mouseY > y + 16) return -1;
        for(int i = 0; i < variables.length; i++) {
            int x = guiLeft + 68 + i * 12;
            if(mouseX >= x && mouseX <= x + 10) return i;
        }
        return -1;
    }

    @Override
    protected void init() {
        super.init();
        int x = guiLeft;
        int y = guiTop;
        String oldOrDefault = expressionBox == null ? behaviour.getExpression() : expressionBox.getValue();
        int oldCursor = expressionBox == null ? -1 : expressionBox.getCursorPosition();
        expressionBox = new EditBox(font, x+39, y+54, 130, 20, Component.empty());
        expressionBox.setMaxLength(128);
        expressionBox.setValue(oldOrDefault);
        if(oldCursor >= 0) expressionBox.setCursorPosition(oldCursor);
        expressionBox.setTextColor(0xFF545454);
        TextShadowToggle.set(expressionBox, false);
        expressionBox.setBordered(false);
        expressionBox.setResponder(str -> evaluateExpression());
        addRenderableWidget(expressionBox);
        evaluateExpression();
    }

    public void evaluateExpression() {
        if(expressionBox == null) return;
        try {
            Map<String, Double> variables = IntStream.range(0, this.variables.length)
                    .mapToObj(i -> this.variables[i])
                    .collect(Collectors.toMap(
                            i -> "" + i,
                            i -> 1d
                    ));
            Expression expression = new ExpressionBuilder(expressionBox.getValue())
                    .variables(variables.keySet())
                    .functions(functionSet().functions())
                    .build();

            variables.forEach(expression::setVariable);

            if(expression.validate().isValid()) {
                expression.evaluate();
                error = null;
            }
        } catch (Exception e) {
            this.error = e.getMessage();
        }

    }

    @Override
    protected void renderWindow(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.renderWindow(graphics, mouseX, mouseY, partialTicks);
        graphics.blit(TEXTURE, guiLeft + 4, guiTop + 17, 0, 0, 184, 26);
        graphics.blit(TEXTURE, guiLeft + 13, guiTop + 43, 0, 26, 159, 27);
        graphics.blit(TEXTURE, guiLeft + 13, guiTop + 70, 0, 53, 54, 17);
        graphics.drawString(font, "variables:", guiLeft + 16, guiTop + 73, 0xb57074, false);
        for(int i = 0; i < variables.length; i++) {
            graphics.blit(TEXTURE, guiLeft + 68 + i*12, guiTop + 70, 55, 53, 11, 17);
            graphics.drawString(font, ""+variables[i], guiLeft + 71 + i*12, guiTop + 73, 0xb57074, false);
        }
        boolean h = isOverInfo(mouseX, mouseY);
        graphics.blit(TEXTURE, guiLeft + 68 + variables.length*12, guiTop + 70, 67, h ? 69 : 56, 10, 12);
        if(h)
            graphics.renderTooltip(font, List.of(
                    Component.translatable("expression_gauge.info.title").withStyle(BaseConfigScreen.COLOR_TITLE_C.asStyle()),
                    Component.translatable("expression_gauge.info.line_1").withStyle(ChatFormatting.DARK_GRAY),
                    Component.translatable("expression_gauge.info.line_2").withStyle(ChatFormatting.DARK_GRAY),
                    Component.translatable("expression_gauge.info.line_3").withStyle(ChatFormatting.DARK_GRAY),
                    Component.translatable("expression_gauge.info.open_index").withStyle(ChatFormatting.GOLD)
            ), Optional.empty(), mouseX, mouseY);
        int hovered = variableAt(mouseX, mouseY);
        if(hovered >= 0 && hovered < variableTooltips.size())
            graphics.renderComponentTooltip(font, variableTooltips.get(hovered), mouseX, mouseY);

        // Render error
        if (error == null) return;

        int maxBodyWidth = 178;
        var bodyLines = this.font.split(Component.literal(error), maxBodyWidth);

        if (bodyLines.size() > 2) {
            graphics.drawString(font, bodyLines.get(0), guiLeft + 9, guiTop + 20, 0x722c4b, false);

            String firstLine = font.substrByWidth(FormattedText.of(error), maxBodyWidth).getString();
            String remaining = error.substring(firstLine.length()).stripLeading();

            int ellipsisWidth = font.width("...");
            String secondLine = font.substrByWidth(FormattedText.of(remaining), maxBodyWidth - ellipsisWidth).getString() + "...";
            graphics.drawString(font, secondLine, guiLeft + 9, guiTop + 20 + font.lineHeight, 0x722c4b, false);

        } else {
            for (int i = 0; i < Math.min(bodyLines.size(), 2); i++) {
                graphics.drawString(font, bodyLines.get(i), guiLeft + 9, guiTop + 20 + i * font.lineHeight, 0x722c4b, false);
            }
        }
    }

    public ExpressionFunctions.FunctionSet functionSet() {
        return minecraft != null && minecraft.level != null
                ? ExpressionFunctions.get(minecraft.level.registryAccess())
                : ExpressionFunctions.withoutDatapacks();
    }

    private boolean isOverInfo(double mouseX, double mouseY) {
        int x = guiLeft + 68 + variables.length * 12;
        int y = guiTop + 70;
        return mouseX >= x && mouseX <= x + 10 && mouseY >= y && mouseY <= y + 10;
    }

    public void insertFunction(String name) {
        if(expressionBox != null) expressionBox.insertText(name + "(");
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if(button == 0 && isOverInfo(mouseX, mouseY)) {
            if(minecraft != null) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
            ScreenOpener.open(new FunctionIndexScreen(this));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public int getWindowHeight() {
        return 100;
    }

    @Override
    public int getWindowWidth() {
        return 86;
    }

    @Override
    public void onConfirm() {
        Network.sendToServer(new ExpressionPanelUpdatePacket(behaviour.getPanelPosition(), expressionBox.getValue()));
        super.onConfirm();
    }
}
