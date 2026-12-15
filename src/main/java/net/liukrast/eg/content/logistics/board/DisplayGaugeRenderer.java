package net.liukrast.eg.content.logistics.board;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import com.simibubi.create.foundation.utility.DyeHelper;
import net.minecraft.world.item.DyeColor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.foundation.render.RenderTypes;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.eg.content.logistics.board.corner.CornerPanelBehaviour;
import net.liukrast.eg.content.logistics.board.corner.CornerRole;
import net.liukrast.eg.content.logistics.board.led.LedPanelBehaviour;
import net.liukrast.eg.content.logistics.board.nixie.NixieGeometry;
import net.liukrast.eg.content.logistics.board.nixie.NixiePanelBehaviour;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import net.liukrast.eg.registry.EGPartialModels;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public class DisplayGaugeRenderer {
    public static final float NEEDLE_PIVOT_X = 1.5f / 16;
    public static final float NEEDLE_PIVOT_Z = 1.5f / 16;
    public static final float NEEDLE_SWEEP = 90;
    public static final float NIXIE_TEXT_HEIGHT = 3f / 16;
    public static final float NIXIE_PIXEL = 0.7f / 16;
    public static final float CABLE_HEIGHT = 1.5f / 16;
    public static final float CABLE_TO_EDGE = 4f / 16;
    public static final float CABLE_PAST_EDGE = 2f / 16;

    private static final MethodHandle GET_FONT_SET = findGetFontSet();

    private DisplayGaugeRenderer() {}

    private static MethodHandle findGetFontSet() {
        try {
            Method method = Font.class.getDeclaredMethod("getFontSet", ResourceLocation.class);
            method.setAccessible(true);
            return MethodHandles.lookup().unreflect(method);
        } catch(ReflectiveOperationException exception) {
            return null;
        }
    }

    public static void render(AbstractPanelBehaviour behaviour, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if(behaviour instanceof LedPanelBehaviour led) renderLed(led, ms, buffer, light, overlay);
        else if(behaviour instanceof DialPanelBehaviour dial) renderNeedle(dial, partialTicks, ms, buffer, light, overlay);
        else if(behaviour instanceof NixiePanelBehaviour nixie) renderNixie(nixie, ms, buffer, light, overlay);
        else if(behaviour instanceof CornerPanelBehaviour corner) renderCorner(corner, ms, buffer, light, overlay);
    }

    private static SuperByteBuffer onPanel(PartialModel model, FactoryPanelBehaviour behaviour) {
        BlockState state = behaviour.blockEntity.getBlockState();
        float xRot = FactoryPanelBlock.getXRot(state) + Mth.PI / 2;
        float yRot = FactoryPanelBlock.getYRot(state);
        return CachedBuffers.partial(model, state)
                .rotateCentered(yRot, Direction.UP)
                .rotateCentered(xRot, Direction.EAST)
                .rotateCentered(Mth.PI, Direction.UP)
                .translate(behaviour.slot.xOffset * .5, 0, behaviour.slot.yOffset * .5);
    }

    private static void renderLed(LedPanelBehaviour led, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        int color = led.getColor() & 0xFFFFFF;
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        boolean lit = color != 0;
        onPanel(EGPartialModels.LED_LIGHT, led)
                .color(lit ? r : 40, lit ? g : 40, lit ? b : 40, 255)
                .light(lit ? LightTexture.FULL_BRIGHT : light)
                .overlay(overlay)
                .renderInto(ms, buffer.getBuffer(RenderType.translucent()));
        if(!lit) return;
        onPanel(EGPartialModels.LED_LIGHT, led)
                .color(r * 3 / 4, g * 3 / 4, b * 3 / 4, 255)
                .light(LightTexture.FULL_BRIGHT)
                .overlay(overlay)
                .renderInto(ms, buffer.getBuffer(RenderTypes.additive()));
    }

    private static void renderNeedle(DialPanelBehaviour dial, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float angle = -NEEDLE_SWEEP * dial.needle.getValue(partialTicks);
        onPanel(EGPartialModels.DIAL_NEEDLE, dial)
                .translate(NEEDLE_PIVOT_X, 0, NEEDLE_PIVOT_Z)
                .rotateYDegrees(angle)
                .translate(-NEEDLE_PIVOT_X, 0, -NEEDLE_PIVOT_Z)
                .light(light)
                .overlay(overlay)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }

    private static void renderNixie(NixiePanelBehaviour nixie, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        String glyph = nixie.getGlyph();
        if(!glyph.isEmpty()) renderGlyph(nixie, glyph, ms, buffer);
        onPanel(EGPartialModels.NIXIE_TUBE, nixie)
                .light(light)
                .overlay(overlay)
                .renderInto(ms, buffer.getBuffer(RenderType.translucent()));
    }

    private static void renderGlyph(NixiePanelBehaviour nixie, String glyph, PoseStack ms, MultiBufferSource buffer) {
        BlockState state = nixie.blockEntity.getBlockState();
        Vec3 center = NixieGeometry.point(state, nixie.slot, NIXIE_TEXT_HEIGHT);
        Vec3 right = NixieGeometry.right(state).normalize();
        Vec3 up = NixieGeometry.up(state).normalize();
        Vec3 out = NixieGeometry.outward(state).normalize();
        ms.pushPose();
        ms.translate(center.x, center.y, center.z);
        ms.mulPose(new Matrix4f(
                (float) right.x, (float) right.y, (float) right.z, 0,
                (float) up.x, (float) up.y, (float) up.z, 0,
                (float) out.x, (float) out.y, (float) out.z, 0,
                0, 0, 0, 1));
        ms.scale(NIXIE_PIXEL, -NIXIE_PIXEL, NIXIE_PIXEL);
        Font font = Minecraft.getInstance().font;
        FormattedCharSequence text = Component.literal(glyph).getVisualOrderText();
        float x = -font.width(text) / 2f + 0.5f;
        float y = -font.lineHeight / 2f + 1;
        int color = DyeHelper.getDyeColors(DyeColor.ORANGE).getFirst();
        font.drawInBatch(text, x, y, color, false, ms.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        ms.popPose();
        flushGlyph(font, glyph, buffer);
    }

    private static void flushGlyph(Font font, String glyph, MultiBufferSource buffer) {
        if(!(buffer instanceof MultiBufferSource.BufferSource source)) return;
        try {
            FontSet fontSet = (FontSet) GET_FONT_SET.invoke(font, Style.DEFAULT_FONT);
            glyph.codePoints().forEach(codePoint -> source.endBatch(fontSet.getGlyph(codePoint).renderType(Font.DisplayMode.NORMAL)));
        } catch(Throwable throwable) {
            source.endBatch();
        }
    }

    private static void renderCorner(CornerPanelBehaviour corner, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if(corner.getPair() == null) return;
        BlockState state = corner.blockEntity.getBlockState();
        Vec3 center = NixieGeometry.point(state, corner.slot, 0);
        Vec3 along = Vec3.atLowerCornerOf(corner.getToward().getNormal());
        Vec3 out = NixieGeometry.outward(state).normalize();
        Vec3 side = along.cross(out);
        ms.pushPose();
        ms.translate(center.x, center.y, center.z);
        ms.mulPose(new Matrix4f(
                (float) along.x, (float) along.y, (float) along.z, 0,
                (float) out.x, (float) out.y, (float) out.z, 0,
                (float) side.x, (float) side.y, (float) side.z, 0,
                0, 0, 0, 1));
        CornerRole role = corner.getRole();
        float length = switch(role) {
            case OUTER -> CABLE_TO_EDGE + CABLE_PAST_EDGE;
            case INNER_LOW -> CABLE_TO_EDGE - CABLE_HEIGHT;
            case INNER_HIGH -> CABLE_TO_EDGE;
        };
        cable(corner, state, ms, buffer, light, overlay, 0, CABLE_HEIGHT, 0, length);
        if(role == CornerRole.INNER_LOW)
            cable(corner, state, ms, buffer, light, overlay, length, CABLE_HEIGHT, 90, 1 - CABLE_HEIGHT);
        ms.popPose();
    }

    private static void cable(CornerPanelBehaviour corner, BlockState state, PoseStack ms, MultiBufferSource buffer, int light, int overlay, float x, float y, float tilt, float length) {
        ms.pushPose();
        ms.translate(x, y, 0);
        ms.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(tilt));
        ms.scale(length * 16, 1, 1);
        CachedBuffers.partial(EGPartialModels.CORNER_CABLE, state)
                .light(light)
                .overlay(overlay)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
        ms.popPose();
    }
}
