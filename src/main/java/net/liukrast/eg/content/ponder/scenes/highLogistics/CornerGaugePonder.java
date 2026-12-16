package net.liukrast.eg.content.ponder.scenes.highLogistics;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;
import net.liukrast.deployer.lib.helper.ponder.Ponder;
import net.minecraft.core.Direction;

import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.*;
import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.Gauge.*;
import static net.liukrast.eg.content.ponder.GaugeSceneHelpers.*;

public class CornerGaugePonder implements Ponder {
    @Override
    public String getSchematicPath() {
        return "high_logistics/corner_gauge";
    }

    @Override
    public void create(SceneBuilder builder, SceneBuildingUtil util) {
        var scene = simpleInit(builder, util, "corner_gauge", 9);
        scene.addInstruction(new RotateSceneInstruction(-45, 305, false));
        scene.world().showIndependentSection(util.select().fromTo(1, 1, 0, 1, 3, 5), Direction.DOWN);
        scene.idle(35);

        var lever = util.grid().at(6, 1, 3);
        var floor = new FactoryPanelPosition(util.grid().at(2, 1, 3), FactoryPanelBlock.PanelSlot.TOP_RIGHT);
        var wall = new FactoryPanelPosition(util.grid().at(2, 2, 3), FactoryPanelBlock.PanelSlot.BOTTOM_LEFT);
        var outer = new FactoryPanelPosition(util.grid().at(2, 3, 5), FactoryPanelBlock.PanelSlot.BOTTOM_LEFT);
        var side = new FactoryPanelPosition(util.grid().at(1, 3, 6), FactoryPanelBlock.PanelSlot.BOTTOM_RIGHT);
        var led = new FactoryPanelPosition(util.grid().at(1, 2, 6), FactoryPanelBlock.PanelSlot.TOP_LEFT);

        displayText(scene, util.grid().at(2, 2, 3), 80, false);

        scene.world().showIndependentSection(util.select().position(floor.pos()), Direction.DOWN);
        scene.idle(30);
        displayText(scene, floor, Direction.UP, 60, true);
        scene.world().showIndependentSection(util.select().position(wall.pos()), Direction.WEST);
        scene.idle(30);
        displayText(scene, wall, Direction.EAST, 60, false);

        scene.world().showIndependentSection(util.select().position(outer.pos()), Direction.WEST);
        scene.idle(20);
        scene.world().showIndependentSection(util.select().position(side.pos()), Direction.NORTH);
        scene.idle(30);
        displayText(scene, side, Direction.SOUTH, 80, true);

        scene.world().showIndependentSection(util.select().position(lever), Direction.DOWN);
        scene.idle(5);
        scene.world().showIndependentSection(util.select().position(led.pos()), Direction.NORTH);
        scene.idle(30);
        displayText(scene, floor, Direction.UP, 60, true);
        addPanelConnection(scene, floor, new FactoryPanelPosition(lever, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        scene.idle(20);
        addPanelConnection(scene, outer, wall);
        scene.idle(20);
        addPanelConnection(scene, led, side);
        scene.idle(30);

        scene.addKeyframe();
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        setLed(scene, led, 0x00AA00);
        scene.idle(20);
        displayText(scene, led, Direction.SOUTH, 70, false);
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        setLed(scene, led, 0x000000);
        scene.idle(30);

        displayText(scene, outer, Direction.EAST, 80, true);
        scene.overlay().showControls(outer.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 40).rightClick().withItem(AllItems.WRENCH.asStack());
        scene.idle(50);
    }
}
