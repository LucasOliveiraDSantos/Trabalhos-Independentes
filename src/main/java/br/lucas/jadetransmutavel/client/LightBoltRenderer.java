package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.entity.JadeLightBolt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class LightBoltRenderer extends EntityRenderer<JadeLightBolt> {
   private static final ResourceLocation FLAME = ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "textures/entity/aura_flame.png");
   private static final ResourceLocation SOLID = ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
   private static final int FULL_BRIGHT = 15728880;

   public LightBoltRenderer(Context var1) {
      super(var1);
   }

   public ResourceLocation getTextureLocation(JadeLightBolt var1) {
      return FLAME;
   }

   public void render(JadeLightBolt var1, float var2, float var3, PoseStack var4, MultiBufferSource var5, int var6) {
      Vec3 var7 = var1.getDeltaMovement();
      var4.pushPose();

      try {
         if (var7.lengthSqr() > 1.0E-6) {
            float var8 = (float)(Mth.atan2(var7.x, var7.z) * 180.0F / (float)Math.PI);
            float var9 = (float)(Mth.atan2(var7.y, var7.horizontalDistance()) * 180.0F / (float)Math.PI);
            var4.mulPose(Axis.YP.rotationDegrees(var8));
            var4.mulPose(Axis.XP.rotationDegrees(-var9));
         }

         float var17 = 1.0F + 0.15F * Mth.sin((var1.tickCount + var3) * 1.4F);
         VertexConsumer var18 = var5.getBuffer(RenderType.energySwirl(FLAME, var1.tickCount * 0.01F, -var1.tickCount * 0.09F));
         box(var4, var18, 0.17F * var17, 0.95F, 255, 190, 30, 150);
         VertexConsumer var10 = var5.getBuffer(RenderType.energySwirl(SOLID, var1.tickCount * 0.01F, -var1.tickCount * 0.09F));
         box(var4, var10, 0.115F * var17, 0.9F, 255, 205, 45, 255);
         VertexConsumer var11 = var5.getBuffer(RenderType.energySwirl(SOLID, var1.tickCount * 0.01F, -var1.tickCount * 0.09F));
         box(var4, var11, 0.065F * var17, 1.0F, 255, 252, 215, 255);
      } catch (Throwable var15) {
      } finally {
         var4.popPose();
      }

      super.render(var1, var2, var3, var4, var5, var6);
   }

   private static void box(PoseStack var0, VertexConsumer var1, float var2, float var3, int var4, int var5, int var6, int var7) {
      Matrix4f var8 = var0.last().pose();
      float var9 = -var3 * 0.35F;
      float var10 = var3 * 0.65F;
      quad(var8, var1, -var2, -var2, var10, var2, -var2, var10, var2, var2, var10, -var2, var2, var10, var4, var5, var6, var7);
      quad(var8, var1, var2, -var2, var9, -var2, -var2, var9, -var2, var2, var9, var2, var2, var9, var4, var5, var6, var7);
      quad(var8, var1, -var2, var2, var9, -var2, var2, var10, var2, var2, var10, var2, var2, var9, var4, var5, var6, var7);
      quad(var8, var1, -var2, -var2, var10, -var2, -var2, var9, var2, -var2, var9, var2, -var2, var10, var4, var5, var6, var7);
      quad(var8, var1, var2, -var2, var10, var2, -var2, var9, var2, var2, var9, var2, var2, var10, var4, var5, var6, var7);
      quad(var8, var1, -var2, -var2, var9, -var2, -var2, var10, -var2, var2, var10, -var2, var2, var9, var4, var5, var6, var7);
   }

   private static void quad(
      Matrix4f var0,
      VertexConsumer var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      int var14,
      int var15,
      int var16,
      int var17
   ) {
      vertex(var0, var1, var2, var3, var4, 0.0F, 1.0F, var14, var15, var16, var17);
      vertex(var0, var1, var5, var6, var7, 1.0F, 1.0F, var14, var15, var16, var17);
      vertex(var0, var1, var8, var9, var10, 1.0F, 0.0F, var14, var15, var16, var17);
      vertex(var0, var1, var11, var12, var13, 0.0F, 0.0F, var14, var15, var16, var17);
   }

   private static void vertex(
      Matrix4f var0, VertexConsumer var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8, int var9, int var10
   ) {
      var1.addVertex(var0, var2, var3, var4)
         .setColor(var7, var8, var9, var10)
         .setUv(var5, var6)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(0.0F, 1.0F, 0.0F);
   }
}
