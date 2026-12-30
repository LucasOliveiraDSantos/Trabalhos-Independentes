package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.entity.JadeThrownTrident;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

/**
 * Lança/tridente arremessado DEITADO, ponta apontando a direção do voo
 * (igual tridente vanilla), em vez de em pé como o ThrownItemRenderer fazia.
 * O modelo é construído ao longo do eixo +Y (ponta pra cima); aqui giramos
 * o +Y para alinhar com o vetor velocidade.
 */
public final class ThrownWeaponRenderer extends EntityRenderer<JadeThrownTrident> {
    private final net.minecraft.client.renderer.entity.ItemRenderer itemRenderer;

    public ThrownWeaponRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(JadeThrownTrident entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(JadeThrownTrident entity, float yaw, float partial, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        pose.pushPose();
        try {
            Vec3 vel = entity.getDeltaMovement();
            if (vel.lengthSqr() > 1.0E-6D) {
                float yRot = (float) (Mth.atan2(vel.x, vel.z) * Mth.RAD_TO_DEG);
                float tilt = (float) (Mth.atan2(vel.horizontalDistance(), vel.y) * Mth.RAD_TO_DEG);
                pose.mulPose(Axis.YP.rotationDegrees(yRot));
                pose.mulPose(Axis.XP.rotationDegrees(tilt));
            } else {
                // cravada/parada: mantém deitada apontando o yaw da entidade
                pose.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
                pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            }
            pose.scale(1.3F, 1.3F, 1.3F);
            itemRenderer.renderStatic(entity.getItem(), ItemDisplayContext.NONE,
                    light, OverlayTexture.NO_OVERLAY, pose, buffer, entity.level(), entity.getId());
        } catch (Throwable ignored) {
            // projétil nunca pode crashar o jogo
        } finally {
            pose.popPose();
        }
        super.render(entity, yaw, partial, pose, buffer, light);
    }
}
