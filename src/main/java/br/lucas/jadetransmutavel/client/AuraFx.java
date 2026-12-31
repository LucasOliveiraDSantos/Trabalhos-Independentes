package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.client.anim.CinematicFx;
import br.lucas.jadetransmutavel.entity.ElementalMob;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item;
import net.neoforged.neoforge.client.event.RenderPlayerEvent.Post;
import org.joml.Vector3f;

@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class AuraFx {
   private static final ResourceLocation FLAME = ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "textures/entity/aura_flame.png");
   private static final ResourceLocation SOLID = ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "textures/entity/aura_solid.png");
   private static boolean renderingWeaponAura = false;
   private static float shieldBlockBlend = 0.0F;
   private static long shieldBlendTime = 0L;
   private static boolean shieldPosePushed = false;
   private static final int FULL_BRIGHT = 15728880;

   private AuraFx() {
   }

   private static int[] saturate(int[] var0, float var1) {
      float var2 = (var0[0] + var0[1] + var0[2]) / 3.0F;
      int[] var3 = new int[3];

      for (int var4 = 0; var4 < 3; var4++) {
         var3[var4] = Math.max(0, Math.min(255, Math.round(var2 + (var0[var4] - var2) * var1)));
      }

      return var3;
   }

   private static int[] colorFor(String var0) {
      int var1 = JadeQuality.auraSaturation();
      int[] var2 = saturate(JadeQuality.auraColor(), 0.4F + var1 / 100.0F * 1.1F);
      float var3 = 0.9F + JadeQuality.auraBrightness() / 200.0F * 1.85F;
      float var4 = 0.12F + JadeQuality.auraBrightness() / 200.0F * 0.55F;

      for (int var5 = 0; var5 < 3; var5++) {
         int var6 = Math.min(255, Math.round(var2[var5] * var3));
         var2[var5] = Math.min(255, Math.round(var6 + (255 - var6) * var4));
      }

      return var2;
   }

   private static int auraAlpha() {
      return Math.max(110, Math.min(255, Math.round(125.0F + JadeQuality.auraBrightness() * 0.75F)));
   }

   private static int[] lightFor(int[] var0) {
      int[] var1 = new int[]{(var0[0] + 510) / 3, (var0[1] + 510) / 3, (var0[2] + 510) / 3};
      return saturate(var1, 1.45F);
   }

   @SubscribeEvent
   public static void onRenderPlayer(Post var0) {
      try {
         Player var1 = var0.getEntity();
         if (var1.isSpectator() || var1.isInvisible()) {
            return;
         }

         ItemStack var2 = var1.getMainHandItem();
         if (!(var2.getItem() instanceof TransmutableItem)) {
            return;
         }

         String var3 = TransmutableItem.getForm(var2);
         int[] var4 = colorFor(var3);
         int[] var5 = lightFor(var4);
         float var6 = var1.tickCount + var0.getPartialTick();
         PoseStack var7 = var0.getPoseStack();
         MultiBufferSource var8 = var0.getMultiBufferSource();
         float var9 = 1.0F + 0.24F * (float)Math.sin(var6 * 0.28F) + 0.1F * (float)Math.sin(var6 * 0.61F + 1.3F);
         var9 *= CinematicFx.auraBoost();
         float var10 = JadeQuality.get().auraScale;
         silhouette(var0, var1, var8.getBuffer(RenderType.entityTranslucentCull(SOLID)), var9 * var10, var4, auraAlpha(), var6);
         if (JadeQuality.get().auraLayers > 1) {
            silhouette(var0, var1, var8.getBuffer(RenderType.entityTranslucentCull(SOLID)), var9 * var10 * 0.55F, var5, auraAlpha(), var6);
         }

         if (JadeQuality.get().auraLayers > 2) {
            silhouette(var0, var1, var8.getBuffer(RenderType.entityTranslucentCull(SOLID)), var9 * var10 * 1.5F, var4, Math.max(120, auraAlpha() - 40), var6);
         }

         if (JadeQuality.get().auraExtras) {
            topDispersion(var0, var1, var8.getBuffer(RenderType.entityTranslucentEmissive(FLAME)), var4, var6);
         }

         if (JadeQuality.get().auraExtras) {
            groundWave(var7, var8.getBuffer(RenderType.entityTranslucentEmissive(FLAME)), var6, var4);
         }
      } catch (Throwable var11) {
      }
   }

   @SubscribeEvent
   public static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post var0) {
      try {
         Minecraft var1 = Minecraft.getInstance();
         LocalPlayer var2 = var1.player;
         if (var2 == null || var1.level == null || var2.isSpectator()) {
            return;
         }

         ItemStack var3 = var2.getMainHandItem();
         if (!(var3.getItem() instanceof TransmutableItem)) {
            return;
         }

         RandomSource var4 = var2.getRandom();
         int[] var5 = colorFor("");
         int[] var6 = lightFor(var5);
         DustParticleOptions var7 = new DustParticleOptions(new Vector3f(var5[0] / 255.0F, var5[1] / 255.0F, var5[2] / 255.0F), 1.35F);
         DustParticleOptions var8 = new DustParticleOptions(new Vector3f(var6[0] / 255.0F, var6[1] / 255.0F, var6[2] / 255.0F), 0.9F);

         for (int var9 = 0; var9 < JadeQuality.get().auraBubbles; var9++) {
            double var10 = var4.nextDouble() * Math.PI * 2.0;
            double var12 = 0.27 + var4.nextDouble() * 0.17;
            var1.level
               .addParticle(
                  var9 == 0 ? var8 : var7,
                  var2.getX() + Math.cos(var10) * var12,
                  var2.getY() + var4.nextDouble() * 1.7,
                  var2.getZ() + Math.sin(var10) * var12,
                  Math.cos(var10) * 0.008,
                  0.024 + var4.nextDouble() * 0.028,
                  Math.sin(var10) * 0.012
               );
         }

         if (JadeQuality.get().auraBubbles == 0) {
            return;
         }

         double var18 = Math.toRadians(var2.yBodyRot);
         double var11 = var2.getX() - Math.cos(var18) * 0.42;
         double var13 = var2.getZ() - Math.sin(var18) * 0.42;
         int var15 = Math.max(1, JadeQuality.get().auraBubbles / 3);

         for (int var16 = 0; var16 < var15; var16++) {
            var1.level
               .addParticle(
                  var8,
                  var11 + (var4.nextDouble() - 0.5) * 0.22,
                  var2.getY() + 0.75 + var4.nextDouble() * 1.35,
                  var13 + (var4.nextDouble() - 0.5) * 0.22,
                  0.0,
                  0.03 + var4.nextDouble() * 0.026,
                  0.0
               );
         }
      } catch (Throwable var17) {
      }
   }

   private static void silhouette(Post var0, Player var1, VertexConsumer var2, float var3, int[] var4, int var5, float var6) {
      PoseStack var7 = var0.getPoseStack();
      PlayerModel var8 = (PlayerModel)var0.getRenderer().getModel();
      float var9 = 0.056F * var3;
      var7.pushPose();

      try {
         float var10 = Mth.rotLerp(var0.getPartialTick(), var1.yBodyRotO, var1.yBodyRot);
         var7.mulPose(Axis.YP.rotationDegrees(180.0F - var10));
         if (var1.isFallFlying() || var1.isSwimming()) {
            var7.mulPose(Axis.XP.rotationDegrees(-var1.getXRot()));
         }

         var7.scale(-1.0F, -1.0F, 1.0F);
         var7.translate(0.0, -1.501, 0.0);
         float var11 = 0.0625F;
         diamondPart(var7, var2, var8.head, 0.0F, -8.5F, 0.0F, 4.5F, 4.5F, var11, var9, var4, var5, var6);
         diamondPart(var7, var2, var8.body, 0.0F, -0.5F, 12.0F, 4.5F, 2.5F, var11, var9, var4, var5, var6);
         diamondPart(var7, var2, var8.rightArm, -1.0F, -2.5F, 10.0F, 2.5F, 2.5F, var11, var9, var4, var5, var6);
         diamondPart(var7, var2, var8.leftArm, 1.0F, -2.5F, 10.0F, 2.5F, 2.5F, var11, var9, var4, var5, var6);
         diamondPart(var7, var2, var8.rightLeg, 0.0F, -0.5F, 12.5F, 2.5F, 2.5F, var11, var9, var4, var5, var6);
         diamondPart(var7, var2, var8.leftLeg, 0.0F, -0.5F, 12.5F, 2.5F, 2.5F, var11, var9, var4, var5, var6);
      } finally {
         var7.popPose();
      }
   }

   private static void topDispersion(Post var0, Player var1, VertexConsumer var2, int[] var3, float var4) {
      PoseStack var5 = var0.getPoseStack();
      PlayerModel var6 = (PlayerModel)var0.getRenderer().getModel();
      var5.pushPose();

      try {
         float var7 = Mth.rotLerp(var0.getPartialTick(), var1.yBodyRotO, var1.yBodyRot);
         var5.mulPose(Axis.YP.rotationDegrees(180.0F - var7));
         if (var1.isFallFlying() || var1.isSwimming()) {
            var5.mulPose(Axis.XP.rotationDegrees(-var1.getXRot()));
         }

         var5.scale(-1.0F, -1.0F, 1.0F);
         var5.translate(0.0, -1.501, 0.0);
         float var8 = 0.0625F;
         spikes(var5, var2, var6.head, 0.0F, -8.0F, 4.0F, 4.0F, 14, 8.5F, var8, var3, var4, 0.0F);
         spikes(var5, var2, var6.body, -4.6F, -0.5F, 1.5F, 2.0F, 7, 6.0F, var8, var3, var4, 2.1F);
         spikes(var5, var2, var6.body, 4.6F, -0.5F, 1.5F, 2.0F, 7, 6.0F, var8, var3, var4, 4.2F);
         spikes(var5, var2, var6.rightArm, -1.0F, -2.2F, 2.0F, 2.0F, 6, 5.5F, var8, var3, var4, 1.3F);
         spikes(var5, var2, var6.leftArm, 1.0F, -2.2F, 2.0F, 2.0F, 6, 5.5F, var8, var3, var4, 3.4F);
      } finally {
         var5.popPose();
      }
   }

   private static void spikes(
      PoseStack var0,
      VertexConsumer var1,
      ModelPart var2,
      float var3,
      float var4,
      float var5,
      float var6,
      int var7,
      float var8,
      float var9,
      int[] var10,
      float var11,
      float var12
   ) {
      if (var2.visible) {
         var0.pushPose();

         try {
            var2.translateAndRotate(var0);
            Pose var13 = var0.last();

            for (int var14 = 0; var14 < var7; var14++) {
               double var15 = var14 * Math.PI * 2.0 / var7 + var12;
               float var17 = (var3 + (float)Math.cos(var15) * var5) * var9;
               float var18 = (float)Math.sin(var15) * var6 * var9;
               float var19 = var4 * var9;
               float var20 = var8 * var9 * (0.62F + 0.62F * (float)Math.sin(var11 * 0.78F + var14 * 2.4F + var12 * 3.0F));
               float var21 = 0.65F * var9 * (float)Math.sin(var11 * 1.05F + var14 * 1.9F + var12);
               float var22 = 1.15F * var9;
               short var23 = 165;
               float[][] var24 = new float[][]{{var17 + var22, var18}, {var17, var18 + var22}, {var17 - var22, var18}, {var17, var18 - var22}};

               for (int var25 = 0; var25 < 4; var25++) {
                  int var26 = (var25 + 1) % 4;
                  vertex(var1, var13, var24[var25][0], var19, var24[var25][1], 0.0F, 1.0F, var10, var23);
                  vertex(var1, var13, var24[var26][0], var19, var24[var26][1], 1.0F, 1.0F, var10, var23);
                  vertex(var1, var13, var17 + var21, var19 - var20, var18, 0.5F, 0.0F, var10, 0);
                  vertex(var1, var13, var17 + var21, var19 - var20, var18, 0.5F, 0.0F, var10, 0);
               }
            }
         } finally {
            var0.popPose();
         }
      }
   }

   private static void diamondPart(
      PoseStack var0,
      VertexConsumer var1,
      ModelPart var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      int[] var10,
      int var11,
      float var12
   ) {
      if (var2.visible) {
         var0.pushPose();

         try {
            var2.translateAndRotate(var0);
            float var13 = var3 * var8;
            float var14 = var4 * var8 - var9;
            float var15 = var5 * var8 + var9;
            Pose var16 = var0.last();
            byte var17 = 11;
            float[][] var18 = new float[var17 + 1][];
            float[] var19 = new float[var17 + 1];

            for (int var20 = 0; var20 <= var17; var20++) {
               float var21 = (float)var20 / var17;
               var19[var20] = var14 + (var15 - var14) * var21;
               double var22 = Math.sin(var12 * 0.52F + var21 * 6.5F + var3 * 2.1F)
                  + 0.7 * Math.sin(var12 * 0.97F + var21 * 11.0F)
                  + 0.35 * Math.sin(var12 * 1.61F + var21 * 17.0F);
               float var24 = 1.0F + 0.78F * (float)var22 + 0.38F * (float)Math.sin(var21 * Math.PI);
               float var25 = var6 * var8 + var9 * 1.6F * var24;
               float var26 = var7 * var8 + var9 * 1.6F * var24;
               var18[var20] = new float[]{var13 + var25, var26, var13 - var25, -var26};
            }

            for (int var30 = 0; var30 < var17; var30++) {
               for (int var32 = 0; var32 < 4; var32++) {
                  int var34 = (var32 + 1) % 4;
                  vertex(
                     var1, var16, pxOf(var18[var30], var32, var13), var19[var30], pzOf(var18[var30], var32), var32 / 4.0F, (float)var30 / var17, var10, var11
                  );
                  vertex(
                     var1,
                     var16,
                     pxOf(var18[var30], var34, var13),
                     var19[var30],
                     pzOf(var18[var30], var34),
                     (var32 + 1) / 4.0F,
                     (float)var30 / var17,
                     var10,
                     var11
                  );
                  vertex(
                     var1,
                     var16,
                     pxOf(var18[var30 + 1], var34, var13),
                     var19[var30 + 1],
                     pzOf(var18[var30 + 1], var34),
                     (var32 + 1) / 4.0F,
                     (float)(var30 + 1) / var17,
                     var10,
                     var11
                  );
                  vertex(
                     var1,
                     var16,
                     pxOf(var18[var30 + 1], var32, var13),
                     var19[var30 + 1],
                     pzOf(var18[var30 + 1], var32),
                     var32 / 4.0F,
                     (float)(var30 + 1) / var17,
                     var10,
                     var11
                  );
               }
            }

            float[][] var31 = new float[][]{{var18[var17][0], 0.0F}, {var13, var18[var17][1]}, {var18[var17][2], 0.0F}, {var13, var18[var17][3]}};

            for (int var33 = 3; var33 >= 0; var33--) {
               int var35 = (var33 + 1) % 4;
               vertex(var1, var16, var13, var15, 0.0F, 0.5F, 0.5F, var10, var11);
               vertex(var1, var16, var31[var35][0], var15, var31[var35][1], 0.5F + var31[var35][0], 0.5F + var31[var35][1], var10, var11);
               vertex(var1, var16, var31[var33][0], var15, var31[var33][1], 0.5F + var31[var33][0], 0.5F + var31[var33][1], var10, var11);
               vertex(var1, var16, var31[var33][0], var15, var31[var33][1], 0.5F + var31[var33][0], 0.5F + var31[var33][1], var10, var11);
            }
         } finally {
            var0.popPose();
         }
      }
   }

   private static float pxOf(float[] var0, int var1, float var2) {
      return var1 == 0 ? var0[0] : (var1 == 2 ? var0[2] : var2);
   }

   private static float pzOf(float[] var0, int var1) {
      return var1 == 1 ? var0[1] : (var1 == 3 ? var0[3] : 0.0F);
   }

   public static void shieldBlockTransform(ItemStack var0, ItemDisplayContext var1, boolean var2, PoseStack var3) {
      shieldPosePushed = false;

      try {
         if (!(var0.getItem() instanceof TransmutableItem)) {
            return;
         }

         if (!"shield".equals(TransmutableItem.getForm(var0))) {
            return;
         }

         if (!var1.firstPerson() && var1 != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND && var1 != ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            return;
         }

         Minecraft var4 = Minecraft.getInstance();
         LocalPlayer var5 = var4.player;
         boolean var6 = var5 != null
            && var5.isUsingItem()
            && var5.getUseItem().getItem() instanceof TransmutableItem
            && "shield".equals(TransmutableItem.getForm(var5.getUseItem()))
            && var5.getUsedItemHand() == InteractionHand.OFF_HAND == var2;
         long var7 = System.currentTimeMillis();
         float var9 = shieldBlendTime == 0L ? 0.016F : Math.min(0.1F, (float)(var7 - shieldBlendTime) / 1000.0F);
         shieldBlendTime = var7;
         float var10 = var6 ? 1.0F : 0.0F;
         shieldBlockBlend = shieldBlockBlend + (var10 - shieldBlockBlend) * (1.0F - (float)Math.exp(-var9 * 9.0F));
         if (shieldBlockBlend < 0.01F) {
            shieldBlockBlend = var6 ? shieldBlockBlend : 0.0F;
            if (!var6) {
               return;
            }
         }

         float var11 = shieldBlockBlend;
         float var12 = var11 * var11 * (3.0F - 2.0F * var11);
         float var13 = var2 ? -1.0F : 1.0F;
         float var14 = (float)var7 / 1000.0F;
         var3.pushPose();
         shieldPosePushed = true;
         if (var1.firstPerson()) {
            float var15 = (float)Math.sin(var14 * 2.1F) * 0.012F * var12;
            float var16 = (float)Math.sin(var14 * 1.35F) * 3.0F * var12;
            var3.translate(var13 * -0.045F * var12, (0.1F + var15) * var12, -0.085F * var12);
            var3.mulPose(Axis.YP.rotationDegrees(var13 * (20.0F * var12 + var16)));
            var3.mulPose(Axis.XP.rotationDegrees(-9.0F * var12 + (float)Math.sin(var14 * 1.8F) * 2.0F * var12));
            var3.mulPose(Axis.ZP.rotationDegrees(var13 * (6.0F * var12 + var16 * 0.5F)));
         } else {
            float var18 = (float)Math.sin(var14 * 1.5F) * 3.5F * var12;
            var3.translate(0.0F, 0.02F * var12, -0.06F * var12);
            var3.mulPose(Axis.YP.rotationDegrees(var13 * (68.0F * var12 + var18)));
            var3.mulPose(Axis.ZP.rotationDegrees(var13 * var18 * 0.6F));
         }
      } catch (Throwable var17) {
         if (shieldPosePushed) {
            var3.popPose();
            shieldPosePushed = false;
         }
      }
   }

   public static void shieldBlockPop(PoseStack var0) {
      if (shieldPosePushed) {
         var0.popPose();
         shieldPosePushed = false;
      }
   }

   public static void weaponModelAura(ItemStack var0, ItemDisplayContext var1, boolean var2, PoseStack var3, MultiBufferSource var4, BakedModel var5) {
      if (!renderingWeaponAura) {
         if (var0.getItem() instanceof TransmutableItem) {
            if (var1.firstPerson() || var1 == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || var1 == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
               String var6 = TransmutableItem.getForm(var0);
               int[] var7 = colorFor(var6);
               int[] var8 = lightFor(var7);
               renderingWeaponAura = true;

               try {
                  float var9 = (float)System.currentTimeMillis() / 50.0F;
                  boolean var10 = var6.equals("spear") || var6.equals("trident");
                  float var11 = (var10 ? 1.16F : 1.09F) + 0.075F * (float)Math.sin(var9 * 0.52F) + 0.042F * (float)Math.sin(var9 * 1.08F + 1.7F);
                  float[] var12 = modelCenter(var5);
                  Minecraft var13 = Minecraft.getInstance();
                  float var14 = var13.level == null ? 1.0F : TransmutableItem.transformProgress(var0, var13.level);
                  if (!(var14 < 1.0F)) {
                     float var24 = 1.0F + (var11 - 1.0F) * JadeQuality.get().auraScale;
                     drawModelShell(var1, var2, var3, var4, var5, var12, var24, var7, var10 ? 235 : 200);
                     drawModelShell(var1, var2, var3, var4, var5, var12, 1.0F + (var24 - 1.0F) * 0.55F, var8, var10 ? 140 : 105);
                     if (var6.equals("bow")) {
                        bowChargeOrb(var1, var2, var3, var4, var5, var9);
                     }

                     return;
                  }

                  float var15 = 1.0F - (1.0F - var14) * (1.0F - var14) * (1.0F - var14);
                  float var16 = 1.0F + 0.16F * (float)Math.sin(var14 * 22.0F) * (1.0F - var14);
                  float var17 = (0.22F + 1.05F * var15) * var16;
                  int[] var18 = new int[]{205, 70, 235};
                  drawModelShell(var1, var2, var3, var4, var5, var12, var17, var18, (int)(235.0F * (1.0F - var14 * 0.35F)));
                  drawModelShell(var1, var2, var3, var4, var5, var12, var17 * 0.72F, var8, 190);
               } catch (Throwable var22) {
                  return;
               } finally {
                  renderingWeaponAura = false;
               }
            }
         }
      }
   }

   private static float[] modelCenter(BakedModel var0) {
      float[] var1 = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
      float[] var2 = new float[]{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
      RandomSource var3 = RandomSource.create(42L);
      ArrayList var4 = new ArrayList();

      for (Direction var8 : Direction.values()) {
         var4.add(var0.getQuads(null, var8, var3));
      }

      var4.add(var0.getQuads(null, null, var3));

      for (List var15 : var4) {
         for (BakedQuad var17 : var15) {
            int[] var9 = var17.getVertices();
            int var10 = var9.length / 4;

            for (int var11 = 0; var11 < 4; var11++) {
               for (int var12 = 0; var12 < 3; var12++) {
                  float var13 = Float.intBitsToFloat(var9[var11 * var10 + var12]);
                  var1[var12] = Math.min(var1[var12], var13);
                  var2[var12] = Math.max(var2[var12], var13);
               }
            }
         }
      }

      return var1[0] == Float.MAX_VALUE
         ? new float[]{0.5F, 0.5F, 0.5F}
         : new float[]{(var1[0] + var2[0]) / 2.0F, (var1[1] + var2[1]) / 2.0F, (var1[2] + var2[2]) / 2.0F};
   }

   private static void drawModelShell(
      ItemDisplayContext var0, boolean var1, PoseStack var2, MultiBufferSource var3, BakedModel var4, float[] var5, float var6, int[] var7, int var8
   ) {
      VertexConsumer var9 = var3.getBuffer(RenderType.entityTranslucentCull(SOLID));
      var2.pushPose();

      try {
         var4.getTransforms().getTransform(var0).apply(var1, var2);
         var2.translate(var5[0] - 0.5, var5[1] - 0.5, var5[2] - 0.5);
         var2.scale(var6, var6, var6);
         var2.translate(-var5[0], -var5[1], -var5[2]);
         Pose var10 = var2.last();
         RandomSource var11 = RandomSource.create(42L);

         for (Direction var15 : Direction.values()) {
            drawQuads(var9, var10, var4.getQuads(null, var15, var11), var7, var8);
         }

         drawQuads(var9, var10, var4.getQuads(null, null, var11), var7, var8);
      } finally {
         var2.popPose();
      }
   }

   private static void drawQuads(VertexConsumer var0, Pose var1, List<BakedQuad> var2, int[] var3, int var4) {
      for (BakedQuad var6 : var2) {
         int[] var7 = var6.getVertices();
         int var8 = var7.length / 4;

         for (int var9 = 3; var9 >= 0; var9--) {
            float var10 = Float.intBitsToFloat(var7[var9 * var8]);
            float var11 = Float.intBitsToFloat(var7[var9 * var8 + 1]);
            float var12 = Float.intBitsToFloat(var7[var9 * var8 + 2]);
            vertex(var0, var1, var10, var11, var12, (var10 + var12) * 1.5F, var11 * 1.5F, var3, var4);
         }
      }
   }

   private static void bowChargeOrb(ItemDisplayContext var0, boolean var1, PoseStack var2, MultiBufferSource var3, BakedModel var4, float var5) {
      LocalPlayer var6 = Minecraft.getInstance().player;
      if (var6 != null && var6.isUsingItem()) {
         if (var6.getUseItem().getItem() instanceof TransmutableItem && TransmutableItem.getForm(var6.getUseItem()).equals("bow")) {
            float var7 = Math.min(1.0F, var6.getTicksUsingItem() / 22.0F);
            float var8 = 0.05F + var7 * 0.19F;
            var8 *= 1.0F + 0.1F * (float)Math.sin(var5 * 1.6F);
            octahedron(var0, var1, var2, var3, var4, var8 * 1.55F, new int[]{255, 170, 30}, 110, FLAME, var5);
            octahedron(var0, var1, var2, var3, var4, var8, new int[]{255, 214, 60}, 255, SOLID, var5);
            octahedron(var0, var1, var2, var3, var4, var8 * 0.55F, new int[]{255, 250, 220}, 255, SOLID, -var5);
         }
      }
   }

   private static void octahedron(
      ItemDisplayContext var0,
      boolean var1,
      PoseStack var2,
      MultiBufferSource var3,
      BakedModel var4,
      float var5,
      int[] var6,
      int var7,
      ResourceLocation var8,
      float var9
   ) {
      VertexConsumer var10 = var3.getBuffer(RenderType.energySwirl(var8, var9 * 0.01F, -var9 * 0.06F));
      var2.pushPose();

      try {
         var4.getTransforms().getTransform(var0).apply(var1, var2);
         var2.translate(0.5, 0.5, 0.5);
         var2.mulPose(Axis.YP.rotationDegrees(var9 * 9.0F));
         Pose var11 = var2.last();
         float[][] var12 = new float[][]{{var5, 0.0F, 0.0F}, {0.0F, 0.0F, var5}, {-var5, 0.0F, 0.0F}, {0.0F, 0.0F, -var5}};

         for (int var13 = 0; var13 < 4; var13++) {
            int var14 = (var13 + 1) % 4;
            vertex(var10, var11, var12[var13][0], 0.0F, var12[var13][2], 0.0F, 1.0F, var6, var7);
            vertex(var10, var11, var12[var14][0], 0.0F, var12[var14][2], 1.0F, 1.0F, var6, var7);
            vertex(var10, var11, 0.0F, var5 * 1.7F, 0.0F, 0.5F, 0.0F, var6, var7);
            vertex(var10, var11, 0.0F, var5 * 1.7F, 0.0F, 0.5F, 0.0F, var6, var7);
            vertex(var10, var11, var12[var14][0], 0.0F, var12[var14][2], 1.0F, 1.0F, var6, var7);
            vertex(var10, var11, var12[var13][0], 0.0F, var12[var13][2], 0.0F, 1.0F, var6, var7);
            vertex(var10, var11, 0.0F, -var5 * 1.7F, 0.0F, 0.5F, 0.0F, var6, var7);
            vertex(var10, var11, 0.0F, -var5 * 1.7F, 0.0F, 0.5F, 0.0F, var6, var7);
         }
      } finally {
         var2.popPose();
      }
   }

   private static void forceField(PoseStack var0, VertexConsumer var1, float var2) {
      int[] var3 = new int[]{215, 0, 255};
      int[] var4 = new int[]{205, 140, 255};
      float var5 = 1.0F + 0.035F * (float)Math.sin(var2 * 0.45F);
      float var6 = 1.61F * var5;
      float var7 = 1.05F;
      byte var8 = 10;
      byte var9 = 18;
      Pose var10 = var0.last();

      for (int var11 = 0; var11 < var8; var11++) {
         double var12 = (-Math.PI / 2) + Math.PI * var11 / var8;
         double var14 = (-Math.PI / 2) + Math.PI * (var11 + 1) / var8;

         for (int var16 = 0; var16 < var9; var16++) {
            double var17 = var16 * Math.PI * 2.0 / var9 + var2 * 0.02F;
            double var19 = (var16 + 1) * Math.PI * 2.0 / var9 + var2 * 0.02F;
            int var21 = (var11 + var16) % 2 == 0 ? 70 : 42;
            int[] var22 = (var11 + var16) % 2 == 0 ? var3 : var4;
            float var23 = (float)var16 / var9 * 4.0F;
            float var24 = (float)(var16 + 1) / var9 * 4.0F;
            float var25 = (float)var11 / var8;
            float var26 = (float)(var11 + 1) / var8;
            vertex(
               var1, var10, sph(var6, var7, var12, var17, 0), sph(var6, var7, var12, var17, 1), sph(var6, var7, var12, var17, 2), var23, var25, var22, var21
            );
            vertex(
               var1, var10, sph(var6, var7, var12, var19, 0), sph(var6, var7, var12, var19, 1), sph(var6, var7, var12, var19, 2), var24, var25, var22, var21
            );
            vertex(
               var1, var10, sph(var6, var7, var14, var19, 0), sph(var6, var7, var14, var19, 1), sph(var6, var7, var14, var19, 2), var24, var26, var22, var21
            );
            vertex(
               var1, var10, sph(var6, var7, var14, var17, 0), sph(var6, var7, var14, var17, 1), sph(var6, var7, var14, var17, 2), var23, var26, var22, var21
            );
         }
      }
   }

   private static float sph(float var0, float var1, double var2, double var4, int var6) {
      return switch (var6) {
         case 0 -> (float)(Math.cos(var2) * Math.cos(var4) * var0);
         case 1 -> var1 + (float)(Math.sin(var2) * var0 * 1.12F);
         default -> (float)(Math.cos(var2) * Math.sin(var4) * var0);
      };
   }

   private static void groundWave(PoseStack var0, VertexConsumer var1, float var2, int[] var3) {
      float var4 = var2 % 42.0F / 42.0F;
      float var5 = 0.38F + var4 * 0.62F;
      int var6 = (int)(140.0F * (1.0F - var4));
      if (var6 > 4) {
         byte var7 = 20;
         var0.pushPose();
         var0.translate(0.0, 0.03, 0.0);
         Pose var8 = var0.last();

         for (int var9 = 0; var9 < var7; var9++) {
            double var10 = var9 * Math.PI * 2.0 / var7;
            double var12 = (var9 + 1) * Math.PI * 2.0 / var7;
            float var14 = var5 * 0.72F;
            vertex(var1, var8, (float)Math.cos(var10) * var14, 0.0F, (float)Math.sin(var10) * var14, (float)var9 / var7, 0.85F, var3, var6);
            vertex(var1, var8, (float)Math.cos(var12) * var14, 0.0F, (float)Math.sin(var12) * var14, (float)(var9 + 1) / var7, 0.85F, var3, var6);
            vertex(var1, var8, (float)Math.cos(var12) * var5, 0.0F, (float)Math.sin(var12) * var5, (float)(var9 + 1) / var7, 0.55F, var3, 0);
            vertex(var1, var8, (float)Math.cos(var10) * var5, 0.0F, (float)Math.sin(var10) * var5, (float)var9 / var7, 0.55F, var3, 0);
         }

         var0.popPose();
      }
   }

   private static void vertex(VertexConsumer var0, Pose var1, float var2, float var3, float var4, float var5, float var6, int[] var7, int var8) {
      var0.addVertex(var1, var2, var3, var4)
         .setColor(var7[0], var7[1], var7[2], var8)
         .setUv(var5, var6)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var1, 0.0F, 1.0F, 0.0F);
   }

   @EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT, bus = Bus.MOD)
   public static final class Renderers {
      private Renderers() {
      }

      @SubscribeEvent
      public static void register(RegisterRenderers var0) {
         var0.registerEntityRenderer((EntityType)JadeTransmutavel.THROWN_WEAPON.get(), ThrownWeaponRenderer::new);
         var0.registerEntityRenderer((EntityType)JadeTransmutavel.LIGHT_BOLT_ENTITY.get(), LightBoltRenderer::new);
         var0.registerEntityRenderer((EntityType)JadeTransmutavel.STONE_JADE_GUARDIAN.get(), StoneJadeGuardianRenderer::new);
         var0.registerEntityRenderer(
            (EntityType)JadeTransmutavel.VOID_COLOSSUS.get(), var0x -> new ElementalMobRenderer(var0x, ElementalMob.Variant.VOID_COLOSSUS)
         );
         var0.registerEntityRenderer(
            (EntityType)JadeTransmutavel.ACID_DEVOURER.get(), var0x -> new ElementalMobRenderer(var0x, ElementalMob.Variant.ACID_DEVOURER)
         );
         var0.registerEntityRenderer(
            (EntityType)JadeTransmutavel.GLACIAL_LAMENT.get(), var0x -> new ElementalMobRenderer(var0x, ElementalMob.Variant.GLACIAL_LAMENT)
         );
         var0.registerEntityRenderer((EntityType)JadeTransmutavel.MAGMA_HOUND.get(), var0x -> new ElementalMobRenderer(var0x, ElementalMob.Variant.MAGMA_HOUND));
         var0.registerEntityRenderer(
            (EntityType)JadeTransmutavel.MAGMA_PILLAR.get(), var0x -> new ElementalMobRenderer(var0x, ElementalMob.Variant.MAGMA_PILLAR)
         );
      }

      @SubscribeEvent
      public static void registerEggColor(Item var0) {
         var0.register((var0x, var1) -> var1 == 0 ? -10855846 : -14622608, new ItemLike[]{(ItemLike)JadeTransmutavel.STONE_JADE_GUARDIAN_EGG.get()});
         var0.register((var0x, var1) -> var1 == 0 ? -14411216 : -3931905, new ItemLike[]{(ItemLike)JadeTransmutavel.VOID_COLOSSUS_EGG.get()});
         var0.register((var0x, var1) -> var1 == 0 ? -13749479 : -7536876, new ItemLike[]{(ItemLike)JadeTransmutavel.ACID_DEVOURER_EGG.get()});
         var0.register((var0x, var1) -> var1 == 0 ? -6301462 : -54742, new ItemLike[]{(ItemLike)JadeTransmutavel.GLACIAL_LAMENT_EGG.get()});
         var0.register((var0x, var1) -> var1 == 0 ? -14018012 : -34304, new ItemLike[]{(ItemLike)JadeTransmutavel.MAGMA_HOUND_EGG.get()});
         var0.register((var0x, var1) -> var1 == 0 ? -13425106 : -15360, new ItemLike[]{(ItemLike)JadeTransmutavel.MAGMA_PILLAR_EGG.get()});
      }
   }
}
