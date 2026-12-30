package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.entity.JadeLightBolt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Projétil do arco: quadrado longo amarelo de energia, orientado pela velocidade. */
public final class LightBoltRenderer extends EntityRenderer<JadeLightBolt> {
    private static final ResourceLocation FLAME = ResourceLocation.fromNamespaceAndPath(
            JadeTransmutavel.MODID, "textures/entity/aura_flame.png");
    // textura opaca quase branca: núcleo PREENCHIDO (a de chama é quase toda
    // transparente e deixava o projétil oco por dentro)
    private static final ResourceLocation SOLID = ResourceLocation.withDefaultNamespace(
            "textures/block/white_concrete.png");
    private static final int FULL_BRIGHT = 15728880;

    public LightBoltRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(JadeLightBolt entity) {
        return FLAME;
    }

    @Override
    public void render(JadeLightBolt entity, float yaw, float partial, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        Vec3 vel = entity.getDeltaMovement();
        pose.pushPose();
        try {
        if (vel.lengthSqr() > 1.0E-6D) {
            float yRot = (float) (Mth.atan2(vel.x, vel.z) * Mth.RAD_TO_DEG);
            float xRot = (float) (Mth.atan2(vel.y, vel.horizontalDistance()) * Mth.RAD_TO_DEG);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(yRot));
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-xRot));
        }
        float pulse = 1.0F + 0.15F * Mth.sin((entity.tickCount + partial) * 1.4F);
        VertexConsumer out = buffer.getBuffer(RenderType.energySwirl(FLAME,
                entity.tickCount * 0.01F, -entity.tickCount * 0.09F));
        // chama externa translúcida ao redor
        box(pose, out, 0.17F * pulse, 0.95F, 255, 190, 30, 150);
        // corpo sólido amarelo preenchido, tipo fireball alongada
        // (consumer novo por camada: nunca reutilizar após flush)
        VertexConsumer body = buffer.getBuffer(RenderType.energySwirl(SOLID,
                entity.tickCount * 0.01F, -entity.tickCount * 0.09F));
        box(pose, body, 0.115F * pulse, 0.9F, 255, 205, 45, 255);
        // núcleo branco-amarelo opaco bem no meio
        VertexConsumer inner = buffer.getBuffer(RenderType.energySwirl(SOLID,
                entity.tickCount * 0.01F, -entity.tickCount * 0.09F));
        box(pose, inner, 0.065F * pulse, 1.0F, 255, 252, 215, 255);
        } catch (Throwable ignored) {
            // projétil nunca pode crashar o jogo
        } finally {
            pose.popPose();
        }
        super.render(entity, yaw, partial, pose, buffer, light);
    }

    private static void box(PoseStack pose, VertexConsumer out, float half, float len,
                            int r, int g, int b, int a) {
        Matrix4f m = pose.last().pose();
        float z0 = -len * 0.35F, z1 = len * 0.65F;
        quad(m, out, -half, -half, z1, half, -half, z1, half, half, z1, -half, half, z1, r, g, b, a);
        quad(m, out, half, -half, z0, -half, -half, z0, -half, half, z0, half, half, z0, r, g, b, a);
        quad(m, out, -half, half, z0, -half, half, z1, half, half, z1, half, half, z0, r, g, b, a);
        quad(m, out, -half, -half, z1, -half, -half, z0, half, -half, z0, half, -half, z1, r, g, b, a);
        quad(m, out, half, -half, z1, half, -half, z0, half, half, z0, half, half, z1, r, g, b, a);
        quad(m, out, -half, -half, z0, -half, -half, z1, -half, half, z1, -half, half, z0, r, g, b, a);
    }

    private static void quad(Matrix4f m, VertexConsumer out,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4,
                             int r, int g, int b, int a) {
        vertex(m, out, x1, y1, z1, 0, 1, r, g, b, a);
        vertex(m, out, x2, y2, z2, 1, 1, r, g, b, a);
        vertex(m, out, x3, y3, z3, 1, 0, r, g, b, a);
        vertex(m, out, x4, y4, z4, 0, 0, r, g, b, a);
    }

    private static void vertex(Matrix4f m, VertexConsumer out, float x, float y, float z,
                               float u, float v, int r, int g, int b, int a) {
        out.addVertex(m, x, y, z).setColor(r, g, b, a).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
    }
}
