package net.liukrast.eg.compat.createfactorycontroller;

import io.github.nbcss.createfactorycontroller.content.block.FactoryControllerBlockEntity;
import io.github.nbcss.createfactorycontroller.content.component.AbstractVirtualComponent;
import io.github.nbcss.createfactorycontroller.content.component.SyncCodecs;
import io.github.nbcss.createfactorycontroller.content.component.VirtualComponentBehaviour;
import io.github.nbcss.createfactorycontroller.content.component.VirtualComponentPosition;
import io.github.nbcss.createfactorycontroller.content.component.connection.Connection;
import io.github.nbcss.createfactorycontroller.content.component.connection.ConnectionCapability;
import io.github.nbcss.createfactorycontroller.content.component.connection.ConnectionValue;
import io.github.nbcss.createfactorycontroller.content.component.connection.NumberConnection;
import io.github.nbcss.createfactorycontroller.content.component.connection.ValidationResult;
import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.registry.EGBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.UUID;

public class IntSelectorComponent extends AbstractVirtualComponent {
    private static final ResourceLocation ID = ExtraGauges.CONSTANTS.id("integer_selector");
    private static final ResourceLocation TEXTURE = ExtraGauges.CONSTANTS.id("textures/block/int_selector.png");
    private static final int LIMIT = 1_000_000;

    public static final Type TYPE = new Type() {
        @Override
        public String id() {
            return ID.toString();
        }

        @Override
        public String order() {
            return "oa2_" + ID;
        }

        @Override
        public List<ResourceLocation> items() {
            return List.of(ID);
        }

        @Override
        public int color() {
            return NumberConnection.COLOR;
        }

        @Override
        public boolean isRequireNetwork() {
            return false;
        }

        @Override
        public VirtualComponentBehaviour create(FactoryControllerBlockEntity controller, VirtualComponentPosition pos, Item item, UUID networkId) {
            return new IntSelectorComponent(controller, pos);
        }

        @Override
        public VirtualComponentBehaviour fromNBT(FactoryControllerBlockEntity controller, CompoundTag tag, HolderLookup.Provider registries) {
            var component = new IntSelectorComponent(controller, VirtualComponentPosition.fromNBT(tag.getCompound("Pos")));
            component.value = clamp(tag.getInt("Value"));
            return component;
        }

        @Override
        public VirtualComponentBehaviour fromClient(RegistryFriendlyByteBuf buf) {
            var component = new IntSelectorComponent(null, SyncCodecs.readPos(buf));
            component.readClientState(buf);
            return component;
        }
    };

    private int value;

    private IntSelectorComponent(FactoryControllerBlockEntity controller, VirtualComponentPosition position) {
        super(controller, position, EGBlocks.INT_SELECTOR.asItem());
    }

    private static int clamp(int value) {
        return Mth.clamp(value, -LIMIT, LIMIT);
    }

    public int getValue() {
        return value;
    }

    public void setValue(int newValue) {
        int clamped = clamp(newValue);
        if (controller == null || clamped == value) return;
        value = clamped;
        publish(NumberConnection.TYPE);
        controller.settleConnections();
        controller.setChanged();
        controller.syncComponentState(position);
    }

    @Override
    public String typeId() {
        return TYPE.id();
    }

    @Override
    public ResourceLocation getTexture() {
        return TEXTURE;
    }

    @Override
    public int getColor() {
        return TYPE.color();
    }

    @Override
    public List<ConnectionCapability> ports() {
        return List.of(new ConnectionCapability(NumberConnection.TYPE, ConnectionCapability.Role.SOURCE));
    }

    @Override
    public ValidationResult validateAsSource(Connection.Type type, VirtualComponentBehaviour sink) {
        return ValidationResult.SUCCESS;
    }

    @Override
    public ConnectionValue outputValue(Connection.Type type) {
        return NumberConnection.TYPE.equals(type) ? new NumberConnection.NumberValue(value) : null;
    }

    @Override
    public void tick() {}

    @Override
    public void writeClient(RegistryFriendlyByteBuf buf) {
        SyncCodecs.writePos(buf, position);
        writeClientState(buf);
    }

    @Override
    public void writeClientState(RegistryFriendlyByteBuf buf) {
        buf.writeInt(value);
    }

    @Override
    public void readClientState(RegistryFriendlyByteBuf buf) {
        value = buf.readInt();
    }

    @Override
    public CompoundTag toNBT(HolderLookup.Provider registries, NbtProfile profile) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Type", typeId());
        tag.put("Pos", position.toNBT());
        tag.putString("Item", getItemId().toString());
        tag.putInt("Value", value);
        return tag;
    }
}
