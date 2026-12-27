package com.gravedad;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class GravedadClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(Gravedad.BOMBA_TIPO, ThrownItemRenderer::new);
        EntityRendererRegistry.register(Gravedad.AGUJERO_TIPO, AgujeroRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlock(Gravedad.GRIETA, RenderType.cutout());
    }
}
