package net.liukrast.eg.content.logistics.board;

import com.simibubi.create.api.equipment.goggles.IHaveHoveringInformation;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.liukrast.deployer.lib.DeployerClient;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.content.logistics.board.comparator.ComparatorPanelBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;

public class ShowSourceIdOverlay implements IHaveHoveringInformation {
    @Override
    public boolean addToTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        if(DeployerClient.SELECTED_CONNECTION == null) return false;
        assert Minecraft.getInstance().level != null;
        var fpb = FactoryPanelBehaviour.at(Minecraft.getInstance().level, DeployerClient.SELECTED_SOURCE);
        if(!(fpb instanceof ComparatorPanelBehaviour comp && comp.advanced) && !(fpb instanceof ExpressionPanelBehaviour) && !(fpb instanceof StringPanelBehaviour)) return false;
        ExtraGauges.CONSTANTS.translate("gui.variable_connection.info_header")
                .color(BaseConfigScreen.COLOR_TITLE_A)
                .forGoggles(tooltip);
        ExtraGauges.CONSTANTS.translate("gui.variable_connection.name")
                .style(ChatFormatting.GRAY)
                .add(ExtraGauges.CONSTANTS.langBuilder()
                        .add(Component.literal(" " + (char)('a' + DeployerClient.SELECTED_CONNECTION.amount)))
                        .color(BaseConfigScreen.COLOR_TITLE_C)
                )
                .forGoggles(tooltip);
        var source = FactoryPanelBehaviour.at(Minecraft.getInstance().level, DeployerClient.SELECTED_CONNECTION.from);
        if(source instanceof AbstractPanelBehaviour panel && panel.hasCustomName())
            ExtraGauges.CONSTANTS.translate("gui.variable_connection.source")
                    .style(ChatFormatting.GRAY)
                    .add(ExtraGauges.CONSTANTS.langBuilder()
                            .add(Component.literal(" ").append(panel.getPanelName()))
                            .color(BaseConfigScreen.COLOR_TITLE_C)
                    )
                    .forGoggles(tooltip);
        return true;
    }
}
