package net.liukrast.eg.content.ponder.scenes.highLogistics;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.box.PackageStyles;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.liukrast.deployer.lib.helper.ponder.Ponder;
import net.liukrast.eg.content.logistics.board.StringPanelBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.*;
import static net.liukrast.deployer.lib.helper.PonderSceneHelpers.Gauge.*;

public class StringGaugeRewritePonder implements Ponder {
    @Override
    public String getSchematicPath() {
        return "high_logistics/string_gauge_rewrite";
    }

    @Override
    public void create(SceneBuilder builder, SceneBuildingUtil util) {
        var scene = simpleInit(builder, util, "string_gauge_rewrite", 5);

        var barrel = util.grid().at(2, 1, 3);
        var packager = util.grid().at(2, 1, 2);
        var lever = util.grid().at(2, 1, 1);
        var gauge = new FactoryPanelPosition(util.grid().at(1, 1, 2), FactoryPanelBlock.PanelSlot.TOP_LEFT);

        scene.world().showIndependentSection(util.select().fromTo(barrel, packager), Direction.DOWN);
        scene.idle(30);
        scene.world().showIndependentSection(util.select().position(gauge.pos()), Direction.EAST);
        scene.idle(30);

        displayText(scene, gauge, Direction.WEST, 70, true);

        ItemStack oldBox = PackageStyles.getDefaultBox().copy();
        PackageItem.addAddress(oldBox, "Hello!");
        scene.overlay().showControls(barrel.getCenter().add(0, 0.5, 0), Pointing.DOWN, 70).withItem(oldBox);
        scene.idle(10);
        displayText(scene, barrel, 60, true);
        displayText(scene, barrel, 40, false);

        displayText(scene, gauge, Direction.WEST, 70, true);
        scene.overlay().showControls(gauge.pos().getCenter(), Pointing.DOWN, 30)
                .showing(createComponent(Component.literal("!").withStyle(ChatFormatting.RED)));
        scene.idle(40);
        scene.overlay().showControls(gauge.pos().getCenter(), Pointing.DOWN, 30)
                .showing(createComponent(Component.literal("?").withStyle(ChatFormatting.BLUE)));
        withGaugeDo(scene, gauge, behaviour -> {
            if (behaviour instanceof StringPanelBehaviour spb) {
                spb.regex = "!";
                spb.replacement = "?";
            }
        });
        scene.idle(40);

        scene.world().showIndependentSection(util.select().position(lever), Direction.DOWN);
        scene.idle(20);
        scene.world().toggleRedstonePower(util.select().fromTo(lever, packager));
        scene.effects().indicateRedstone(lever);
        scene.idle(10);

        ItemStack newBox = PackageStyles.getDefaultBox().copy();
        PackageItem.addAddress(newBox, "Hello?");
        packagerCreate(scene, packager, newBox);
        scene.idle(20);

        displayText(scene, packager, 70, true);
        displayText(scene, packager, 40, false);

        scene.world().toggleRedstonePower(util.select().fromTo(lever, packager));
        scene.idle(10);
        scene.world().modifyBlockEntity(packager, PackagerBlockEntity.class, be -> be.heldBox = ItemStack.EMPTY);
        scene.idle(20);
    }

    private static void packagerCreate(SceneBuilder scene, BlockPos pos, ItemStack box) {
        scene.world().modifyBlockEntity(pos, PackagerBlockEntity.class, be -> {
            be.animationTicks = PackagerBlockEntity.CYCLE;
            be.animationInward = false;
            be.heldBox = box;
        });
    }
}
