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
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.registries.DataPackRegistryEvent;

import java.util.Collections;
import java.util.List;

@Mod("extra_gauges")
public class ExtraGauges {
    public static final Constants CONSTANTS = Constants.of("extra_gauges");

    public ExtraGauges() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        EGItems.register(modEventBus);
        EGPanels.register(modEventBus);
        EGPanelConnections.register(modEventBus);
        EGCreativeModeTabs.register(modEventBus);
        EGBlocks.register(modEventBus);
        EGBlockEntityTypes.register(modEventBus);
        EGDisplayTargets.register(modEventBus);
        modEventBus.addListener(this::gatherData);
        modEventBus.addListener((DataPackRegistryEvent.NewRegistry event) ->
                event.dataPackRegistry(ExpressionFunctions.REGISTRY, ExpressionFunctionDefinition.CODEC, ExpressionFunctionDefinition.CODEC));
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ExtraGaugesConfig.SPEC);
        EGPackets.register();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> EGClient.init(modEventBus));
        LinkedPositions.register(CornerPanelBehaviour::remapPair);
    }

    private void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        var provider = event.getLookupProvider();
        generator.addProvider(event.includeClient(), new EGItemModelProvider(packOutput, helper));
        generator.addProvider(event.includeClient(), new EGLanguageProvider(packOutput));
        generator.addProvider(event.includeClient(), new EGBlockModelProvider(packOutput, helper));
        generator.addProvider(event.includeClient(), new EGBlockStateProvider(packOutput, helper));
        generator.addProvider(event.includeServer(), new EGRecipeProvider(packOutput));
        generator.addProvider(event.includeServer(), new LootTableProvider(packOutput, Collections.emptySet(), List.of(
                new LootTableProvider.SubProviderEntry(EGLootTableProvider::new, LootContextParamSets.BLOCK)
        )));
    }
}
