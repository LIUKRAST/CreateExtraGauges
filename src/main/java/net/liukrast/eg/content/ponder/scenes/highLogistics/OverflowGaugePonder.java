package net.liukrast.eg.content.ponder.scenes.highLogistics;

import net.liukrast.eg.registry.EGItems;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.box.PackageStyles;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;
import net.liukrast.deployer.lib.helper.ponder.Ponder;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.*;
import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.Gauge.*;
import static net.liukrast.eg.content.ponder.GaugeSceneHelpers.*;

public class OverflowGaugePonder implements Ponder {
    @Override
    public String getSchematicPath() {
        return "high_logistics/overflow_gauge";
    }

    @Override
    public void create(SceneBuilder builder, SceneBuildingUtil util) {
        var scene = simpleInit(builder, util, "overflow_gauge", 9);
        scene.addInstruction(new RotateSceneInstruction(30, 100, true));
        scene.world().showIndependentSection(util.select().fromTo(1, 3, 8, 1, 1, 0), Direction.DOWN);
        scene.idle(35);

        var gauge = new FactoryPanelPosition(util.grid().at(2, 2, 4), FactoryPanelBlock.PanelSlot.TOP_LEFT);
        var lever = util.grid().at(2, 2, 7);
        var barrel = util.grid().at(5, 1, 4);
        var packager = util.grid().at(5, 2, 4);
        var link = util.grid().at(6, 2, 4);
        ItemStack cobble = new ItemStack(Items.COBBLESTONE);

        modifySlot(scene, gauge, tag -> {
            tag.putInt("Stock", 40);
            tag.putString("Address", "");
        });

        scene.world().showIndependentSection(util.select().fromTo(barrel, packager), Direction.DOWN);
        scene.idle(10);
        scene.world().showIndependentSection(util.select().position(link), Direction.DOWN);
        scene.idle(30);

        scene.world().showIndependentSection(util.select().position(gauge.pos()), Direction.WEST);
        scene.idle(40);
        displayText(scene, gauge, Direction.EAST, 80, false);

        displayText(scene, link, 80, true);
        scene.overlay().showControls(link.getCenter().add(0, 0.25, 0), Pointing.DOWN, 40).rightClick().withItem(new ItemStack(EGItems.OVERFLOW_GAUGE.get()));
        scene.idle(50);

        displayText(scene, gauge, Direction.EAST, 60, true);
        scene.overlay().showControls(gauge.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 40).rightClick().withItem(cobble);
        scene.idle(10);
        setPanelItem(scene, gauge, cobble);
        scene.idle(40);

        displayText(scene, gauge, Direction.EAST, 90, true);
        scene.overlay().showControls(gauge.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 30).showing(createComponent(Component.literal("64")));
        scene.idle(40);
        scene.overlay().showControls(gauge.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 30).showing(createComponent(Component.literal("32")));
        scene.idle(40);
        scene.overlay().showControls(gauge.pos().getCenter().add(0, 0.5, 0), Pointing.DOWN, 30).showing(createComponent(Component.literal("Storage")));
        modifySlot(scene, gauge, tag -> tag.putString("Address", "Storage"));
        scene.idle(40);

        scene.addKeyframe();
        scene.overlay().showControls(barrel.getCenter().add(0, 0.5, 0), Pointing.DOWN, 40).withItem(cobble.copyWithCount(40));
        modifySlot(scene, gauge, tag -> tag.putInt("Stock", 80));
        scene.idle(20);
        displayText(scene, gauge, Direction.EAST, 70, false);
        modifySlot(scene, gauge, tag -> tag.putBoolean("Draining", true));
        scene.idle(10);

        ItemStack box = PackageStyles.getDefaultBox().copy();
        PackageItem.addAddress(box, "Storage");
        for(int stock = 72; stock >= 32; stock -= 8) {
            int left = stock;
            scene.world().modifyBlockEntity(packager, PackagerBlockEntity.class, be -> {
                be.animationTicks = PackagerBlockEntity.CYCLE;
                be.animationInward = false;
                be.heldBox = box.copy();
            });
            scene.idle(15);
            modifySlot(scene, gauge, tag -> tag.putInt("Stock", left));
            scene.world().modifyBlockEntity(packager, PackagerBlockEntity.class, be -> be.heldBox = ItemStack.EMPTY);
            scene.idle(10);
        }
        modifySlot(scene, gauge, tag -> tag.putBoolean("Draining", false));
        displayText(scene, gauge, Direction.EAST, 60, false);

        scene.world().showIndependentSection(util.select().position(lever), Direction.WEST);
        scene.idle(20);
        addPanelConnection(scene, gauge, new FactoryPanelPosition(lever, FactoryPanelBlock.PanelSlot.TOP_LEFT));
        scene.idle(20);
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        setPanelPowered(scene, gauge, true);
        modifySlot(scene, gauge, tag -> tag.putBoolean("Paused", true));
        scene.idle(10);
        displayText(scene, gauge, Direction.EAST, 80, true);
        scene.idle(10);
    }
}
