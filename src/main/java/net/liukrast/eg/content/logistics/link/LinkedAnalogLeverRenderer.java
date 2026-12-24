package net.liukrast.eg.content.logistics.link;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class LinkedAnalogLeverRenderer extends SmartBlockEntityRenderer<LinkedAnalogLeverBlockEntity> {
    public static final float OFFSET_Y = 2.98f / 16;
    public static final float OFFSET_Z = -2 / 16f;

    public LinkedAnalogLeverRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(LinkedAnalogLeverBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        BlockState state = be.getBlockState();
        VertexConsumer vb = buffer.getBuffer(RenderType.solid());
        float progress = be.getClientState(partialTicks) / 15;
        boolean wall = state.getValue(LinkedControlBlock.FACING).getAxis().isHorizontal();
        float angle = (float) Math.toRadians(90 * (wall ? 1 - progress : progress));
        part(AllPartialModels.ANALOG_LEVER_HANDLE, state)
                .translate(1 / 2f, 1 / 16f, 1 / 2f)
                .rotate(angle, Direction.EAST)
                .translate(-1 / 2f, -1 / 16f, -1 / 2f)
                .light(light)
                .renderInto(ms, vb);
        part(AllPartialModels.ANALOG_LEVER_INDICATOR, state)
                .light(light)
                .color(Color.mixColors(0x2C0300, 0xCD0000, progress))
                .renderInto(ms, vb);
    }

    private static SuperByteBuffer part(PartialModel model, BlockState state) {
        Direction facing = state.getValue(LinkedControlBlock.FACING);
        float x = facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 270;
        float y = switch (facing) {
            case SOUTH -> 0;
            case WEST -> 90;
            case EAST -> 270;
            default -> 180;
        };
        return CachedBuffers.partial(model, state)
                .rotateCentered((float) Math.toRadians(-y), Direction.UP)
                .rotateCentered((float) Math.toRadians(-x), Direction.EAST)
                .translate(0, OFFSET_Y, OFFSET_Z);
    }
}
