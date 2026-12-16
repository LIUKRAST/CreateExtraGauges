package net.liukrast.eg.content.ponder.scenes.highLogistics;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.foundation.gui.AllIcons;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;
import net.liukrast.deployer.lib.helper.ponder.Ponder;
import net.liukrast.eg.content.logistics.link.RoseQuartzPortBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.*;
import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.Gauge.*;
import static net.liukrast.eg.content.ponder.GaugeSceneHelpers.*;

public class ThresholdGaugePonder implements Ponder {
    @Override
    public String getSchematicPath() {
        return "high_logistics/threshold_gauge";
    }

    @Override
    public void create(SceneBuilder builder, SceneBuildingUtil util) {
        var scene = simpleInit(builder, util, "threshold_gauge", 9);
        scene.addInstruction(new RotateSceneInstruction(30, 100, true));
        scene.world().showIndependentSection(util.select().fromTo(1, 3, 8, 1, 1, 0), Direction.DOWN);
        scene.idle(35);

        var gauge = new FactoryPanelPosition(util.grid().at(2, 2, 4), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        var selector = util.grid().at(2, 2, 7);
        var port = util.grid().at(2, 3, 1);
        var nixie = util.grid().at(1, 4, 1);

        scene.world().showIndependentSection(util.select().position(gauge.pos()), Direction.WEST);
        scene.idle(40);
        displayText(scene, gauge, Direction.EAST, 80, false);

        scene.world().showIndependentSection(util.select().position(selector), Direction.WEST);
        scene.idle(30);
        displayText(scene, selector, 60, true);
        addPanelConnection(scene, gauge, new FactoryPanelPosition(selector, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        scene.idle(30);

        scene.world().showIndependentSection(util.select().position(port), Direction.WEST);
        scene.idle(5);
        scene.world().showIndependentSection(util.select().position(nixie), Direction.DOWN);
        scene.idle(30);
        displayText(scene, port, 70, true);
        addPanelConnection(scene, gauge, new FactoryPanelPosition(port, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        scene.idle(30);

        displayText(scene, gauge, Direction.EAST, 70, true);
        scene.overlay().showControls(gauge.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 30).showing(createComponent(Component.literal("10")));
        scene.idle(40);
        scene.overlay().showControls(gauge.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 30).showing(createComponent(Component.literal("40")));
        modifySlot(scene, gauge, tag -> {
            tag.putFloat("Min", 10);
            tag.putFloat("Max", 40);
        });
        scene.idle(40);

        scene.addKeyframe();
        input(scene, gauge, selector, port, nixie, 5, 0);
        displayText(scene, gauge, Direction.EAST, 60, false);
        input(scene, gauge, selector, port, nixie, 25, 8);
        displayText(scene, gauge, Direction.EAST, 60, false);
        input(scene, gauge, selector, port, nixie, 40, 15);
        displayText(scene, gauge, Direction.EAST, 60, false);

        displayText(scene, gauge, Direction.EAST, 70, true);
        scene.overlay().showControls(gauge.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 30).showing(AllIcons.I_FLIP);
        scene.idle(20);
        modifySlot(scene, gauge, tag -> tag.putBoolean("Inverted", true));
        output(scene, gauge, port, nixie, 0);
        scene.idle(40);
        displayText(scene, gauge, Direction.EAST, 60, false);
        input(scene, gauge, selector, port, nixie, 10, 15);
        scene.idle(30);
    }

    private static void input(SceneBuilder scene, FactoryPanelPosition gauge, BlockPos selector, BlockPos port, BlockPos nixie, int value, int result) {
        scene.overlay().showControls(selector.getCenter(), Pointing.DOWN, 30).showing(createComponent(Component.literal(String.valueOf(value))));
        scene.effects().indicateRedstone(selector);
        modifySlot(scene, gauge, tag -> tag.putFloat("Input", value));
        scene.idle(15);
        output(scene, gauge, port, nixie, result);
        scene.idle(25);
    }

    private static void output(SceneBuilder scene, FactoryPanelPosition gauge, BlockPos port, BlockPos nixie, int result) {
        modifySlot(scene, gauge, tag -> tag.putInt("Output", result));
        scene.world().modifyBlock(port, state -> state.setValue(RoseQuartzPortBlock.POWER, result), false);
        setNixieTubeText(scene, nixie, Component.literal(String.valueOf(result)), 1, Direction.NORTH);
    }
}
