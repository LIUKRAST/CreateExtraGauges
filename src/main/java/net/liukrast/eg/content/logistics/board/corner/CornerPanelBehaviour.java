package net.liukrast.eg.content.logistics.board.corner;

import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import net.minecraft.util.Mth;
import net.createmod.catnip.math.VecHelper;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnection;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSupportBehaviour;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.deployer.lib.logistics.board.PanelBlockItem;
import net.liukrast.deployer.lib.logistics.board.PanelRelay;
import net.liukrast.deployer.lib.logistics.board.PanelType;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnection;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnectionBuilder;
import net.liukrast.deployer.lib.logistics.board.connection.ProvidesConnection;
import net.liukrast.deployer.lib.registry.DeployerRegistries;
import net.liukrast.eg.content.logistics.board.nixie.NixieGeometry;
import net.liukrast.eg.registry.EGItems;
import net.liukrast.eg.registry.EGPartialModels;
import net.liukrast.deployer.lib.logistics.board.connection.LinkedPositions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.Set;

public class CornerPanelBehaviour extends AbstractPanelBehaviour implements PanelRelay {
    private static final int CHECK_INTERVAL = 10;

    @Nullable private FactoryPanelPosition pair;
    private CornerRole role = CornerRole.OUTER;
    private Direction toward = Direction.NORTH;
    private boolean preferSecondEdge;
    private boolean drawsCable;

    public CornerPanelBehaviour(PanelType<?> type, FactoryPanelBlockEntity be, FactoryPanelBlock.PanelSlot slot) {
        super(type, be, slot);
    }

    @Override
    public void addConnections(PanelConnectionBuilder builder) {
        for(PanelConnection<?> connection : DeployerRegistries.PANEL_CONNECTION) builder.registerInput(connection);
    }

    @Nullable
    public FactoryPanelPosition getPair() {
        return pair;
    }

    public CornerRole getRole() {
        return role;
    }

    public Direction getToward() {
        return toward;
    }

    public boolean drawsCable() {
        return drawsCable;
    }

    private FactoryPanelBlockEntity panelEntity() {
        return (FactoryPanelBlockEntity) blockEntity;
    }

    @Nullable
    private CornerPanelBehaviour pairBehaviour() {
        if(pair == null) return null;
        return FactoryPanelBehaviour.at(getWorld(), pair) instanceof CornerPanelBehaviour corner ? corner : null;
    }

    @Override
    public @Nullable FactoryPanelConnection getRelayedConnection() {
        CornerPanelBehaviour other = pairBehaviour();
        if(other == null || other.targetedBy.size() != 1) return null;
        if(!other.targetedByLinks.isEmpty() || !other.getTargetedByExtra().isEmpty()) return null;
        return other.targetedBy.values().iterator().next();
    }

