package net.liukrast.eg.content.logistics.board;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

public final class GaugeRenderTypes extends RenderStateShard {
    // Iris draws buffers by type, in any order: without depth the glass never hides what is inside it
    public static final RenderType GLASS = RenderType.create("extra_gauges:glass", DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, 1536, true, true,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_TRANSLUCENT_SHADER)
                    .setTextureState(BLOCK_SHEET_MIPPED)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setLightmapState(LIGHTMAP)
                    .setOutputState(TRANSLUCENT_TARGET)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(true));

    private GaugeRenderTypes() {
        super(null, null, null);
    }
}
