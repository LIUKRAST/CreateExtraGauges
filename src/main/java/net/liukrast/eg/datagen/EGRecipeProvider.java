package net.liukrast.eg.datagen;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.registry.EGBlocks;
import net.liukrast.eg.registry.EGItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class EGRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public EGRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput output) {
        makeGauge(EGItems.LOGIC_GAUGE.get(), Items.REDSTONE_TORCH, output);
        makeGauge(EGItems.INT_GAUGE.get(), Items.QUARTZ, output);
        makeGauge(EGItems.COMPARATOR_GAUGE.get(), Items.COMPARATOR, output);
        makeGauge(EGItems.COUNTER_GAUGE.get(), AllItems.TRANSMITTER.get(), output);
        makeGauge(EGItems.PASSIVE_GAUGE.get(), AllItems.STURDY_SHEET.get(), output);
        makeGauge(EGItems.STRING_GAUGE.get(), Items.PAPER, output);
        makeGauge(EGItems.EXPRESSION_GAUGE.get(), EGItems.INT_GAUGE.asItem(), output);
        makeGauge(EGItems.FILTER_GAUGE.get(), AllItems.FILTER.get(), output);
        makeGauge(EGItems.DIAL_GAUGE.get(), AllBlocks.SPEEDOMETER.asItem(), output);
        makeGauge(EGItems.NIXIE_GAUGE.get(), AllBlocks.ORANGE_NIXIE_TUBE.asItem(), output);
        makeGauge(EGItems.CORNER_GAUGE.get(), AllItems.ANDESITE_ALLOY.asItem(), output);
        makeGauge(EGItems.LED_GAUGE.get(), Items.GLOWSTONE_DUST, output);
        makeGauge(EGItems.OVERFLOW_GAUGE.get(), AllBlocks.THRESHOLD_SWITCH.asItem(), output);
        makeGauge(EGItems.PULSE_GAUGE.get(), Items.CLOCK, output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, EGBlocks.INT_SELECTOR.get())
                .requires(AllBlocks.ANALOG_LEVER.get())
                .requires(Items.QUARTZ)
                .unlockedBy("has_analog_lever", has(AllBlocks.ANALOG_LEVER)).save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, EGBlocks.LINKED_LEVER.get())
                .requires(Items.LEVER)
                .requires(AllBlocks.REDSTONE_LINK)
                .unlockedBy("has_lever", has(Items.LEVER)).save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, EGBlocks.LINKED_BUTTON.get())
                .requires(Items.STONE_BUTTON)
                .requires(AllBlocks.REDSTONE_LINK)
                .unlockedBy("has_stone_button", has(Items.LEVER)).save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, EGBlocks.LINKED_ANALOG_LEVER.get())
                .requires(AllBlocks.ANALOG_LEVER)
                .requires(AllBlocks.REDSTONE_LINK)
                .unlockedBy("has_analog_lever", has(AllBlocks.ANALOG_LEVER)).save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, EGBlocks.DISPLAY_COLLECTOR.get())
                .requires(AllBlocks.DISPLAY_LINK)
                .unlockedBy("has_display_link", has(AllBlocks.DISPLAY_LINK)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, AllBlocks.DISPLAY_LINK.get())
                .requires(EGBlocks.DISPLAY_COLLECTOR.get())
                .unlockedBy("has_display_collector", has(EGBlocks.DISPLAY_COLLECTOR.get())).save(output, ExtraGauges.CONSTANTS.id("display_link"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, EGItems.PASSIVE_GAUGE)
                .requires(EGItems.PASSIVE_GAUGE)
                .unlockedBy("has_passive_gauge", has(EGItems.PASSIVE_GAUGE)).save(output, ExtraGauges.CONSTANTS.id("passive_gauge_clear"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, EGItems.FILTER_GAUGE)
                .requires(EGItems.FILTER_GAUGE)
                .unlockedBy("has_filter_gauge", has(EGItems.FILTER_GAUGE)).save(output, ExtraGauges.CONSTANTS.id("filter_gauge_clear"));

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, EGBlocks.REDSTONE_PORT)
                .pattern("a").pattern("b")
                .define('a', Items.REDSTONE_LAMP)
                .define('b', AllItems.IRON_SHEET)
                .unlockedBy("has_iron_sheet", has(AllItems.IRON_SHEET)).save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, EGBlocks.ROSE_QUARTZ_PORT)
                .pattern("a").pattern("b")
                .define('a', AllBlocks.ROSE_QUARTZ_LAMP)
                .define('b', AllItems.IRON_SHEET)
                .unlockedBy("has_iron_sheet", has(AllItems.IRON_SHEET)).save(output);
    }

    public void makeGauge(Item result, Item ingredient, @NotNull RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, result, 2)
                .requires(AllItems.PRECISION_MECHANISM)
                .requires(ingredient)
                .unlockedBy("has_precision_mechanism", has(AllItems.PRECISION_MECHANISM)).save(output);
    }
}
