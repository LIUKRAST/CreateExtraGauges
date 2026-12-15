package net.liukrast.eg.datagen;

import org.joml.Vector3f;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.registry.EGItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.*;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import static net.liukrast.deployer.lib.helper.MinecraftHelpers.ModelProvider.Blocks.createPanel;

public class EGBlockModelProvider extends BlockModelProvider {
    public EGBlockModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, ExtraGauges.CONSTANTS.getModId(), existingFileHelper);
    }

    @Override
    protected void registerModels() {
        createPanel(this, EGItems.LOGIC_GAUGE.get());
        createPanel(this, EGItems.INT_GAUGE.get());
        createPanel(this, EGItems.COMPARATOR_GAUGE.get());
        createPanel(this, EGItems.COUNTER_GAUGE.get());
        createPanel(this, EGItems.PASSIVE_GAUGE.get());
        createPanel(this, EGItems.STRING_GAUGE.get());
        createPanel(this, EGItems.EXPRESSION_GAUGE.get());
        createPanel(this, EGItems.FILTER_GAUGE.get());
        createPanel(this, EGItems.THRESHOLD_GAUGE.get());
        createPanel(this, EGItems.DIAL_GAUGE.get());
        createPanel(this, EGItems.NIXIE_GAUGE.get());
        createPanel(this, EGItems.CORNER_GAUGE.get());
        for(int rotation = 1; rotation < 4; rotation++)
            getBuilder("block/corner_gauge_" + rotation * 90)
                    .parent(new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("deployer", "block/template_gauge")))
                    .texture("texture", modLoc("block/corner_panel"))
                    .texture("particle", modLoc("block/corner_panel"))
                    .rootTransforms()
                    .rotation(0, rotation * 90, 0, true)
                    .origin(new Vector3f(.25f, 0, .25f))
                    .end();
        createPanel(this, EGItems.LED_GAUGE.get());
        createPanel(this, EGItems.OVERFLOW_GAUGE.get());
    }
}
