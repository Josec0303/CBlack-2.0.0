package com.gravedad;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class AgujeroRenderer extends EntityRenderer<AgujeroNegro> {
    private static final ResourceLocation NUCLEO = Gravedad.id("textures/entity/nucleo.png");
    private static final ResourceLocation DISCO = Gravedad.id("textures/entity/disco.png");

    public AgujeroRenderer(EntityRendererProvider.Context c) { super(c); }

    @Override
    public void render(AgujeroNegro e, float yaw, float parcial, PoseStack ps, MultiBufferSource buffers, int light) {
        float t = e.tickCount + parcial;
        // crece al nacer y se encoge antes de desaparecer
        float escala = Math.max(0, Math.min(1, Math.min(t / 15f, (120 - t) / 10f)));

        // disco de acrecion inclinado y girando
        ps.pushPose();
        ps.mulPose(Axis.ZP.rotationDegrees(18));
        ps.mulPose(Axis.YP.rotationDegrees(t * 14));
        cuadro(ps, buffers.getBuffer(RenderType.entityTranslucentEmissive(DISCO)), 3.5f * escala, true);
        ps.popPose();

        // nucleo negro que siempre mira a la camara
        ps.pushPose();
        ps.mulPose(entityRenderDispatcher.cameraOrientation());
        float pulso = 1 + 0.06f * (float) Math.sin(t * 0.5f);
        cuadro(ps, buffers.getBuffer(RenderType.entityTranslucentEmissive(NUCLEO)), 1.4f * escala * pulso, false);
        ps.popPose();
    }

    private static void cuadro(PoseStack ps, VertexConsumer vc, float r, boolean horizontal) {
        PoseStack.Pose p = ps.last();
        float[][] v = {{-r, -r, 0, 0}, {r, -r, 1, 0}, {r, r, 1, 1}, {-r, r, 0, 1}};
        for (float[] a : v)
            vc.addVertex(p, a[0], horizontal ? 0 : a[1], horizontal ? a[1] : 0)
              .setColor(255, 255, 255, 255).setUv(a[2], a[3])
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0)
              .setNormal(p, 0, 1, 0);
    }

    @Override
    public boolean shouldRender(AgujeroNegro e, Frustum f, double x, double y, double z) { return true; }

    @Override
    public ResourceLocation getTextureLocation(AgujeroNegro e) { return NUCLEO; }
}
