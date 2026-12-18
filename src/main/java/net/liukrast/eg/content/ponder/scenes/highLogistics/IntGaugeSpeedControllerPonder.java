package net.liukrast.eg.content.ponder.scenes.highLogistics;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;

public class IntGaugeSpeedControllerPonder extends IntGaugeControlPonder {
    @Override
    protected String id() {
        return "integer_gauge_speed_controller";
    }

    @Override
    protected void showMachine(CreateSceneBuilder scene, SceneBuildingUtil util) {
        scene.world().setKineticSpeed(util.select().position(CONTROLLED), INPUT_SPEED);
        scene.world().setKineticSpeed(output(util), 0);
        scene.world().showSection(output(util).add(util.select().position(2, 1, 2)), Direction.DOWN);
    }

    @Override
    protected void apply(CreateSceneBuilder scene, SceneBuildingUtil util, int previous, int value) {
        scene.world().setKineticSpeed(output(util), value);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 2, 1));
        scene.idle(40);
    }

    @Override
    protected int[] values() {
        return new int[]{64, -32};
    }

    @Override
    protected String unit() {
        return "";
    }

    private static net.createmod.ponder.api.scene.Selection output(SceneBuildingUtil util) {
        return util.select().fromTo(2, 2, 1, 2, 2, 2);
    }
}
