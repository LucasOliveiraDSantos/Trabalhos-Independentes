package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.entity.JadeThrownTrident;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ThrownWeaponRenderer extends EntityRenderer<JadeThrownTrident> {
   private static final ResourceLocation SOLID = ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
   private static final Map<Integer, Integer> STUCK_SEEN = new HashMap<>();
   private final ItemRenderer itemRenderer;

   public ThrownWeaponRenderer(Context var1) {
      super(var1);
      this.itemRenderer = var1.getItemRenderer();
      this.shadowRadius = 0.0F;
   }

   public ResourceLocation getTextureLocation(JadeThrownTrident var1) {
      return TextureAtlas.LOCATION_BLOCKS;
   }

   public void render(JadeThrownTrident var1, float var2, float var3, PoseStack var4, MultiBufferSource var5, int var6) {
      var4.pushPose();

      try {
         Vec3 var7 = var1.getDeltaMovement();
         if (var7.lengthSqr() > 1.0E-6) {
            float var8 = (float)(Mth.atan2(var7.x, var7.z) * 180.0F / (float)Math.PI);
            float var9 = (float)(Mth.atan2(var7.horizontalDistance(), var7.y) * 180.0F / (float)Math.PI);
            var4.mulPose(Axis.YP.rotationDegrees(var8));
            var4.mulPose(Axis.XP.rotationDegrees(var9));
         } else {
            var4.mulPose(Axis.YP.rotationDegrees(var1.getStuckYaw()));
            var4.mulPose(Axis.XP.rotationDegrees(var1.getStuckPitch()));
         }

         var4.scale(1.3F, 1.3F, 1.3F);
         this.itemRenderer.renderStatic(var1.getItem(), ItemDisplayContext.NONE, var6, OverlayTexture.NO_OVERLAY, var4, var5, var1.level(), var1.getId());
      } catch (Throwable var15) {
      } finally {
         var4.popPose();
      }

      try {
         this.renderVines(var1, var3, var4, var5, var6);
      } catch (Throwable var14) {
      }

      super.render(var1, var2, var3, var4, var5, var6);
   }

   private void renderVines(JadeThrownTrident var1, float var2, PoseStack var3, MultiBufferSource var4, int var5) {
      byte var6 = var1.getState();
      if (var6 == 0) {
         STUCK_SEEN.remove(var1.getId());
      } else {
         int var7 = STUCK_SEEN.computeIfAbsent(var1.getId(), var1x -> var1.tickCount);
         float var8 = var1.tickCount - var7 + var2;
         float var9 = Mth.clamp(var8 / 28.0F, 0.0F, 1.0F);
         var9 = var9 * var9 * (3.0F - 2.0F * var9);
         float var10 = (var1.tickCount + var2) * 0.08F;
         boolean var11 = "spear".equals(TransmutableItem.getForm(var1.getItem()));
         Vec3 var12 = interp(var1, var2);
         VertexConsumer var13 = var4.getBuffer(RenderType.entityTranslucentCull(SOLID));
         Pose var14 = var3.last();
         if (var6 == 2) {
            if (var1.level().getEntity(var1.getTargetId()) instanceof LivingEntity var16 && var16.isAlive()) {
               Vec3 var17 = interp(var16, var2).subtract(var12);
               this.wrapMob(var13, var14, var17, var16.getBbWidth(), var16.getBbHeight(), var9, var10, var11 ? 3 : 2, true);
            }
         } else if (!var11) {
            this.groundTendrils(var13, var14, var9, var10, var1.getId());
            AABB var22 = var1.getBoundingBox().inflate(4.0, 2.0, 4.0);
            int var23 = 0;

            for (LivingEntity var18 : var1.level().getEntitiesOfClass(LivingEntity.class, var22, var0 -> var0.isAlive() && !(var0 instanceof Player))) {
               if (var23++ >= 6) {
                  break;
               }

               Vec3 var19 = interp(var18, var2).subtract(var12);
               float var20 = Mth.clamp(var9 * 1.6F - (float)var19.horizontalDistance() * 0.14F, 0.0F, 1.0F);
               if (var20 > 0.0F) {
                  this.wrapMob(var13, var14, var19, var18.getBbWidth(), var18.getBbHeight(), var20, var10 + var23, 2, false);
               }
            }
         }
      }
   }

   private static Vec3 interp(Entity var0, float var1) {
      return new Vec3(Mth.lerp(var1, var0.xOld, var0.getX()), Mth.lerp(var1, var0.yOld, var0.getY()), Mth.lerp(var1, var0.zOld, var0.getZ()));
   }

   private void wrapMob(VertexConsumer var1, Pose var2, Vec3 var3, float var4, float var5, float var6, float var7, int var8, boolean var9) {
      double var10 = Math.max(0.34, var4 * 0.62);

      for (int var12 = 0; var12 < var8; var12++) {
         double var13 = var12 * ((Math.PI * 2) / var8) + 0.7;
         ArrayList var15 = new ArrayList();
         if (var9) {
            var15.add(Vec3.ZERO);
            var15.add(new Vec3(var3.x * 0.55, var3.y + var5 * 0.45, var3.z * 0.55));
         } else {
            var15.add(new Vec3(var3.x + Math.cos(var13) * var10 * 1.8, var3.y - 0.05, var3.z + Math.sin(var13) * var10 * 1.8));
         }

         byte var16 = 26;

         for (int var17 = 0; var17 <= var16; var17++) {
            double var18 = (double)var17 / var16;
            double var20 = var13 + var18 * Math.PI * 4.5 + Math.sin(var7 + var18 * 5.0) * 0.06;
            double var22 = var10 * (1.0 - var18 * 0.25);
            var15.add(new Vec3(var3.x + Math.cos(var20) * var22, var3.y + 0.05 + var18 * var5 * 0.92, var3.z + Math.sin(var20) * var22));
         }

         this.tube(var1, var2, var15, 0.055F, var6, var12);
      }
   }

   private void groundTendrils(VertexConsumer var1, Pose var2, float var3, float var4, int var5) {
      byte var6 = 10;

      for (int var7 = 0; var7 < var6; var7++) {
         double var8 = var7 * ((Math.PI * 2) / var6) + var5 % 7 * 0.3;
         double var10 = 2.2 + (var7 * 37 + var5) % 10 * 0.18;
         ArrayList var12 = new ArrayList();
         byte var13 = 18;

         for (int var14 = 0; var14 <= var13; var14++) {
            double var15 = (double)var14 / var13;
            double var17 = var8 + Math.sin(var15 * 6.0 + var7) * 0.35;
            double var19 = var15 * var10;
            double var21 = var15 > 0.8 ? (var15 - 0.8) * 2.2 : 0.0;
            var12.add(new Vec3(Math.cos(var17) * var19, -0.08 + Math.sin(var15 * 9.0 + var4) * 0.03 + var21 * var21, Math.sin(var17) * var19));
         }

         float var23 = Mth.clamp(var3 * 1.3F - var7 * 0.03F, 0.0F, 1.0F);
         this.tube(var1, var2, var12, 0.06F, var23, var7);
      }
   }

   private void tube(VertexConsumer var1, Pose var2, List<Vec3> var3, float var4, float var5, int var6) {
      if (!(var5 <= 0.0F) && var3.size() >= 2) {
         int var7 = var3.size() - 1;
         float var8 = var5 * var7;
         int var9 = Math.min(var7, (int)Math.floor(var8));
         int[] var10 = new int[]{34, 92 + var6 % 3 * 14, 38};
         int[] var11 = new int[]{96, 196, 74};
         Object var12 = null;
         Vec3[] var13 = null;

         for (int var14 = 0; var14 <= var9; var14++) {
            Vec3 var15;
            double var16;
            if (var14 >= var9 && !(var8 >= var7)) {
               double var18 = var8 - var9;
               var15 = ((Vec3)var3.get(var9)).lerp((Vec3)var3.get(var9 + 1), var18);
               var16 = var8 / var7;
            } else {
               var15 = (Vec3)var3.get(var14);
               var16 = (double)var14 / var7;
            }

            Vec3 var30 = var14 < var7
               ? ((Vec3)var3.get(Math.min(var14 + 1, var7))).subtract((Vec3)var3.get(var14))
               : ((Vec3)var3.get(var7)).subtract((Vec3)var3.get(var7 - 1));
            if (var30.lengthSqr() < 1.0E-8) {
               var30 = new Vec3(0.0, 1.0, 0.0);
            }

            var30 = var30.normalize();
            Vec3 var19 = var30.cross(new Vec3(0.0, 1.0, 0.0));
            if (var19.lengthSqr() < 1.0E-6) {
               var19 = var30.cross(new Vec3(1.0, 0.0, 0.0));
            }

            var19 = var19.normalize();
            Vec3 var20 = var19.cross(var30).normalize();
            float var21 = var4 * (float)(1.0 - var16 * 0.55) * (var14 == var9 && var8 < var7 ? 0.45F : 1.0F);
            Vec3[] var22 = new Vec3[4];

            for (int var23 = 0; var23 < 4; var23++) {
               double var24 = var23 * Math.PI / 2.0 + (Math.PI / 4);
               var22[var23] = var15.add(var19.scale(Math.cos(var24) * var21)).add(var20.scale(Math.sin(var24) * var21));
            }

            if (var13 != null) {
               int var33 = (int)Mth.lerp(var16, var10[0], var11[0]);
               int var34 = (int)Mth.lerp(var16, var10[1], var11[1]);
               int var25 = (int)Mth.lerp(var16, var10[2], var11[2]);

               for (int var26 = 0; var26 < 4; var26++) {
                  int var27 = (var26 + 1) % 4;
                  this.quad(var1, var2, var13[var26], var13[var27], var22[var27], var22[var26], var33, var34, var25, 255);
               }

               if (var14 % 5 == 2) {
                  Vec3 var35 = var19.scale((var6 + var14) % 2 == 0 ? 1.0 : -1.0);
                  Vec3 var36 = var15.add(var35.scale(0.22)).add(0.0, 0.1, 0.0);
                  Vec3 var28 = var15.add(var35.scale(0.1)).add(var20.scale(0.07));
                  Vec3 var29 = var15.add(var35.scale(0.1)).add(var20.scale(-0.07));
                  this.quad(var1, var2, var15, var28, var36, var29, 70, 170, 60, 255);
                  this.quad(var1, var2, var28, var15, var29, var36, 52, 140, 48, 255);
               }
            }

            var13 = var22;
         }
      }
   }

   private void quad(VertexConsumer var1, Pose var2, Vec3 var3, Vec3 var4, Vec3 var5, Vec3 var6, int var7, int var8, int var9, int var10) {
      this.vertex(var1, var2, var3, 0.0F, 0.0F, var7, var8, var9, var10);
      this.vertex(var1, var2, var4, 1.0F, 0.0F, var7, var8, var9, var10);
      this.vertex(var1, var2, var5, 1.0F, 1.0F, var7, var8, var9, var10);
      this.vertex(var1, var2, var6, 0.0F, 1.0F, var7, var8, var9, var10);
   }

   private void vertex(VertexConsumer var1, Pose var2, Vec3 var3, float var4, float var5, int var6, int var7, int var8, int var9) {
      var1.addVertex(var2, (float)var3.x, (float)var3.y, (float)var3.z)
         .setColor(var6, var7, var8, var9)
         .setUv(var4, var5)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var2, 0.0F, 1.0F, 0.0F);
   }
}
