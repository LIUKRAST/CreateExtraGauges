package net.liukrast.eg.datagen;

import net.liukrast.eg.registry.EGBlocks;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class EGLootTableProvider extends BlockLootSubProvider {
    public EGLootTableProvider() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        EGBlocks.REGISTER.getEntries().stream().map(RegistryObject::get).forEach(this::dropSelf);
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return EGBlocks.REGISTER.getEntries().stream().map(RegistryObject::get)::iterator;
    }
}
