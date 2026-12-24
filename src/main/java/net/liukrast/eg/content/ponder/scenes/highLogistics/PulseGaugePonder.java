package net.liukrast.eg.content.ponder.scenes.highLogistics;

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

public class PulseGaugePonder implements Ponder {
    @Override
    public String getSchematicPath() {
        return "high_logistics/pulse_gauge";
    }

    @Override
    public void create(SceneBuilder builder, SceneBuildingUtil util) {
        var scene = simpleInit(builder, util, "pulse_gauge", 9);
        scene.addInstruction(new RotateSceneInstruction(30, 100, true));
        scene.world().showIndependentSection(util.select().fromTo(1, 3, 8, 1, 1, 0), Direction.DOWN);
        scene.idle(35);

        var lever = util.grid().at(2, 2, 7);
        var pulse = new FactoryPanelPosition(util.grid().at(2, 2, 4), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        var light = new FactoryPanelPosition(util.grid().at(2, 2, 2), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        var button = new FactoryPanelPosition(util.grid().at(2, 3, 4), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        var buttonLight = new FactoryPanelPosition(util.grid().at(2, 3, 2), FactoryPanelBlock.PanelSlot.TOP_LEFT);

        scene.world().showIndependentSection(util.select().position(pulse.pos()), Direction.WEST);
        scene.idle(30);
        displayText(scene, pulse, Direction.EAST, 70, false);
        scene.world().showIndependentSection(util.select().position(lever), Direction.WEST);
        scene.idle(5);
        scene.world().showIndependentSection(util.select().position(light.pos()), Direction.WEST);
        scene.idle(20);
        addPanelConnection(scene, pulse, new FactoryPanelPosition(lever, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        scene.idle(10);
        addPanelConnection(scene, light, pulse);
        scene.idle(20);

        displayText(scene, pulse, Direction.EAST, 80, true);
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        for(int i = 0; i < 3; i++) blink(scene, pulse, light, 12, 12);
        scene.idle(20);

        displayText(scene, pulse, Direction.EAST, 80, true);
        for(int i = 0; i < 4; i++) blink(scene, pulse, light, 10, 10);
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        scene.idle(30);

        displayText(scene, pulse, Direction.EAST, 70, true);
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        scene.idle(30);
        setSignal(scene, pulse, light, true);
        scene.idle(30);
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        scene.idle(30);
        setSignal(scene, pulse, light, false);
        scene.idle(20);
        displayText(scene, pulse, Direction.EAST, 70, false);

        scene.world().showIndependentSection(util.select().position(button.pos()), Direction.WEST);
        scene.idle(5);
        scene.world().showIndependentSection(util.select().position(buttonLight.pos()), Direction.WEST);
        scene.idle(20);
        addPanelConnection(scene, buttonLight, button);
        scene.idle(20);
        displayText(scene, button, Direction.EAST, 80, true);
        scene.overlay().showControls(getGaugeWorldCenter(button, Direction.EAST), Pointing.DOWN, 30).rightClick();
        scene.idle(10);
        setSignal(scene, button, buttonLight, true);
        scene.idle(40);
        displayText(scene, button, Direction.EAST, 80, false);
        scene.overlay().showControls(getGaugeWorldCenter(button, Direction.EAST), Pointing.DOWN, 40).rightClick().whileSneaking();
        scene.idle(60);
    }

    private static void setSignal(SceneBuilder scene, FactoryPanelPosition gauge, FactoryPanelPosition light, boolean on) {
        modifySlot(scene, gauge, tag -> tag.putBoolean("Output", on));
        setLed(scene, light, on ? 0x00AA00 : 0x000000);
    }

    private static void blink(SceneBuilder scene, FactoryPanelPosition gauge, FactoryPanelPosition light, int on, int off) {
        setSignal(scene, gauge, light, true);
        scene.idle(on);
        setSignal(scene, gauge, light, false);
        scene.idle(off);
    }
}
