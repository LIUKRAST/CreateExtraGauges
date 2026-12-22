package net.liukrast.eg.compat.createfactorycontroller.client;

import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour.ValueSettings;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsScreen;
import io.github.nbcss.createfactorycontroller.content.component.VirtualComponentPosition;
import io.github.nbcss.createfactorycontroller.content.gui.screen.controller.FactoryControllerScreen;
import net.liukrast.deployer.lib.blockEntity.behaviour.advancedValueSettings.AdvancedValueSettingsBehaviour;
import net.liukrast.deployer.lib.blockEntity.behaviour.advancedValueSettings.ValueEditBox;
import net.liukrast.deployer.lib.mixinExtensions.VSSExtension;
import net.liukrast.eg.compat.createfactorycontroller.IntSelectorComponent;
import net.liukrast.eg.compat.createfactorycontroller.IntSelectorComponentPacket;
import net.liukrast.eg.content.logistics.link.IntSelectorBlockEntity;
import net.liukrast.eg.registry.EGBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public class IntSelectorComponentScreen extends ValueSettingsScreen {
    private static final int ROW_SIZE = 256;
    private static final int ROWS_PER_SIGN = 4;

    private final FactoryControllerScreen parent;
    private final VirtualComponentPosition position;
    private final AdvancedValueSettingsBehaviour settings;
    private final AtomicReference<ValueSettings> firstHovered;

    private IntSelectorComponentScreen(FactoryControllerScreen parent, IntSelectorComponent component, ValueSettingsBoard board, AdvancedValueSettingsBehaviour settings, AtomicReference<ValueSettings> firstHovered) {
        super(BlockPos.ZERO, board, initialSettings(component.getValue()), hovered -> firstHovered.compareAndSet(null, hovered), 0);
        this.parent = parent;
        this.position = component.position();
        this.settings = settings;
        this.firstHovered = firstHovered;
        VSSExtension extension = (VSSExtension) this;
        extension.deployer$setRowData(settings.getRowData());
        extension.deployer$setFormatter(settings.getFormatter());
    }

    public static void open(FactoryControllerScreen parent, IntSelectorComponent component) {
        var minecraft = Minecraft.getInstance();
        var selector = new IntSelectorBlockEntity(BlockPos.ZERO, EGBlocks.INT_SELECTOR.get().defaultBlockState());
        var settings = (AdvancedValueSettingsBehaviour) selector.behaviour;
        var board = settings.createBoard(minecraft.player, new BlockHitResult(Vec3.ZERO, Direction.UP, BlockPos.ZERO, false));
        minecraft.setScreen(new IntSelectorComponentScreen(parent, component, board, settings, new AtomicReference<>()));
    }

    private static ValueSettings initialSettings(int value) {
        int distance = Math.min(Math.abs(value), ROW_SIZE * ROWS_PER_SIGN - 1);
        int row = distance / ROW_SIZE;
        return new ValueSettings(value < 0 ? ROWS_PER_SIGN + row : ROWS_PER_SIGN - 1 - row, distance % ROW_SIZE);
    }

    @Override
    protected void saveAndClose(double mouseX, double mouseY) {
        Optional<ValueEditBox> editBox = children().stream()
                .filter(ValueEditBox.class::isInstance)
                .map(ValueEditBox.class::cast)
                .findFirst();
        ValueSettings selected = getClosestCoordinate((int) mouseX, (int) mouseY);
        if (editBox.isPresent()) send((int) editBox.get().getParsedValue());
        else if (firstHovered.get() != null && !firstHovered.get().equals(selected))
            send(Integer.parseInt(settings.getFormatter().apply(selected).getSecond()));
        onClose();
    }

    private void send(int value) {
        PacketDistributor.sendToServer(new IntSelectorComponentPacket(parent.getMenu().activeControllerPos(), position.x(), position.y(), value));
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }
}
