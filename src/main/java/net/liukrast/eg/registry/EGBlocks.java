package net.liukrast.eg.registry;

import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import com.simibubi.create.AllBlocks;
import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.content.item.DisplayCollectorBlockItem;
import net.liukrast.eg.content.logistics.link.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import org.jetbrains.annotations.ApiStatus;

public class EGBlocks {
    private EGBlocks() {}
    public static final DeferredRegister<Block> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCKS, ExtraGauges.CONSTANTS.getModId());
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ExtraGauges.CONSTANTS.getModId());

    public static final RegistryObject<IntSelectorBlock> INT_SELECTOR = REGISTER.register("integer_selector", () -> new IntSelectorBlock(BlockBehaviour.Properties.copy(AllBlocks.ANALOG_LEVER.get())));
    public static final RegistryObject<DisplayCollectorBlock> DISPLAY_COLLECTOR = REGISTER.register("display_collector", () -> new DisplayCollectorBlock(BlockBehaviour.Properties.copy(AllBlocks.DISPLAY_LINK.get())));
    public static final RegistryObject<LinkedLeverBlock> LINKED_LEVER = REGISTER.register("linked_lever", () -> new LinkedLeverBlock(BlockBehaviour.Properties.of()));
    public static final RegistryObject<LinkedButtonBlock> LINKED_BUTTON = REGISTER.register("linked_button", () -> new LinkedButtonBlock(BlockBehaviour.Properties.of()));
    public static final RegistryObject<LinkedAnalogLeverBlock> LINKED_ANALOG_LEVER = REGISTER.register("linked_analog_lever", () -> new LinkedAnalogLeverBlock(BlockBehaviour.Properties.of()));
    public static final RegistryObject<RedstonePortBlock> REDSTONE_PORT = REGISTER.register("redstone_port", () -> new RedstonePortBlock(BlockBehaviour.Properties.copy(AllBlocks.ANALOG_LEVER.get()).lightLevel(state -> state.getValue(RedstonePortBlock.POWERED) ? 15 : 0)));
    public static final RegistryObject<RoseQuartzPortBlock> ROSE_QUARTZ_PORT = REGISTER.register("rose_quartz_port", () -> new RoseQuartzPortBlock(BlockBehaviour.Properties.copy(AllBlocks.ANALOG_LEVER.get()).lightLevel(state -> state.getValue(RoseQuartzPortBlock.POWER) > 0 ? 15 : 0)));

    static {
        ITEMS.register("integer_selector", () -> new BlockItem(INT_SELECTOR.get(), new Item.Properties()));
        ITEMS.register("display_collector", () -> new DisplayCollectorBlockItem(DISPLAY_COLLECTOR.get(), new Item.Properties()));
        ITEMS.register("linked_lever", () -> ExtraGauges.CONSTANTS.wrapWithShiftSummary(new BlockItem(LINKED_LEVER.get(), new Item.Properties())));
        ITEMS.register("linked_button", () -> ExtraGauges.CONSTANTS.wrapWithShiftSummary(new BlockItem(LINKED_BUTTON.get(), new Item.Properties())));
        ITEMS.register("linked_analog_lever", () -> ExtraGauges.CONSTANTS.wrapWithShiftSummary(new BlockItem(LINKED_ANALOG_LEVER.get(), new Item.Properties())));
        ITEMS.register("redstone_port", () -> ExtraGauges.CONSTANTS.wrapWithShiftSummary(new BlockItem(REDSTONE_PORT.get(), new Item.Properties())));
        ITEMS.register("rose_quartz_port", () -> ExtraGauges.CONSTANTS.wrapWithShiftSummary(new BlockItem(ROSE_QUARTZ_PORT.get(), new Item.Properties())));
    }

    @ApiStatus.Internal
    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
        ITEMS.register(eventBus);
    }
}
