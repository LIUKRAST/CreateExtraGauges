package net.liukrast.eg.content.ponder;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public final class GaugeSceneHelpers {
    private GaugeSceneHelpers() {}

    public static void modifySlot(SceneBuilder scene, FactoryPanelPosition gauge, Consumer<CompoundTag> modifier) {
        String key = CreateLang.asId(gauge.slot().name());
        scene.world().modifyBlockEntityNBT(scene.getScene().getSceneBuildingUtil().select().position(gauge.pos()), FactoryPanelBlockEntity.class, tag -> {
            if(!tag.contains(key)) return;
            CompoundTag slot = tag.getCompound(key);
            modifier.accept(slot);
            tag.put(key, slot);
        }, true);
    }

    public static Consumer<Boolean> panelToggle(SceneBuilder scene, FactoryPanelPosition gauge) {
        String key = CreateLang.asId(gauge.slot().name());
        CompoundTag[] stored = {null};
        return visible -> scene.world().modifyBlockEntityNBT(scene.getScene().getSceneBuildingUtil().select().position(gauge.pos()), FactoryPanelBlockEntity.class, tag -> {
            if(visible) {
                if(stored[0] != null) tag.put(key, stored[0].copy());
            } else if(tag.contains(key)) {
                stored[0] = tag.getCompound(key).copy();
                tag.remove(key);
            }
        }, true);
    }

    public static void setLed(SceneBuilder scene, FactoryPanelPosition gauge, int color) {
        modifySlot(scene, gauge, tag -> tag.putInt("Color", color));
    }

    public static void setGlyph(SceneBuilder scene, FactoryPanelPosition gauge, String glyph) {
        modifySlot(scene, gauge, tag -> {
            tag.putString("Glyph", glyph);
            tag.putString("Input", glyph);
        });
    }

    public static void showValue(SceneBuilder scene, Vec3 target, int time) {
        scene.overlay()
                .showText(time)
                .text("")
                .colored(PonderPalette.BLUE)
                .placeNearTarget()
                .pointAt(target);
    }
}
