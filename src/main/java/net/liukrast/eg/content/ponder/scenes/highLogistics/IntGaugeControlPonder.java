package net.liukrast.eg.content.ponder.scenes.highLogistics;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.liukrast.deployer.lib.helper.ponder.Ponder;
import net.liukrast.eg.content.logistics.link.IntSelectorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.*;
import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.Gauge.*;
import static net.liukrast.eg.content.ponder.GaugeSceneHelpers.*;

/**
 * An Integer Gauge placed on a kinetic block it controls. Both schematics share the layout: the controlled block at
 * (2, 1, 1) with the gauge on its north face, an Integer Selector at (4, 1, 0) and a belt feeding rotation from the east,
 * outside the 5x5 base plate
 */
public abstract class IntGaugeControlPonder implements Ponder {
    protected static final BlockPos CONTROLLED = new BlockPos(2, 1, 1);
    protected static final FactoryPanelPosition GAUGE = new FactoryPanelPosition(new BlockPos(2, 1, 0), FactoryPanelBlock.PanelSlot.TOP_RIGHT);
    protected static final BlockPos SELECTOR = new BlockPos(4, 1, 0);
    protected static final int INPUT_SPEED = 32;

    protected abstract String id();

    /** Shows the blocks around the controlled one, after the input */
    protected abstract void showMachine(CreateSceneBuilder scene, SceneBuildingUtil util);

    /** Applies a new gauge value to the machine, idling while it reacts */
    protected abstract void apply(CreateSceneBuilder scene, SceneBuildingUtil util, int previous, int value);

    /** The values set on the selector, in order */
    protected abstract int[] values();

    protected abstract String unit();

    @Override
    public String getSchematicPath() {
        return "high_logistics/" + id();
    }

    @Override
    public void create(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = simpleInit(builder, util, id(), 5);
        removePanelConnections(scene, GAUGE);

        Selection input = util.select().fromTo(5, 1, 1, 3, 1, 1).add(util.select().position(5, 0, 1));
        scene.world().setKineticSpeed(input, INPUT_SPEED);
        scene.world().showSection(input, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(CONTROLLED), Direction.DOWN);
        scene.idle(5);
        showMachine(scene, util);
        scene.idle(20);

        scene.world().showSection(util.select().position(GAUGE.pos()), Direction.SOUTH);
        scene.idle(20);
        displayText(scene, GAUGE, Direction.NORTH, 70, true);
        displayText(scene, GAUGE, Direction.NORTH, 50, false);

        scene.world().showSection(util.select().position(SELECTOR), Direction.SOUTH);
        scene.idle(20);
        displayText(scene, SELECTOR, 60, true);
        addPanelConnection(scene, GAUGE, new FactoryPanelPosition(SELECTOR, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        scene.idle(20);

        int previous = 0;
        int[] values = values();
        for(int i = 0; i < values.length; i++) {
            int value = values[i];
            scene.overlay().showControls(SELECTOR.getCenter(), Pointing.DOWN, 30).rightClick()
                    .showing(createComponent(Component.literal(value + unit())));
            scene.world().modifyBlockEntityNBT(util.select().position(SELECTOR), IntSelectorBlockEntity.class, tag -> tag.putInt("ScrollValue", value));
            scene.idle(20);
            modifySlot(scene, GAUGE, tag -> tag.putInt("Count", value));
            apply(scene, util, previous, value);
            if(i == 0) displayText(scene, GAUGE, Direction.NORTH, 70, false);
            previous = value;
        }
        scene.idle(20);
    }
}
