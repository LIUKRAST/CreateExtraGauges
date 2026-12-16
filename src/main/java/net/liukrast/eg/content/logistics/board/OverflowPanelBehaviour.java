package net.liukrast.eg.content.logistics.board;

import net.liukrast.eg.content.logistics.board.range.RangeFormat;
import com.google.common.collect.Multimap;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedClientHandler;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.platform.CatnipServices;
import net.liukrast.deployer.lib.logistics.LogisticallyLinked;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.PanelType;
import net.liukrast.deployer.lib.logistics.board.RenderFilterSlot;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnectionBuilder;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.liukrast.eg.content.logistics.board.range.RangePanel;
import net.liukrast.eg.content.logistics.board.range.RangePanelScreen;
import net.liukrast.eg.registry.EGItems;
import net.liukrast.eg.registry.EGPartialModels;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.Tags;

import java.util.List;
import java.util.UUID;

public class OverflowPanelBehaviour extends AbstractPanelBehaviour implements RangePanel, RenderFilterSlot {
    private static final int IN_FLIGHT_TIMEOUT = 1200;
    private float start = 1000;
    private float stop = 500;
    private String address = "";
    private boolean draining;
    private boolean paused;
    private int stock;
    private int timer;
    private int inFlight;
    private long inFlightSince;

    public OverflowPanelBehaviour(PanelType<?> type, FactoryPanelBlockEntity be, FactoryPanelBlock.PanelSlot slot) {
        super(type, be, slot);
    }

    @Override
    public void addConnections(PanelConnectionBuilder builder) {
        builder.registerInput(DeployerPanelConnections.REDSTONE);
        builder.registerOutput(DeployerPanelConnections.REDSTONE, () -> draining);
        builder.registerOutput(DeployerPanelConnections.NUMBERS, () -> (float) stock);
        builder.registerOutput(DeployerPanelConnections.STRING.get(), () -> getDisplayLinkComponent(false).getString());
    }

    @Override
    public void setNetwork(UUID network) {
        this.network = network;
    }

    @Override
    public ItemStack getFilter() {
        return filter.item();
    }

    @Override
    public boolean isCountVisible() {
        return false;
    }

    @Override
    public void notifiedFromInput() {
        if(!active) return;
        List<Boolean> redstone = getAllValues(DeployerPanelConnections.REDSTONE.get());
        if(redstone == null) return;
        boolean powered = redstone.stream().anyMatch(b -> b);
        if(powered == paused) return;
        paused = powered;
        blockEntity.notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();
        if(!active) return;
        if(getWorld().isClientSide()) {
            CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> LogisticallyLinkedClientHandler.tickPanel(this));
            return;
        }
        if(timer > 0) {
            timer--;
            return;
        }
        timer = AllConfigs.server().logistics.factoryGaugeTimer.get();
        ItemStack item = getFilter();
        if(item.isEmpty() || network == null) return;

        int count = LogisticsManager.getSummaryOfNetwork(network, true).getCountOf(item);
        long now = getWorld().getGameTime();
        if(inFlight > 0) {
            inFlight = Math.max(0, inFlight - Math.max(0, stock - count));
            if(now - inFlightSince > IN_FLIGHT_TIMEOUT) inFlight = 0;
        }
        boolean wasDraining = draining;
        if(count > start) draining = true;
        else if(count <= stop) draining = false;
        if(count != stock || wasDraining != draining) {
            stock = count;
            blockEntity.notifyUpdate();
            notifyOutputs();
        }

