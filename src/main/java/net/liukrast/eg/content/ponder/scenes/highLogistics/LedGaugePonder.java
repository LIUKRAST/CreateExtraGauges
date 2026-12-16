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

public class LedGaugePonder implements Ponder {
    @Override
    public String getSchematicPath() {
        return "high_logistics/led_gauge";
    }

    @Override
    public void create(SceneBuilder builder, SceneBuildingUtil util) {
        var scene = simpleInit(builder, util, "led_gauge", 9);
        scene.addInstruction(new RotateSceneInstruction(30, 100, true));
        scene.world().showIndependentSection(util.select().fromTo(1, 3, 8, 1, 1, 0), Direction.DOWN);
        scene.idle(35);

        var onOff = new FactoryPanelPosition(util.grid().at(2, 3, 4), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        var lever = util.grid().at(2, 3, 7);
        var states = new FactoryPanelPosition(util.grid().at(2, 2, 4), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        var selector = util.grid().at(2, 2, 7);
        var expression = new FactoryPanelPosition(util.grid().at(2, 3, 2), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        var rgb = new FactoryPanelPosition(util.grid().at(2, 2, 2), FactoryPanelBlock.PanelSlot.TOP_LEFT);

        scene.world().showIndependentSection(util.select().position(onOff.pos()), Direction.WEST);
        scene.idle(40);
        displayText(scene, onOff, Direction.EAST, 70, false);

        scene.world().showIndependentSection(util.select().position(lever), Direction.WEST);
        scene.idle(20);
        addPanelConnection(scene, onOff, new FactoryPanelPosition(lever, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        scene.idle(20);
        displayText(scene, onOff, Direction.EAST, 80, true);
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        setLed(scene, onOff, 0x33DD33);
        scene.idle(40);
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        setLed(scene, onOff, 0x000000);
        scene.idle(40);

        scene.world().showIndependentSection(util.select().position(states.pos()), Direction.WEST);
        scene.idle(5);
        scene.world().showIndependentSection(util.select().position(selector), Direction.WEST);
        scene.idle(30);
        displayText(scene, states, Direction.EAST, 60, true);
        scene.overlay().showControls(states.pos().getCenter().add(0, -0.25, 0), Pointing.DOWN, 40).rightClick();
        scene.idle(50);

        addPanelConnection(scene, states, new FactoryPanelPosition(selector, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        scene.idle(20);
        displayText(scene, states, Direction.EAST, 70, false);
        state(scene, states, selector, 1, 0x33DD33);
        state(scene, states, selector, 2, 0xFFAA00);
        state(scene, states, selector, 3, 0xFF2222);
        displayText(scene, states, Direction.EAST, 60, false);

        scene.world().showIndependentSection(util.select().position(rgb.pos()), Direction.WEST);
        scene.idle(5);
        scene.world().showIndependentSection(util.select().position(expression.pos()), Direction.WEST);
        scene.idle(30);
        displayText(scene, rgb, Direction.EAST, 70, true);
        addPanelConnection(scene, rgb, expression);
        scene.idle(20);
        displayText(scene, expression, Direction.EAST, 80, false);
        scene.overlay().showControls(expression.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 50).showing(createComponent(Component.literal("rgb(255, 128, 0)")));
        scene.idle(20);
        setLed(scene, rgb, 0xFF8000);
        scene.idle(60);
    }

    private static void state(SceneBuilder scene, FactoryPanelPosition gauge, BlockPos selector, int value, int color) {
        scene.overlay().showControls(selector.getCenter(), Pointing.DOWN, 25).showing(createComponent(Component.literal(String.valueOf(value))));
        scene.effects().indicateRedstone(selector);
        setLed(scene, gauge, color);
        scene.idle(35);
    }
}
