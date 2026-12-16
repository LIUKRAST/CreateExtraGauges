package net.liukrast.eg.content.ponder.scenes.highLogistics;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;
import net.liukrast.deployer.lib.helper.ponder.Ponder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.*;
import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.Gauge.*;
import static net.liukrast.eg.content.ponder.GaugeSceneHelpers.*;

public class DialGaugePonder implements Ponder {
    @Override
    public String getSchematicPath() {
        return "high_logistics/dial_gauge";
    }

    @Override
    public void create(SceneBuilder builder, SceneBuildingUtil util) {
        var scene = simpleInit(builder, util, "dial_gauge", 9);
        scene.addInstruction(new RotateSceneInstruction(30, 100, true));
        scene.world().showIndependentSection(util.select().fromTo(1, 3, 8, 1, 1, 0), Direction.DOWN);
        scene.idle(35);

        var gauge = new FactoryPanelPosition(util.grid().at(2, 2, 4), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        var selector = util.grid().at(2, 2, 7);

        scene.world().showIndependentSection(util.select().position(gauge.pos()), Direction.WEST);
        scene.idle(40);
        displayText(scene, gauge, Direction.EAST, 70, false);

        scene.world().showIndependentSection(util.select().position(selector), Direction.WEST);
        scene.idle(30);
        displayText(scene, selector, 60, true);
        addPanelConnection(scene, gauge, new FactoryPanelPosition(selector, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        scene.idle(30);

        displayText(scene, gauge, Direction.EAST, 70, true);
        scene.overlay().showControls(gauge.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 30).showing(createComponent(Component.literal("0")));
        scene.idle(40);
        scene.overlay().showControls(gauge.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 30).showing(createComponent(Component.literal("100")));
        scene.idle(40);

        scene.addKeyframe();
        value(scene, gauge, selector, 25);
        displayText(scene, gauge, Direction.EAST, 70, false);
        value(scene, gauge, selector, 75);
        scene.idle(20);

        value(scene, gauge, selector, 150);
        displayText(scene, gauge, Direction.EAST, 70, true);
        value(scene, gauge, selector, 50);

        displayText(scene, gauge, Direction.EAST, 70, true);
        scene.idle(20);
    }

    private static void value(SceneBuilder scene, FactoryPanelPosition gauge, BlockPos selector, int value) {
        scene.overlay().showControls(selector.getCenter(), Pointing.DOWN, 30).showing(createComponent(Component.literal(String.valueOf(value))));
        scene.effects().indicateRedstone(selector);
        modifySlot(scene, gauge, tag -> tag.putFloat("Value", value));
        scene.idle(40);
    }
}
