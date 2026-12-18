package net.liukrast.eg.content.ponder.scenes.highLogistics;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public class IntGaugeSequencedGearshiftPonder extends IntGaugeControlPonder {
    private static final BlockPos BEARING = new BlockPos(1, 1, 1);
    /** Degrees turned per tick while the gearshift moves */
    private static final int DEGREES_PER_TICK = 3;
    private ElementLink<WorldSectionElement> contraption;

    @Override
    protected String id() {
        return "integer_gauge_sequenced_gearshift";
    }

    @Override
    protected void showMachine(CreateSceneBuilder scene, SceneBuildingUtil util) {
        scene.world().showSection(util.select().position(BEARING), Direction.DOWN);
        contraption = scene.world().showIndependentSection(util.select().fromTo(0, 1, 1, 0, 2, 1), Direction.DOWN);
        scene.world().configureCenterOfRotation(contraption, util.vector().centerOf(BEARING));
    }

    @Override
    protected void apply(CreateSceneBuilder scene, SceneBuildingUtil util, int previous, int value) {
        int degrees = value - previous;
        int duration = Math.max(1, Math.abs(degrees) / DEGREES_PER_TICK);
        var bearing = util.select().position(BEARING);
        scene.world().setKineticSpeed(bearing, Math.signum(degrees) * DEGREES_PER_TICK / 0.3f);
        scene.world().rotateBearing(BEARING, degrees, duration);
        scene.world().rotateSection(contraption, degrees, 0, 0, duration);
        scene.idle(duration);
        scene.world().setKineticSpeed(bearing, 0);
        scene.idle(20);
    }

    @Override
    protected int[] values() {
        return new int[]{90, 45};
    }

    @Override
    protected String unit() {
        return "°";
    }
}