        if(!draining || paused || address.isBlank()) return;
        int excess = count - (int) Math.ceil(stop) - inFlight;
        if(excess <= 0) return;
        int amount = Math.min(excess, item.getMaxStackSize() * 9);
        PackageOrderWithCrafts order = PackageOrderWithCrafts.simple(List.of(new BigItemStack(item.copyWithCount(1), amount)));
        Multimap<PackagerBlockEntity, PackagingRequest> request = LogisticsManager.findPackagersForRequest(network, order, null, address);
        for(PackagerBlockEntity packager : request.keySet())
            if(packager.isTooBusyFor(LogisticallyLinkedBehaviour.RequestType.RESTOCK)) return;
        LogisticsManager.performPackageRequests(request);
        inFlight += amount;
        inFlightSince = now;
    }

    @Override
    public void onShortInteract(Player player, InteractionHand hand, Direction side, BlockHitResult hitResult, boolean client) {
        ItemStack held = player.getItemInHand(hand);
        if(held.getItem() instanceof LogisticallyLinkedBlockItem || held.getItem() instanceof LogisticallyLinked) {
            if(!client) LogisticallyLinkedBlockItem.assignFrequency(held, player, network);
            return;
        }
        if(held.isEmpty() || held.is(Tags.Items.TOOLS_WRENCH) || (!getFilter().isEmpty() && !player.isShiftKeyDown())) {
            super.onShortInteract(player, hand, side, hitResult, client);
            return;
        }
        if(client) return;
        if(held.getItem() instanceof FilterItem) {
            player.displayClientMessage(CreateLang.translateDirect("logistics.filter.invalid_item"), true);
            AllSoundEvents.DENY.playOnServer(player.level(), player.blockPosition(), 1, 1);
            return;
        }
        setItem(held);
        getWorld().playSound(null, getPos(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, .25f, .1f);
    }

    public void setItem(ItemStack stack) {
        filter = FilterItemStack.of(stack.copyWithCount(1));
        stock = 0;
        draining = false;
        timer = 0;
        inFlight = 0;
        blockEntity.notifyUpdate();
        notifyOutputs();
    }

    @Override
    public float getLower() {
        return stop;
    }

    @Override
    public float getUpper() {
        return start;
    }

    @Override
    public void setRange(float lower, float upper, boolean inverted, String text) {
        stop = Math.max(0, lower);
        start = Math.max(stop, upper);
        address = text.strip();
        timer = 0;
        blockEntity.notifyUpdate();
    }

    @Override
    public Component getLowerLabel(boolean inverted) {
        return Component.translatable("extra_gauges.gui.overflow_panel.stop");
    }

    @Override
    public Component getLowerHint(boolean inverted) {
        return Component.translatable("extra_gauges.gui.overflow_panel.stop_hint");
    }

    @Override
    public Component getUpperLabel(boolean inverted) {
        return Component.translatable("extra_gauges.gui.overflow_panel.start");
    }

    @Override
    public Component getUpperHint(boolean inverted) {
        return Component.translatable("extra_gauges.gui.overflow_panel.start_hint");
    }

    @Override
    public String getText() {
        return address;
    }

    @Override
    public Component getTextLabel() {
        return Component.translatable("extra_gauges.gui.overflow_panel.address");
    }

    @Override
    public Component getTextHint() {
        return Component.translatable("extra_gauges.gui.overflow_panel.address_hint");
    }

    @Override
    public MutableComponent getLabel() {
        if(getFilter().isEmpty())
            return Component.translatable("extra_gauges.overflow_panel.no_item").withStyle(ChatFormatting.RED);
        if(address.isBlank())
            return CreateLang.translate("gui.factory_panel.address_missing").style(ChatFormatting.RED).component();
        MutableComponent label = getFilter().getHoverName().plainCopy();
        if(paused) return label.append(" ").append(CreateLang.translate("factory_panel.redstone_paused").component());
        if(draining) return label.append(" ").append(Component.translatable("extra_gauges.overflow_panel.draining"));
        return label;
    }

    @Override
    public MutableComponent getDisplayLinkComponent(boolean shortVersion) {
        if(shortVersion) return Component.literal(String.valueOf(stock));
        return Component.literal(stock + "/" + RangeFormat.format(start));
    }

    @Override
    public BulbState getBulbState() {
        if(paused) return BulbState.RED;
        return draining ? BulbState.GREEN : BulbState.DISABLED;
    }

    @Override
    public boolean isBulbLit() {
        return paused || draining;
    }

    @Override
    public void easyWrite(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        easyWriteSafe(nbt, registries);
        nbt.putBoolean("Draining", draining);
        nbt.putBoolean("Paused", paused);
        nbt.putInt("Stock", stock);
    }

    @Override
    public void easyWriteSafe(CompoundTag nbt, HolderLookup.Provider registries) {
        nbt.put("Filter", getFilter().saveOptional(registries));
        nbt.putFloat("Start", start);
        nbt.putFloat("Stop", stop);
        nbt.putString("Address", address);
        if(network != null) nbt.putUUID("Freq", network);
    }

    @Override
    public void easyRead(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        filter = FilterItemStack.of(registries, nbt.getCompound("Filter"));
        start = nbt.contains("Start") ? nbt.getFloat("Start") : 1000;
        stop = nbt.contains("Stop") ? nbt.getFloat("Stop") : 500;
        address = nbt.getString("Address");
        draining = nbt.getBoolean("Draining");
        paused = nbt.getBoolean("Paused");
        stock = nbt.getInt("Stock");
        if(nbt.hasUUID("Freq")) network = nbt.getUUID("Freq");
    }

    @Override
    public Item getItem() {
        return EGItems.OVERFLOW_GAUGE.get();
    }

    @Override
    public PartialModel getModel(FactoryPanelBlock.PanelState panelState, FactoryPanelBlock.PanelType panelType) {
        return EGPartialModels.OVERFLOW_PANEL;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void displayScreen(Player player) {
        if(player instanceof LocalPlayer)
            ScreenOpener.open(new RangePanelScreen<>(this));
    }
}
