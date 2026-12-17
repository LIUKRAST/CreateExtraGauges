package net.liukrast.eg;

import net.liukrast.deployer.lib.helper.Constants;
import net.liukrast.deployer.lib.logistics.board.connection.LinkedPositions;
import net.liukrast.eg.api.ExpressionFunctionDefinition;
import net.liukrast.eg.api.ExpressionFunctions;
import net.liukrast.eg.content.logistics.board.corner.CornerPanelBehaviour;
import net.liukrast.eg.datagen.*;
import net.liukrast.eg.registry.*;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

import java.util.Collections;
import java.util.List;

@Mod("extra_gauges")
public class ExtraGauges {
    public static final Constants CONSTANTS = Constants.of("extra_gauges");

    public ExtraGauges(IEventBus modEventBus, ModContainer modContainer) {
        EGItems.register(modEventBus);
        EGPanels.register(modEventBus);
        EGPanelConnections.register(modEventBus);
        EGCreativeModeTabs.register(modEventBus);
        EGBlocks.register(modEventBus);
        EGBlockEntityTypes.register(modEventBus);
        EGDisplayTargets.register(modEventBus);
        modEventBus.register(this);
        modEventBus.addListener(DataPackRegistryEvent.NewRegistry.class, event ->
                event.dataPackRegistry(ExpressionFunctions.REGISTRY, ExpressionFunctionDefinition.CODEC, ExpressionFunctionDefinition.CODEC));
        modContainer.registerConfig(ModConfig.Type.SERVER, ExtraGaugesConfig.SPEC);
        EGPackets.register();
        LinkedPositions.register(CornerPanelBehaviour::remapPair);
    }

    @SubscribeEvent
    private void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        var provider = event.getLookupProvider();
        generator.addProvider(event.includeClient(), new EGItemModelProvider(packOutput, helper));
        generator.addProvider(event.includeClient(), new EGLanguageProvider(packOutput));
        generator.addProvider(event.includeClient(), new EGBlockModelProvider(packOutput, helper));
        generator.addProvider(event.includeClient(), new EGBlockStateProvider(packOutput, helper));
        generator.addProvider(event.includeServer(), new EGRecipeProvider(packOutput, provider));
        generator.addProvider(event.includeServer(), new LootTableProvider(packOutput, Collections.emptySet(), List.of(
                new LootTableProvider.SubProviderEntry(EGLootTableProvider::new, LootContextParamSets.BLOCK)
        ), provider));
    }
}
