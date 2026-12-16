package net.liukrast.eg.content.ponder.scenes.highLogistics;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;
import net.liukrast.deployer.lib.helper.ponder.Ponder;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import java.util.List;

import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.*;
import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.Gauge.*;
import static net.liukrast.eg.content.ponder.GaugeSceneHelpers.*;

public class NixieGaugePonder implements Ponder {
    @Override
    public String getSchematicPath() {
        return "high_logistics/nixie_gauge";
    }

    @Override
    public void create(SceneBuilder builder, SceneBuildingUtil util) {
        var scene = simpleInit(builder, util, "nixie_gauge", 9);
        scene.addInstruction(new RotateSceneInstruction(30, 100, true));

        var first = util.grid().at(2, 3, 6);
        var second = util.grid().at(2, 3, 5);
        var third = util.grid().at(2, 3, 4);
        List<FactoryPanelPosition> row = List.of(
                new FactoryPanelPosition(first, FactoryPanelBlock.PanelSlot.TOP_LEFT),
                new FactoryPanelPosition(first, FactoryPanelBlock.PanelSlot.TOP_RIGHT),
                new FactoryPanelPosition(second, FactoryPanelBlock.PanelSlot.TOP_LEFT),
                new FactoryPanelPosition(second, FactoryPanelBlock.PanelSlot.TOP_RIGHT),
                new FactoryPanelPosition(third, FactoryPanelBlock.PanelSlot.TOP_LEFT),
                new FactoryPanelPosition(third, FactoryPanelBlock.PanelSlot.TOP_RIGHT)
        );
        var lone = new FactoryPanelPosition(first, FactoryPanelBlock.PanelSlot.BOTTOM_LEFT);
        var source = new FactoryPanelPosition(util.grid().at(2, 2, 2), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        var lever = util.grid().at(2, 2, 7);

        var loneVisible = panelToggle(scene, lone);
        loneVisible.accept(false);

        scene.world().showIndependentSection(util.select().fromTo(1, 3, 8, 1, 1, 0), Direction.DOWN);
        scene.idle(35);

        scene.world().showIndependentSection(util.select().position(first), Direction.WEST);
        scene.idle(40);
        displayText(scene, row.getFirst(), Direction.EAST, 70, false);

        scene.world().showIndependentSection(util.select().position(second), Direction.WEST);
        scene.idle(10);
        scene.world().showIndependentSection(util.select().position(third), Direction.WEST);
        scene.idle(30);
        displayText(scene, row.get(2), Direction.EAST, 70, true);

        scene.world().showIndependentSection(util.select().position(source.pos()), Direction.WEST);
        scene.idle(30);
        displayText(scene, source, Direction.EAST, 70, true);
        addPanelConnection(scene, row.getFirst(), source);
        scene.idle(30);
        scene.overlay().showControls(source.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 40).showing(createComponent(Component.literal("CREATE")));
        scene.idle(10);
        String word = "CREATE";
        for(int i = 0; i < row.size(); i++) {
            setGlyph(scene, row.get(i), String.valueOf(word.charAt(i)));
            scene.idle(3);
        }
        scene.idle(20);
        displayText(scene, row.get(2), Direction.EAST, 70, false);

        scene.addKeyframe();
        loneVisible.accept(true);
        scene.idle(30);
        displayText(scene, lone, Direction.EAST, 80, false);

        scene.world().showIndependentSection(util.select().position(lever), Direction.WEST);
        scene.idle(20);
        addPanelConnection(scene, lone, new FactoryPanelPosition(lever, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        setGlyph(scene, lone, "0");
        scene.idle(30);
        displayText(scene, lone, Direction.EAST, 60, true);
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        setGlyph(scene, lone, "1");
        scene.idle(40);
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        setGlyph(scene, lone, "0");
        scene.idle(40);
    }
}
