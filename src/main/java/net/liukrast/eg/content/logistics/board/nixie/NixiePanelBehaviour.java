package net.liukrast.eg.content.logistics.board.nixie;

import net.liukrast.eg.content.logistics.board.range.RangeFormat;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.PanelType;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnectionBuilder;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.liukrast.eg.registry.EGItems;
import net.liukrast.eg.registry.EGPartialModels;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class NixiePanelBehaviour extends AbstractPanelBehaviour {
    public static final int MAX_ROW = 64;
    private static final int CHECK_INTERVAL = 10;

    private NixieAxis axis = NixieAxis.NONE;
    private String input = "";
    private String glyph = "";

    public NixiePanelBehaviour(PanelType<?> type, FactoryPanelBlockEntity be, FactoryPanelBlock.PanelSlot slot) {
        super(type, be, slot);
    }

    @Override
    public void addConnections(PanelConnectionBuilder builder) {
        builder.registerInput(DeployerPanelConnections.STRING);
        builder.registerInput(DeployerPanelConnections.NUMBERS);
        builder.registerInput(DeployerPanelConnections.REDSTONE);
    }

    public String getGlyph() {
        return glyph;
    }

    public NixieAxis getAxis() {
        return axis;
    }

    public String getInput() {
        return input;
    }

    @Override
    public void tick() {
        super.tick();
        Level level = getWorld();
        if(level.isClientSide() || !active) return;
        if((level.getGameTime() + slot.ordinal()) % CHECK_INTERVAL != 0) return;
        updateAxis();
        if(previous() == null) refreshRow();
    }

    @Override
    public void notifiedFromInput() {
        if(!active) return;
        String text = readInput();
        if(text.equals(input)) return;
        input = text;
        blockEntity.setChanged();
        head().refreshRow();
    }

    private String readInput() {
        StringBuilder builder = new StringBuilder();
        List<String> strings = getAllValues(DeployerPanelConnections.STRING.get());
        if(strings != null) strings.forEach(builder::append);
        List<Float> numbers = getAllValues(DeployerPanelConnections.NUMBERS.get());
        if(numbers != null) numbers.forEach(n -> builder.append(RangeFormat.format(n)));
        List<Boolean> redstone = getAllValues(DeployerPanelConnections.REDSTONE.get());
        if(redstone != null) redstone.forEach(b -> builder.append(b ? '1' : '0'));
        return builder.toString();
    }

    private void updateAxis() {
        if(axis != NixieAxis.NONE) {
            if(neighbour(axis, true) == null && neighbour(axis, false) == null) setAxis(NixieAxis.NONE);
            return;
        }
        if(tryJoin(NixieAxis.HORIZONTAL, false) || tryJoin(NixieAxis.VERTICAL, false)) return;
        if(tryJoin(NixieAxis.HORIZONTAL, true)) return;
        tryJoin(NixieAxis.VERTICAL, true);
    }

    private boolean tryJoin(NixieAxis wanted, boolean lone) {
        for(boolean forward : new boolean[]{true, false}) {
            NixiePanelBehaviour other = cellAt(NixieGeometry.neighbour(getWorld(), getPos(), slot, wanted, forward));
            if(other == null || other.axis != (lone ? NixieAxis.NONE : wanted)) continue;
            setAxis(wanted);
            if(lone) other.setAxis(wanted);
            return true;
        }
        return false;
    }

    private void setAxis(NixieAxis axis) {
        if(this.axis == axis) return;
        this.axis = axis;
        blockEntity.notifyUpdate();
    }

    @Nullable
    private NixiePanelBehaviour neighbour(NixieAxis along, boolean forward) {
        NixiePanelBehaviour other = cellAt(NixieGeometry.neighbour(getWorld(), getPos(), slot, along, forward));
        return other != null && other.axis == along ? other : null;
    }

    @Nullable
    private NixiePanelBehaviour previous() {
        return axis == NixieAxis.NONE ? null : neighbour(axis, false);
    }

    @Nullable
    private NixiePanelBehaviour next() {
        return axis == NixieAxis.NONE ? null : neighbour(axis, true);
    }

    private NixiePanelBehaviour head() {
        NixiePanelBehaviour cell = this;
        for(int i = 0; i < MAX_ROW; i++) {
            NixiePanelBehaviour before = cell.previous();
            if(before == null || before == this) break;
            cell = before;
        }
        return cell;
    }

    public List<NixiePanelBehaviour> row() {
        List<NixiePanelBehaviour> row = new ArrayList<>();
        NixiePanelBehaviour cell = this;
        while(cell != null && row.size() < MAX_ROW && !row.contains(cell)) {
            row.add(cell);
            cell = cell.next();
        }
        return row;
    }

    private void refreshRow() {
        List<NixiePanelBehaviour> row = row();
        StringBuilder text = new StringBuilder();
        for(NixiePanelBehaviour cell : row) text.append(cell.input);
        int[] codePoints = text.codePoints().toArray();
        for(int i = 0; i < row.size(); i++)
            row.get(i).setGlyph(i < codePoints.length ? new String(Character.toChars(codePoints[i])) : "");
    }

    private void setGlyph(String glyph) {
        if(this.glyph.equals(glyph)) return;
        this.glyph = glyph;
        blockEntity.notifyUpdate();
    }

    @Nullable
    private NixiePanelBehaviour cellAt(@Nullable NixieGeometry.Cell cell) {
        if(cell == null) return null;
        FactoryPanelBehaviour behaviour = FactoryPanelBehaviour.at(getWorld(), new FactoryPanelPosition(cell.pos(), cell.slot()));
        return behaviour instanceof NixiePanelBehaviour nixie ? nixie : null;
    }

    @Override
    public MutableComponent getDisplayLinkComponent(boolean shortVersion) {
        return Component.literal(input);
    }

    @Override
    public void easyWrite(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        easyWriteSafe(nbt, registries);
        nbt.putString("Input", input);
        nbt.putString("Glyph", glyph);
    }

    @Override
    public void easyWriteSafe(CompoundTag nbt, HolderLookup.Provider registries) {
        nbt.putInt("Axis", axis.ordinal());
    }

    @Override
    public void easyRead(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        axis = NixieAxis.byId(nbt.getInt("Axis"));
        input = nbt.getString("Input");
        glyph = nbt.getString("Glyph");
    }

    @Override
    public Item getItem() {
        return EGItems.NIXIE_GAUGE.get();
    }

    @Override
    public PartialModel getModel(FactoryPanelBlock.PanelState panelState, FactoryPanelBlock.PanelType panelType) {
        return EGPartialModels.NIXIE_PANEL;
    }
}