    @Override
    public Set<PanelConnection<?>> getOutputConnections() {
        FactoryPanelBehaviour source = PanelRelay.resolve(this);
        if(source == null) return Set.of();
        if(source != this) return source instanceof ProvidesConnection provider ? provider.getOutputConnections() : Set.of();
        CornerPanelBehaviour other = pairBehaviour();
        if(other == null) return Set.of();
        Set<PanelConnection<?>> out = new LinkedHashSet<>();
        for(PanelConnection<?> connection : DeployerRegistries.PANEL_CONNECTION) {
            List<?> values = other.getAllValues(connection);
            if(values != null && !values.isEmpty()) out.add(connection);
        }
        return out;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Optional<T> getConnectionValue(PanelConnection<T> connection) {
        FactoryPanelBehaviour source = PanelRelay.resolve(this);
        if(source == null) return Optional.empty();
        if(source != this) return source instanceof ProvidesConnection provider ? provider.getConnectionValue(connection) : Optional.empty();
        CornerPanelBehaviour other = pairBehaviour();
        if(other == null) return Optional.empty();
        List<T> values = other.getAllValues(connection);
        if(values == null || values.isEmpty()) return Optional.empty();
        if(connection == DeployerPanelConnections.REDSTONE.get())
            return Optional.of((T) (Boolean) values.stream().anyMatch(Boolean.TRUE::equals));
        return Optional.ofNullable(values.getFirst());
    }

    private boolean hasInputOtherThan(FactoryPanelPosition from) {
        if(targetedBy.keySet().stream().anyMatch(pos -> !pos.equals(from))) return true;
        if(targetedByLinks.keySet().stream().anyMatch(pos -> !pos.equals(from.pos()) && !isOutputLink(pos))) return true;
        return getTargetedByExtra().keySet().stream().anyMatch(pos -> !pos.equals(from.pos()));
    }

    private boolean isOutputLink(BlockPos pos) {
        FactoryPanelSupportBehaviour link = linkAt(getWorld(), new FactoryPanelPosition(pos, slot));
        return link != null && !link.isOutput();
    }

    private boolean hasInput() {
        return !targetedBy.isEmpty() || !getTargetedByExtra().isEmpty() || targetedByLinks.keySet().stream().anyMatch(pos -> !isOutputLink(pos));
    }

    private boolean hasOutput() {
        return !targeting.isEmpty() || targetedByLinks.keySet().stream().anyMatch(this::isOutputLink);
    }

    @Nullable
    private String canReceive(FactoryPanelPosition from) {
        CornerPanelBehaviour other = pairBehaviour();
        if(hasInputOtherThan(from) || other != null && other.hasInput()) return "factory_panel.cannot_add_more_inputs";
        return hasOutput() ? "corner_panel.already_output" : null;
    }

    @Nullable
    private String canSend() {
        return hasInput() ? "corner_panel.already_input" : null;
    }

    @Override
    public @Nullable String canBePointed(FactoryPanelBehaviour from) {
        if(from.getPanelPosition().equals(pair)) return "factory_panel.already_connected";
        String error = canReceive(from.getPanelPosition());
        return error != null ? error : super.canBePointed(from);
    }

    @Override
    public @Nullable String canPoint(FactoryPanelBehaviour to) {
        String error = canSend();
        return error != null ? error : super.canPoint(to);
    }

    @Override
    public @Nullable String canConnectToBlock(BlockPos pos) {
        return isOutputLink(pos) ? canSend() : canReceive(new FactoryPanelPosition(pos, slot));
    }

    @Override
    public void notifiedFromInput() {
        CornerPanelBehaviour other = pairBehaviour();
        if(other != null) other.notifyOutputs();
    }

    @Override
    public void tick() {
        super.tick();
        Level level = getWorld();
        if(level.isClientSide() || !active) return;
        if(pair != null && (level.getGameTime() + slot.ordinal()) % CHECK_INTERVAL != 0) return;
        if(pair == null) {
            if(!createPair()) {
                Block.popResource(level, getPos(), new ItemStack(getItem()));
                panelEntity().removePanel(slot);
            }
            return;
        }
        if(!level.isLoaded(pair.pos())) return;
        CornerPanelBehaviour other = pairBehaviour();
        if(other != null && getPanelPosition().equals(other.pair)) return;
        if(!isTwin()) Block.popResource(level, getPos(), new ItemStack(getItem()));
        panelEntity().removePanel(slot);
    }

    private boolean isTwin() {
        return !drawsCable;
    }

    @Override
    public List<ItemStack> getItemDrops() {
        return isTwin() ? List.of() : super.getItemDrops();
    }

    @Override
    public ItemStack getSneakWrenchDrop(Level level, BlockPos pos, Player player, List<ItemStack> excessDrops) {
        return isTwin() ? ItemStack.EMPTY : super.getSneakWrenchDrop(level, pos, player, excessDrops);
    }

    @Override
    public void onShortInteract(Player player, InteractionHand hand, Direction side, BlockHitResult hitResult, boolean client) {
        if(!player.getItemInHand(hand).is(Tags.Items.TOOLS_WRENCH) || player.isShiftKeyDown()) {
            super.onShortInteract(player, hand, side, hitResult, client);
            return;
        }
        if(client) return;
        CornerPanelBehaviour other = pairBehaviour();
        if(other != null) {
            other.pair = null;
            other.panelEntity().removePanel(other.slot);
        }
        pair = null;
        preferSecondEdge = !preferSecondEdge;
        blockEntity.notifyUpdate();
    }

    private boolean createPair() {
        BlockState state = blockEntity.getBlockState();
        Vec3 center = Vec3.atLowerCornerOf(getPos()).add(NixieGeometry.point(state, slot, 1.5 / 16));
        Vec3 faceCenter = Vec3.atLowerCornerOf(getPos()).add(NixieGeometry.point(state, FactoryPanelBlock.PanelSlot.TOP_LEFT, 1.5 / 16)
                .add(NixieGeometry.point(state, FactoryPanelBlock.PanelSlot.BOTTOM_RIGHT, 1.5 / 16)).scale(.5));
        Vec3 offset = center.subtract(faceCenter);
        Vec3 right = NixieGeometry.right(state).normalize();
        Vec3 up = NixieGeometry.up(state).normalize();
        Direction horizontal = nearest(right.scale(Math.signum(offset.dot(right))));
        Direction vertical = nearest(up.scale(Math.signum(offset.dot(up))));
        Direction first = preferSecondEdge ? vertical : horizontal;
        Direction second = preferSecondEdge ? horizontal : vertical;
        Direction outward = nearest(NixieGeometry.outward(state));
        return tryEdge(first, outward, center) || tryEdge(second, outward, center);
    }

    private boolean tryEdge(Direction edge, Direction outward, Vec3 center) {
        Level level = getWorld();
        BlockPos pos = getPos();
        BlockPos across = pos.relative(edge);
        if(level.getBlockState(across).isFaceSturdy(level, across, edge.getOpposite()))
            return place(pos.relative(outward), edge.getOpposite(), outward, center, CornerRole.INNER_LOW, CornerRole.INNER_HIGH, edge);
        BlockPos support = pos.relative(outward.getOpposite());
        BlockPos target = support.relative(edge);
        if(level.getBlockState(target).isFaceSturdy(level, target, edge.getOpposite())) return false;
        return place(target, edge, outward, center, CornerRole.OUTER, CornerRole.OUTER, edge);
    }

    private boolean place(BlockPos target, Direction facing, Direction otherFacing, Vec3 center, CornerRole ownRole, CornerRole pairRole, Direction edge) {
        Level level = getWorld();
        BlockState wanted = panelState(facing, otherFacing);
        BlockState present = level.getBlockState(target);
        if(present.getBlock() instanceof FactoryPanelBlock) {
            if(present.getValue(FactoryPanelBlock.FACE) != wanted.getValue(FactoryPanelBlock.FACE)) return false;
            if(present.getValue(FactoryPanelBlock.FACING) != wanted.getValue(FactoryPanelBlock.FACING)) return false;
            wanted = present;
        } else {
            if(!present.canBeReplaced()) return false;
            if(!wanted.canSurvive(level, target)) return false;
        }
        FactoryPanelBlock.PanelSlot pairSlot = nearestSlot(wanted, target, center);
        if(present.getBlock() instanceof FactoryPanelBlock && level.getBlockEntity(target) instanceof FactoryPanelBlockEntity existing) {
            FactoryPanelBehaviour occupant = existing.panels.get(pairSlot);
            if(occupant != null && occupant.isActive()) return false;
        } else level.setBlock(target, wanted, Block.UPDATE_ALL);
        if(!(level.getBlockEntity(target) instanceof FactoryPanelBlockEntity pairEntity)) return false;
        if(!((PanelBlockItem) getItem()).applyToSlot(pairEntity, pairSlot, network)) return false;
        if(!(pairEntity.panels.get(pairSlot) instanceof CornerPanelBehaviour other)) return false;
        Vec3 pairCenter = Vec3.atLowerCornerOf(target).add(NixieGeometry.point(wanted, pairSlot, 1.5 / 16));
        other.pair = getPanelPosition();
        other.role = pairRole;
        other.toward = nearestInPlane(center.subtract(pairCenter), facing);
        other.drawsCable = false;
        other.panelEntity().redraw = true;
        other.blockEntity.notifyUpdate();
        pair = other.getPanelPosition();
        role = ownRole;
        toward = edge;
        drawsCable = true;
        panelEntity().redraw = true;
        blockEntity.notifyUpdate();
        return true;
    }

    private int arrowRotation() {
        BlockState state = blockEntity.getBlockState();
        for(int rotation = 0; rotation < 4; rotation++) {
            double angle = Math.toRadians(rotation * 90);
            Vec3 arrow = new Vec3(-Math.cos(angle), 0, Math.sin(angle));
            arrow = VecHelper.rotate(arrow, 180, Direction.Axis.Y);
            arrow = VecHelper.rotate(arrow, Mth.RAD_TO_DEG * FactoryPanelBlock.getXRot(state) + 90, Direction.Axis.X);
            arrow = VecHelper.rotate(arrow, Mth.RAD_TO_DEG * FactoryPanelBlock.getYRot(state), Direction.Axis.Y);
            if(nearest(arrow) == toward) return rotation;
        }
        return 0;
    }

    public static boolean remapPair(CompoundTag blockEntityTag, Function<BlockPos, @Nullable BlockPos> map) {
        boolean[] found = {false};
        LinkedPositions.forEachPanel(blockEntityTag, panel -> {
            if (!LinkedPositions.remapPos(panel, "PairPos", map)) return;
            found[0] = true;
            if (!panel.contains("PairPos")) panel.remove("PairSlot");
        });
        return found[0];
    }

    private static BlockState panelState(Direction facing, Direction otherFacing) {
        BlockState state = blockState();
        if(facing == Direction.UP)
            return state.setValue(FactoryPanelBlock.FACE, AttachFace.FLOOR).setValue(FactoryPanelBlock.FACING, horizontalOr(otherFacing));
        if(facing == Direction.DOWN)
            return state.setValue(FactoryPanelBlock.FACE, AttachFace.CEILING).setValue(FactoryPanelBlock.FACING, horizontalOr(otherFacing));
        return state.setValue(FactoryPanelBlock.FACE, AttachFace.WALL).setValue(FactoryPanelBlock.FACING, facing);
    }

    private static BlockState blockState() {
        return com.simibubi.create.AllBlocks.FACTORY_GAUGE.getDefaultState();
    }

    private static Direction horizontalOr(Direction direction) {
        return direction.getAxis().isHorizontal() ? direction : Direction.NORTH;
    }

    private static FactoryPanelBlock.PanelSlot nearestSlot(BlockState state, BlockPos pos, Vec3 point) {
        FactoryPanelBlock.PanelSlot best = FactoryPanelBlock.PanelSlot.BOTTOM_LEFT;
        double bestDistance = Double.MAX_VALUE;
        for(FactoryPanelBlock.PanelSlot candidate : FactoryPanelBlock.PanelSlot.values()) {
            double distance = Vec3.atLowerCornerOf(pos).add(NixieGeometry.point(state, candidate, 1.5 / 16)).distanceToSqr(point);
            if(distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private static Direction nearest(Vec3 vec) {
        return Direction.getNearest(vec.x, vec.y, vec.z);
    }

    private static Direction nearestInPlane(Vec3 vec, Direction normal) {
        Vec3 flat = switch(normal.getAxis()) {
            case X -> new Vec3(0, vec.y, vec.z);
            case Y -> new Vec3(vec.x, 0, vec.z);
            case Z -> new Vec3(vec.x, vec.y, 0);
        };
        return nearest(flat);
    }

    @Override
    public void easyWrite(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        easyWriteSafe(nbt, registries);
    }

    @Override
    public void easyWriteSafe(CompoundTag nbt, HolderLookup.Provider registries) {
        if(pair != null) {
            nbt.put("PairPos", NbtUtils.writeBlockPos(pair.pos()));
            nbt.putInt("PairSlot", pair.slot().ordinal());
        }
        nbt.putInt("Role", role.ordinal());
        nbt.putInt("Toward", toward.get3DDataValue());
        nbt.putBoolean("SecondEdge", preferSecondEdge);
        nbt.putBoolean("DrawsCable", drawsCable);
    }

    @Override
    public void easyRead(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        pair = NbtUtils.readBlockPos(nbt, "PairPos")
                .map(pos -> new FactoryPanelPosition(pos, FactoryPanelBlock.PanelSlot.values()[Math.floorMod(nbt.getInt("PairSlot"), 4)]))
                .orElse(null);
        role = CornerRole.byId(nbt.getInt("Role"));
        toward = Direction.from3DDataValue(nbt.getInt("Toward"));
        preferSecondEdge = nbt.getBoolean("SecondEdge");
        drawsCable = nbt.getBoolean("DrawsCable");
    }

    @Override
    public Item getItem() {
        return EGItems.CORNER_GAUGE.get();
    }

    @Override
    public PartialModel getModel(FactoryPanelBlock.PanelState panelState, FactoryPanelBlock.PanelType panelType) {
        return EGPartialModels.CORNER_PANELS[arrowRotation()];
    }
}
