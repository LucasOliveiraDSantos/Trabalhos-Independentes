package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.entity.StoneJadeGuardian;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;

public class StoneJadeGuardianRenderer extends MobRenderer<StoneJadeGuardian, StoneJadeGuardianRenderer.Model> {
   private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "textures/entity/stone_jade_guardian.png");
   private static final ResourceLocation SOLID = ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");

   public StoneJadeGuardianRenderer(Context var1) {
      super(var1, new StoneJadeGuardianRenderer.Model(StoneJadeGuardianRenderer.Model.createBodyLayer().bakeRoot()), 3.2F);
   }

   public ResourceLocation getTextureLocation(StoneJadeGuardian var1) {
      return TEX;
   }

   public void render(StoneJadeGuardian var1, float var2, float var3, PoseStack var4, MultiBufferSource var5, int var6) {
      ((StoneJadeGuardianRenderer.Model)this.model).emergeP = var1.isEmerging() ? Mth.clamp(1.0F - (var1.getEmergeTicks() - var3) / 110.0F, 0.0F, 1.0F) : 1.0F;
      ((StoneJadeGuardianRenderer.Model)this.model).attackP = var1.getAttackAnim(var3);
      ((StoneJadeGuardianRenderer.Model)this.model).surfaceOffset = var1.getSurfaceY() - (float)var1.getY();
      ((StoneJadeGuardianRenderer.Model)this.model).action = var1.getAction();
      int var7 = var1.getAction() == 1 ? 38 : 64;
      ((StoneJadeGuardianRenderer.Model)this.model).actionP = var1.isActing() ? Mth.clamp(1.0F - (var1.getActionTicks() - var3) / var7, 0.0F, 1.0F) : 0.0F;
      ((StoneJadeGuardianRenderer.Model)this.model).entityYaw = var2;
      super.render(var1, var2, var3, var4, var5, var6);

      try {
         this.renderSpores(var1, var4, var5, var3);
         if (var1.isEmerging()) {
            this.renderCrater(var1, var4, var5, var3);
            this.renderTrees(var1, var4, var5, var3);
         }

         this.renderVineWave(var1, var4, var5, var3);
      } catch (Throwable var9) {
      }
   }

   private void renderTrees(StoneJadeGuardian var1, PoseStack var2, MultiBufferSource var3, float var4) {
      float var5 = ((StoneJadeGuardianRenderer.Model)this.model).emergeP;
      float var6 = var1.tickCount + var4;
      VertexConsumer var7 = var3.getBuffer(RenderType.entityTranslucentCull(SOLID));
      var2.pushPose();
      var2.translate(0.0F, ((StoneJadeGuardianRenderer.Model)this.model).surfaceOffset, 0.0F);

      for (int var8 = 0; var8 < 7; var8++) {
         float var9 = var8 * 0.09F;
         float var10 = Mth.clamp((var5 - var9) / 0.65F, 0.0F, 1.0F);
         var10 = var10 * var10 * (3.0F - 2.0F * var10);
         if (!(var10 <= 0.01F)) {
            float var11 = (var8 - 3) * 2.35F + var8 % 2 * 0.7F;
            float var12 = 4.6F + var8 % 3 * 1.9F;
            float var13 = (5.5F + var8 % 3 * 1.8F) * var10;
            float var14 = Mth.sin(var6 * 0.04F + var8 * 1.7F) * 0.05F;
            var2.pushPose();
            var2.translate(var11, 0.0F, var12);
            var2.mulPose(Axis.ZP.rotation(var14));
            var2.mulPose(Axis.XP.rotationDegrees(4.0F + var8 % 3 * 3.0F));

            for (int var15 = 0; var15 < 3; var15++) {
               var2.pushPose();
               var2.translate(Mth.sin(var15 * 1.3F + var8) * 0.22F * var15, var13 * (var15 + 0.5F) / 3.0F, 0.0F);
               var2.mulPose(Axis.ZP.rotationDegrees((var15 - 1) * 6.0F));
               float var16 = (0.85F - var15 * 0.2F) * (0.4F + 0.6F * var10);
               cuboid(var2, var7, var16, var13 / 3.0F + 0.15F, var16, 52, 44, 34);
               var2.popPose();
            }

            for (int var19 = 0; var19 < 4; var19++) {
               var2.pushPose();
               var2.translate(0.0F, var13 * (0.55F + var19 * 0.13F), 0.0F);
               var2.mulPose(Axis.YP.rotation(var19 * 1.7F + var8));
               var2.mulPose(Axis.ZP.rotationDegrees(-52.0F));
               cuboid(var2, var7, 1.7F * var10, 0.2F, 0.2F, 58, 50, 38);
               var2.popPose();
            }

            for (int var20 = 0; var20 < 9; var20++) {
               float var21 = var20 * 2.4F + var8;
               float var17 = (0.7F + var20 % 3 * 0.65F) * var10;
               var2.pushPose();
               var2.translate(Mth.cos(var21) * var17, var13 + var20 % 4 * 0.55F * var10, Mth.sin(var21) * var17);
               var2.mulPose(Axis.YP.rotation(var21 + var6 * 0.01F));
               octahedron(var2, var7, (0.85F + var20 % 3 * 0.3F) * var10, 0.75F, 34, 128 + var20 % 3 * 26, 52, 235, 0.0F);
               if (var20 % 3 == 0) {
                  octahedron(var2, var7, 0.3F * var10, 0.6F, 240, 255, 240, 255, 0.0F);
               }

               var2.popPose();
            }

            var2.popPose();
         }
      }

      var2.popPose();
   }

   private void renderVineWave(StoneJadeGuardian var1, PoseStack var2, MultiBufferSource var3, float var4) {
      VertexConsumer var5 = var3.getBuffer(RenderType.entityTranslucentCull(SOLID));
      float var6 = var1.tickCount + var4;
      if (var1.getAction() == 2) {
         float var7 = ((StoneJadeGuardianRenderer.Model)this.model).actionP * 64.0F;
         if (var7 > 16.0F) {
            float var8 = (var7 - 16.0F) * 0.72F;
            var2.pushPose();
            var2.mulPose(Axis.YP.rotationDegrees(((StoneJadeGuardianRenderer.Model)this.model).entityYaw - var1.getVineYaw()));

            for (int var9 = 0; var9 < 3; var9++) {
               float var10 = (var9 - 1) * 1.15F;
               int var11 = Math.max(2, (int)(var8 / 0.55F));

               for (int var12 = 0; var12 < var11; var12++) {
                  float var13 = 2.0F + var12 * 0.55F;
                  float var14 = Mth.sin(var13 * 1.15F - var6 * 0.55F + var9 * 2.1F) * 0.55F;
                  float var15 = Math.max(0.0F, Mth.sin(var13 * 0.9F - var6 * 0.5F + var9)) * 0.55F;
                  var2.pushPose();
                  var2.translate(var10 + var14, 0.22F + var15, -var13);
                  var2.mulPose(Axis.YP.rotation(Mth.cos(var13 * 1.15F - var6 * 0.55F + var9 * 2.1F) * 0.6F));
                  var2.mulPose(Axis.XP.rotationDegrees(-14.0F + var15 * 30.0F));
                  cuboid(var2, var5, 0.3F, 0.3F, 0.72F, 26, 105, 38);
                  if (var12 % 3 == 0) {
                     octahedron(var2, var5, 0.3F, 0.55F, 70, 200, 80, 255, 0.0F);
                  }

                  var2.popPose();
               }
            }

            var2.popPose();
         }
      }

      int var23 = var1.getVineTargetId();
      if (var23 >= 0 && var1.level().getEntity(var23) instanceof LivingEntity var24) {
         double var26 = var24.getX() - var1.getX();
         double var27 = var24.getZ() - var1.getZ();
         double var28 = var24.getY() - var1.getY();
         float var29 = ((StoneJadeGuardianRenderer.Model)this.model).entityYaw * 0.01745F;
         double var16 = var26 * Mth.cos(var29) - var27 * Mth.sin(var29);
         double var18 = var26 * Mth.sin(var29) + var27 * Mth.cos(var29);
         var2.pushPose();
         var2.translate(var16, var28, var18);

         for (int var20 = 0; var20 < 26; var20++) {
            float var21 = var20 * 0.085F;
            float var22 = var20 * 0.85F + var6 * 0.06F;
            var2.pushPose();
            var2.translate(Mth.cos(var22) * 0.48F, 0.15F + var21, Mth.sin(var22) * 0.48F);
            var2.mulPose(Axis.YP.rotation(-var22));
            cuboid(var2, var5, 0.42F, 0.13F, 0.13F, 24, 110, 40);
            if (var20 % 5 == 0) {
               octahedron(var2, var5, 0.2F, 0.55F, 80, 215, 90, 255, 0.0F);
            }

            var2.popPose();
         }

         var2.popPose();
      }
   }

   private void renderSpores(StoneJadeGuardian var1, PoseStack var2, MultiBufferSource var3, float var4) {
      float var5 = var1.tickCount + var4;
      VertexConsumer var6 = var3.getBuffer(RenderType.entityTranslucentCull(SOLID));

      for (int var7 = 0; var7 < 30; var7++) {
         float var8 = var7 * 2.39996F;
         float var9 = (var5 * 0.006F + var7 % 10 / 10.0F) % 1.0F;
         float var10 = 1.6F + var7 % 5 * 0.55F + Mth.sin(var5 * 0.03F + var8) * 0.35F;
         float var11 = var8 + var5 * 0.012F * (var7 % 2 == 0 ? 1 : -1);
         float var12 = 0.4F + var9 * 11.5F;
         float var13 = Mth.sin(var9 * 3.14159F);
         var2.pushPose();
         var2.translate(Math.cos(var11) * var10, var12, Math.sin(var11) * var10);
         var2.mulPose(Axis.YP.rotation(var8 + var5 * 0.05F));
         var2.mulPose(Axis.ZP.rotation(var5 * 0.04F + var7));
         octahedron(var2, var6, 0.07F + var7 % 3 * 0.035F, 0.55F, 110, 255, 140, (int)(190.0F * var13), 0.0F);
         var2.popPose();
      }
   }

   private void renderCrater(StoneJadeGuardian var1, PoseStack var2, MultiBufferSource var3, float var4) {
      float var5 = ((StoneJadeGuardianRenderer.Model)this.model).emergeP;
      float var6 = var1.getSurfaceY() - (float)var1.getY();
      VertexConsumer var7 = var3.getBuffer(RenderType.entityTranslucentCull(SOLID));
      var2.pushPose();
      var2.translate(0.0, var6 + 0.03, 0.0);

      for (int var8 = 0; var8 < 11; var8++) {
         float var9 = var8 * 0.571F + 0.3F;
         float var10 = (2.6F + var8 % 3 * 1.3F) * Math.min(1.0F, var5 * 2.0F);
         var2.pushPose();
         var2.mulPose(Axis.YP.rotation(var9));
         octahedron(var2, var7, var10 * 0.5F, 0.04F, 30, 42, 26, 225, var10 * 0.5F);
         var2.popPose();
      }

      for (int var20 = 0; var20 < 18; var20++) {
         float var23 = var20 * 0.349F + 0.18F;
         float var26 = var20 % 6 * 0.07F;
         float var11 = Mth.clamp((var5 - var26) / 0.55F, 0.0F, 1.0F);
         if (!(var11 <= 0.0F)) {
            float var12 = var11 * var11 * (3.0F - 2.0F * var11);
            float var13 = var5 > 0.88F ? 1.0F - (var5 - 0.88F) / 0.12F * 0.5F : 1.0F;
            float var14 = 16.0F + var20 * 37 % 28;
            float var15 = 2.0F + var20 % 3 * 0.9F;
            float var16 = 1.4F + var20 % 4 * 0.35F;
            float var17 = 1.9F + var20 % 3 * 0.7F;
            float var18 = 0.5F + var20 % 2 * 0.22F;
            var2.pushPose();
            var2.translate(Math.cos(var23) * var15, -var18 * 0.5F + var12 * var13 * (0.9F + var20 % 3 * 0.45F), Math.sin(var23) * var15);
            var2.mulPose(Axis.YP.rotation(-var23));
            var2.mulPose(Axis.ZP.rotationDegrees(-var14 * var12 * var13));
            var2.mulPose(Axis.XP.rotationDegrees((var20 * 23 % 17 - 8) * var12));
            int var19 = 88 + var20 % 4 * 11;
            cuboid(var2, var7, var17, var18, var16, var19, var19 - 24, var19 - 46);
            var2.popPose();
         }
      }

      for (int var21 = 0; var21 < 12; var21++) {
         float var24 = var21 * 0.524F + 0.45F;
         float var27 = Mth.clamp((var5 - var21 % 4 * 0.08F) / 0.6F, 0.0F, 1.0F);
         if (!(var27 <= 0.0F)) {
            float var29 = var27 * var27 * (3.0F - 2.0F * var27);
            var2.pushPose();
            var2.translate(Math.cos(var24) * 1.7F, 0.0, Math.sin(var24) * 1.7F);
            var2.mulPose(Axis.YP.rotation(-var24));
            var2.mulPose(Axis.ZP.rotationDegrees(-38.0F * var29));
            cuboid(var2, var7, 2.6F * var29 + 0.2F, 0.42F, 0.55F, 34, 84, 40);
            var2.popPose();
         }
      }

      for (int var22 = 0; var22 < 34; var22++) {
         float var25 = var22 * 2.39996F;
         float var28 = (var5 * 2.2F + var22 % 7 / 7.0F) % 1.0F;
         float var30 = 1.2F + var22 % 5 * 0.7F + var28 * 2.4F;
         float var31 = (1.0F - Math.abs(var28 * 2.0F - 1.0F)) * (1.4F + var22 % 4 * 0.7F);
         var2.pushPose();
         var2.translate(Math.cos(var25) * var30, var31, Math.sin(var25) * var30);
         var2.mulPose(Axis.YP.rotation(var25 + var5 * 9.0F));
         var2.mulPose(Axis.ZP.rotation(var5 * 7.0F + var22));
         int var32 = 60 + var22 % 4 * 18;
         octahedron(var2, var7, 0.22F + var22 % 3 * 0.12F, 1.0F, var32, var32 + 30, var32 - 14, 255, 0.0F);
         var2.popPose();
      }

      var2.popPose();
   }

   private static void cuboid(PoseStack var0, VertexConsumer var1, float var2, float var3, float var4, int var5, int var6, int var7) {
      Matrix4f var8 = var0.last().pose();
      float var9 = var2 / 2.0F;
      float var10 = var3 / 2.0F;
      float var11 = var4 / 2.0F;
      float[][] var12 = new float[][]{
         {-var9, -var10, -var11},
         {var9, -var10, -var11},
         {var9, -var10, var11},
         {-var9, -var10, var11},
         {-var9, var10, -var11},
         {var9, var10, -var11},
         {var9, var10, var11},
         {-var9, var10, var11}
      };
      int[][] var13 = new int[][]{{4, 5, 6, 7}, {1, 0, 3, 2}, {0, 1, 5, 4}, {2, 3, 7, 6}, {3, 0, 4, 7}, {1, 2, 6, 5}};
      float[] var14 = new float[]{1.0F, 0.55F, 0.78F, 0.68F, 0.85F, 0.62F};

      for (int var15 = 0; var15 < var13.length; var15++) {
         int var16 = var5;
         int var17 = var6;
         int var18 = var7;
         if (var15 == 0) {
            var16 = 42;
            var17 = 150;
            var18 = 58;
         }

         for (int var22 : var13[var15]) {
            var1.addVertex(var8, var12[var22][0], var12[var22][1], var12[var22][2])
               .setColor((int)(var16 * var14[var15]), (int)(var17 * var14[var15]), (int)(var18 * var14[var15]), 255)
               .setUv(0.5F, 0.5F)
               .setOverlay(OverlayTexture.NO_OVERLAY)
               .setLight(15728880)
               .setNormal(0.0F, 1.0F, 0.0F);
         }
      }
   }

   private static void octahedron(PoseStack var0, VertexConsumer var1, float var2, float var3, int var4, int var5, int var6, int var7, float var8) {
      Matrix4f var9 = var0.last().pose();
      float[][] var10 = new float[][]{
         {var8, var2 * 1.35F * var3, 0.0F},
         {var8, -var2 * 1.35F * var3, 0.0F},
         {var8 + var2, 0.0F, 0.0F},
         {var8 - var2, 0.0F, 0.0F},
         {var8, 0.0F, var2},
         {var8, 0.0F, -var2}
      };
      int[][] var11 = new int[][]{{0, 2, 4}, {0, 4, 3}, {0, 3, 5}, {0, 5, 2}, {1, 4, 2}, {1, 3, 4}, {1, 5, 3}, {1, 2, 5}};

      for (int[] var15 : var11) {
         for (int var19 : var15) {
            var1.addVertex(var9, var10[var19][0], var10[var19][1], var10[var19][2])
               .setColor(var4, var5, var6, var7)
               .setUv(0.5F, 0.5F)
               .setOverlay(OverlayTexture.NO_OVERLAY)
               .setLight(15728880)
               .setNormal(0.0F, 1.0F, 0.0F);
         }
      }
   }

   public static class Model extends EntityModel<StoneJadeGuardian> {
      private static final int TRUNK = 0;
      private static final int ROOT = 1;
      private static final int ARM_L = 2;
      private static final int ARM_R = 3;
      private static final int HEAD = 4;
      private static final int FOLIAGE = 5;
      private static final int FLOWER = 6;
      private static final int VINE = 7;
      private static final int EYE = 8;
      private static final int CORE = 9;
      private static final int HAND_L = 10;
      private static final int HAND_R = 11;
      private static final int LEG_L = 12;
      private static final int LEG_R = 13;
      private static final int APRON = 14;
      private static final int FIST_L = 15;
      private static final int FIST_R = 16;
      private static final int[] PALE = new int[]{0, 0};
      private static final int[] MASK = new int[]{128, 0};
      private static final int[] LEAF = new int[]{256, 0};
      private static final int[] FLOWER_T = new int[]{384, 0};
      private static final int[] DARK = new int[]{0, 128};
      private static final int[] APRON_T = new int[]{128, 128};
      private static final int[] CORE_T = new int[]{256, 128};
      private static final int[] VINE_T = new int[]{384, 128};
      private static final List<StoneJadeGuardianRenderer.Model.Def> DEFS = buildDefs();
      private final List<ModelPart> parts = new ArrayList<>();
      float emergeP = 1.0F;
      float attackP = 0.0F;
      float surfaceOffset = 0.0F;
      float actionP = 0.0F;
      float entityYaw = 0.0F;
      int action = 0;

      Model(ModelPart var1) {
         for (int var2 = 0; var2 < DEFS.size(); var2++) {
            this.parts.add(var1.getChild("p" + var2));
         }
      }

      private static void add(
         List<StoneJadeGuardianRenderer.Model.Def> var0,
         int var1,
         float var2,
         float var3,
         float var4,
         float var5,
         float var6,
         float var7,
         float var8,
         float var9,
         float var10,
         int[] var11
      ) {
         var0.add(
            new StoneJadeGuardianRenderer.Model.Def(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11[0], var11[1], var0.size() * 1.618F)
         );
      }

      private static List<StoneJadeGuardianRenderer.Model.Def> buildDefs() {
         ArrayList var0 = new ArrayList();

         for (int var1 = 0; var1 < 2; var1++) {
            float var2 = var1 == 0 ? -1.0F : 1.0F;
            int var3 = var1 == 0 ? 12 : 13;
            add(var0, var3, var2 * 0.85F, 5.55F, 0.0F, 26.0F, 42.0F, 24.0F, 0.0F, 0.0F, var2 * 0.05F, PALE);
            add(var0, var3, var2 * 0.98F, 3.55F, 0.02F, 21.0F, 44.0F, 20.0F, 0.0F, 0.0F, var2 * 0.03F, PALE);
            add(var0, var3, var2 * 1.05F, 1.55F, 0.02F, 18.0F, 40.0F, 17.0F, 0.0F, 0.0F, var2 * 0.02F, PALE);
            add(var0, 1, var2 * 1.1F, 0.42F, 0.34F, 17.0F, 15.0F, 18.0F, 0.18F, var2 * 0.08F, 0.0F, DARK);
            add(var0, 1, var2 * 1.12F, 0.3F, -0.12F, 19.0F, 10.0F, 30.0F, 0.06F, var2 * 0.06F, 0.0F, PALE);
            add(var0, 1, var2 * 1.13F, 0.42F, -0.55F, 20.0F, 9.0F, 26.0F, -0.1F, var2 * 0.05F, 0.0F, PALE);
            add(var0, 1, var2 * 1.3F, 0.24F, 0.62F, 7.0F, 7.0F, 26.0F, 0.35F, var2 * 0.45F, 0.0F, DARK);
            add(var0, 1, var2 * 0.88F, 0.22F, 0.58F, 6.0F, 6.0F, 22.0F, 0.32F, var2 * -0.35F, 0.0F, DARK);

            for (int var4 = 0; var4 < 4; var4++) {
               float var5 = var2 * 1.13F + (var4 - 1.5F) * 0.34F;
               float var6 = (var4 - 1.5F) * 0.2F;
               add(var0, 1, var5, 0.24F, -1.02F, 7.0F, 7.0F, 20.0F, 0.1F, var6, 0.0F, PALE);
               add(var0, 1, var5 + var6 * 0.55F, 0.16F, -1.42F, 5.0F, 5.0F, 18.0F, 0.28F, var6, 0.0F, DARK);
            }
         }

         add(var0, 0, 0.0F, 6.85F, 0.0F, 40.0F, 34.0F, 26.0F, 0.0F, 0.0F, 0.0F, PALE);
         add(var0, 0, 0.0F, 7.85F, 0.0F, 30.0F, 30.0F, 22.0F, 0.0F, 0.0F, 0.0F, DARK);
         add(var0, 0, 0.0F, 8.75F, -0.05F, 36.0F, 34.0F, 24.0F, 0.04F, 0.0F, 0.0F, DARK);
         add(var0, 0, 0.0F, 9.65F, -0.05F, 42.0F, 28.0F, 26.0F, 0.03F, 0.0F, 0.0F, DARK);
         add(var0, 9, 0.0F, 9.35F, -0.92F, 20.0F, 20.0F, 6.0F, 0.0F, 0.0F, 0.0F, CORE_T);
         add(var0, 9, -0.72F, 7.15F, -0.8F, 9.0F, 12.0F, 5.0F, 0.0F, 0.3F, 0.0F, CORE_T);
         add(var0, 14, 0.0F, 4.55F, -0.88F, 34.0F, 92.0F, 5.0F, 0.05F, 0.0F, 0.0F, APRON_T);
         add(var0, 14, 0.0F, 5.1F, 0.86F, 30.0F, 72.0F, 5.0F, -0.05F, 0.0F, 0.0F, APRON_T);
         add(var0, 14, 0.0F, 6.95F, -0.82F, 38.0F, 10.0F, 6.0F, 0.0F, 0.0F, 0.0F, DARK);

         for (int var9 = 0; var9 < 2; var9++) {
            float var19 = var9 == 0 ? -1.0F : 1.0F;
            int var27 = var9 == 0 ? 2 : 3;
            int var33 = var9 == 0 ? 10 : 11;
            int var38 = var9 == 0 ? 15 : 16;
            add(var0, var27, var19 * 1.85F, 9.85F, 0.0F, 24.0F, 30.0F, 24.0F, 0.0F, 0.0F, var19 * 0.16F, PALE);
            add(var0, var27, var19 * 2.22F, 8.55F, 0.0F, 19.0F, 44.0F, 19.0F, 0.0F, 0.0F, var19 * 0.1F, PALE);
            add(var0, var27, var19 * 2.48F, 7.15F, -0.04F, 17.0F, 30.0F, 17.0F, 0.05F, 0.0F, var19 * 0.06F, DARK);
            add(var0, var33, var19 * 2.62F, 5.85F, -0.1F, 20.0F, 34.0F, 13.0F, 0.12F, 0.0F, var19 * 0.05F, DARK);

            for (int var41 = -1; var41 <= 1; var41++) {
               add(var0, var33, var19 * 2.62F + var41 * 0.4F, 4.95F, -0.28F, 6.0F, 34.0F, 6.0F, 0.28F, 0.0F, var41 * 0.24F, DARK);
            }

            for (int var42 = 0; var42 < 16; var42++) {
               float var7 = var42 * 2.39996F;
               float var8 = 0.55F + var42 % 3 * 0.34F;
               add(
                  var0,
                  var38,
                  var19 * 2.62F + Mth.cos(var7) * var8,
                  6.55F + var42 % 4 * 0.42F - 0.6F,
                  -0.1F + Mth.sin(var7) * var8 * 0.8F,
                  24 + var42 % 3 * 7,
                  17 + var42 % 2 * 6,
                  10.0F,
                  (var42 % 5 - 2) * 0.25F,
                  -var7,
                  (var42 % 3 - 1) * 0.4F,
                  var42 % 2 == 0 ? FLOWER_T : LEAF
               );
            }
         }

         add(var0, 4, 0.0F, 10.55F, 0.05F, 15.0F, 22.0F, 15.0F, 0.08F, 0.0F, 0.0F, DARK);
         add(var0, 4, 0.0F, 11.3F, -0.18F, 19.0F, 34.0F, 15.0F, 0.1F, 0.0F, 0.0F, MASK);
         add(var0, 4, 0.0F, 10.72F, -0.34F, 11.0F, 20.0F, 10.0F, 0.22F, 0.0F, 0.0F, MASK);
         add(var0, 4, 0.0F, 11.95F, 0.1F, 17.0F, 14.0F, 17.0F, 0.0F, 0.0F, 0.0F, LEAF);

         for (int var10 = 0; var10 < 2; var10++) {
            float var20 = var10 == 0 ? -1.0F : 1.0F;
            add(var0, 8, var20 * 0.3F, 11.42F, -0.68F, 4.0F, 7.0F, 3.0F, 0.1F, var20 * 0.2F, var20 * -0.35F, CORE_T);
         }

         for (int var11 = 0; var11 < 64; var11++) {
            float var21 = var11 * 2.39996F;
            int var28 = var11 % 4;
            float var34 = var28 == 0
               ? 10.55F + var11 % 4 * 0.3F
               : (var28 == 1 ? 9.85F + var11 % 5 * 0.26F : (var28 == 2 ? 11.55F + var11 % 3 * 0.28F : 8.95F + var11 % 4 * 0.3F));
            float var39 = var28 == 2 ? 0.85F : (var28 == 3 ? 1.35F : 1.75F);
            float var43 = Mth.cos(var21) * var39;
            float var44 = Mth.sin(var21) * var39 * 0.78F - 0.12F;
            add(
               var0,
               5,
               var43,
               var34,
               var44,
               26 + var11 % 4 * 7,
               16 + var11 % 3 * 6,
               11.0F,
               (var11 % 5 - 2) * 0.26F,
               -var21,
               (var11 % 3 - 1) * 0.42F,
               var11 % 2 == 0 ? FLOWER_T : LEAF
            );
         }

         for (int var12 = 0; var12 < 30; var12++) {
            float var22 = var12 * 2.7F + 0.6F;
            float var29 = 9.3F + var12 % 7 * 0.42F;
            float var35 = 1.55F + var12 % 3 * 0.35F;
            add(var0, 6, Mth.cos(var22) * var35, var29, Mth.sin(var22) * var35 * 0.8F - 0.2F, 11.0F, 11.0F, 5.0F, 0.3F, -var22, 0.4F, FLOWER_T);
         }

         for (int var13 = 0; var13 < 22; var13++) {
            float var23 = var13 % 2 == 0 ? -1.0F : 1.0F;
            float var30 = var23 * (0.55F + var13 % 6 * 0.38F);
            float var36 = 10.9F - var13 % 5 * 0.42F;
            add(var0, 7, var30, var36 - 0.95F, -0.45F + var13 % 3 * 0.55F, 4.0F, 38 + var13 % 4 * 12, 4.0F, 0.0F, 0.0F, var23 * 0.1F, VINE_T);
            if (var13 < 8) {
               add(var0, 7, var23 * (0.7F + var13 % 4 * 0.45F), 12.35F + var13 % 3 * 0.22F, 0.15F, 16.0F, 4.0F, 4.0F, 0.4F, var13 * 0.8F, var23 * 0.7F, VINE_T);
            }
         }

         for (int var14 = 0; var14 < 6; var14++) {
            add(var0, 0, 0.0F, 6.9F + var14 * 0.62F, 0.78F - var14 * 0.03F, 16 - var14, 12.0F, 6.0F, -0.35F, 0.0F, var14 % 2 == 0 ? 0.08F : -0.08F, DARK);
         }

         for (int var15 = 0; var15 < 5; var15++) {
            for (int var24 = 0; var24 < 2; var24++) {
               float var31 = var24 == 0 ? -1.0F : 1.0F;
               add(var0, 0, var31 * (0.85F - var15 * 0.05F), 8.15F + var15 * 0.38F, -0.62F, 20.0F, 4.0F, 5.0F, 0.15F, var31 * 0.55F, var31 * 0.35F, VINE_T);
            }
         }

         for (int var16 = 0; var16 < 10; var16++) {
            float var25 = var16 * 0.628F;
            add(var0, 0, Mth.cos(var25) * 1.18F, 7.02F + Mth.sin(var25 * 3.0F) * 0.06F, Mth.sin(var25) * 0.82F, 13.0F, 5.0F, 5.0F, 0.0F, -var25, 0.15F, VINE_T);
         }

         for (int var17 = 0; var17 < 3; var17++) {
            add(var0, 4, 0.0F, 10.18F + var17 * 0.24F, 0.02F, 17 - var17 * 2, 5.0F, 17 - var17 * 2, 0.06F, var17 * 0.4F, 0.0F, VINE_T);
         }

         for (int var18 = 0; var18 < 2; var18++) {
            float var26 = var18 == 0 ? -1.0F : 1.0F;
            int var32 = var18 == 0 ? 2 : 3;
            int var37 = var18 == 0 ? 12 : 13;
            add(var0, var32, var26 * 2.05F, 10.28F, 0.18F, 26.0F, 9.0F, 26.0F, 0.0F, var26 * 0.2F, var26 * 0.35F, DARK);
            add(var0, var32, var26 * 2.62F, 7.3F, 0.34F, 6.0F, 22.0F, 6.0F, -0.7F, 0.0F, var26 * 0.3F, DARK);
            add(var0, var32, var26 * 2.55F, 6.45F, -0.06F, 19.0F, 6.0F, 19.0F, 0.05F, 0.3F, 0.0F, VINE_T);
            add(var0, var37, var26 * 0.92F, 4.62F, -0.62F, 18.0F, 20.0F, 7.0F, 0.18F, 0.0F, var26 * 0.06F, DARK);
            add(var0, var37, var26 * 1.02F, 1.95F, 0.1F, 19.0F, 6.0F, 19.0F, 0.0F, 0.35F, 0.0F, VINE_T);
            add(var0, var37, var26 * 0.78F, 5.95F, -0.55F, 5.0F, 26.0F, 5.0F, 0.25F, 0.0F, var26 * -0.18F, VINE_T);

            for (int var40 = 0; var40 < 3; var40++) {
               add(var0, var18 == 0 ? 10 : 11, var26 * 2.62F + (var40 - 1) * 0.4F, 5.42F, -0.34F, 8.0F, 8.0F, 8.0F, 0.3F, 0.0F, (var40 - 1) * 0.2F, DARK);
            }
         }

         return var0;
      }

      public static LayerDefinition createBodyLayer() {
         MeshDefinition var0 = new MeshDefinition();
         PartDefinition var1 = var0.getRoot();

         for (int var2 = 0; var2 < DEFS.size(); var2++) {
            StoneJadeGuardianRenderer.Model.Def var3 = DEFS.get(var2);
            var1.addOrReplaceChild(
               "p" + var2,
               CubeListBuilder.create()
                  .texOffs(var3.tx(), var3.ty())
                  .addBox(-var3.sx() / 2.0F, -var3.sy() / 2.0F, -var3.sz() / 2.0F, var3.sx(), var3.sy(), var3.sz()),
               PartPose.offsetAndRotation(var3.x() * 16.0F, 24.0F - var3.y() * 16.0F, var3.z() * 16.0F, var3.rx(), var3.ry(), var3.rz())
            );
         }

         return LayerDefinition.create(var0, 512, 512);
      }

      public void setupAnim(StoneJadeGuardian var1, float var2, float var3, float var4, float var5, float var6) {
         float var7 = this.emergeP;
         float var8 = smooth(0.12F, 0.95F, var7);
         float var9 = Mth.sin(var4 * 0.055F);
         float var10 = Mth.clamp(var3, 0.0F, 1.0F);
         float var11 = Mth.sin(Mth.clamp(this.attackP, 0.0F, 1.0F) * 3.14159F);
         float var12 = (1.0F - smooth(0.45F, 1.0F, var7)) * 0.3F;
         float var13 = Mth.clamp(var5, -38.0F, 38.0F) * 0.01745F * 0.65F;
         float var14 = Mth.clamp(var6, -25.0F, 35.0F) * 0.01745F * 0.6F + var12 * 0.7F + var9 * 0.02F;
         float var15 = smooth(0.02F, 0.14F, var7) * (1.0F - smooth(0.48F, 0.64F, var7));
         float var16 = smooth(0.5F, 0.66F, var7) * (1.0F - smooth(0.84F, 0.99F, var7));
         float var17 = this.surfaceOffset + 0.28F;
         float var18 = this.action == 1 ? smooth(0.0F, 0.45F, this.actionP) * (1.0F - smooth(0.45F, 0.58F, this.actionP)) : 0.0F;
         float var19 = this.action == 1 ? smooth(0.45F, 0.58F, this.actionP) * (1.0F - smooth(0.75F, 1.0F, this.actionP)) : 0.0F;
         float var20 = this.action == 2 ? Mth.sin(Mth.clamp(this.actionP / 0.42F, 0.0F, 1.0F) * 3.14159F) : 0.0F;
         float var21 = var18 * 0.55F + var19 * 0.85F;

         for (int var22 = 0; var22 < DEFS.size(); var22++) {
            StoneJadeGuardianRenderer.Model.Def var23 = DEFS.get(var22);
            ModelPart var24 = this.parts.get(var22);
            float var25 = var23.x();
            float var26 = var23.y();
            float var27 = var23.z();
            float var28 = var23.rx();
            float var29 = var23.ry();
            float var30 = var23.rz();
            float var31 = 1.0F;
            float var32 = var26 / 11.0F;
            var25 += Mth.sin(var4 * 0.031F + var32 * 1.4F) * 0.07F * var32 + Mth.sin(var2 * 0.55F) * 0.09F * var10 * var32;
            var26 += var9 * 0.035F * var32 + Math.abs(Mth.sin(var2 * 0.55F)) * 0.07F * var10;
            var30 += Mth.sin(var4 * 0.031F + var32) * 0.012F * var32 + Mth.sin(var2 * 0.55F) * 0.03F * var10 * var32;
            if (var26 > 5.0F) {
               var27 -= var12 * (var26 - 5.0F) * 0.14F;
            }

            var28 += var12 * var32 * 0.5F;
            if (var23.type() == 0 || var23.type() == 14 || var23.type() == 9) {
               float var33 = Mth.clamp((var26 - 6.6F) / 3.4F, 0.0F, 1.0F);
               var29 += Mth.sin(var2 * 0.55F) * 0.1F * var10 * var33 + Mth.sin(var4 * 0.037F) * 0.03F * var33 + var20 * 0.45F * var33;
               var30 += Mth.cos(var4 * 0.043F + var33 * 2.0F) * 0.025F * var33;
               var28 += var9 * 0.018F * var33 + var19 * 0.42F * var33 - var18 * 0.18F * var33;
               var25 += var20 * var33 * 0.35F;
            }

            if (var26 > 1.2F) {
               var26 -= var21 * Mth.clamp((var26 - 1.2F) / 5.0F, 0.0F, 1.0F);
            }

            if (var26 > 3.5F && var11 > 0.01F) {
               float var64 = var11 * 0.32F * var32;
               float var34 = var25 * Mth.cos(var64) - var27 * Mth.sin(var64);
               var27 = var25 * Mth.sin(var64) + var27 * Mth.cos(var64);
               var25 = var34;
               var29 += var64;
            }

            switch (var23.type()) {
               case 1:
                  float var68 = var2 * 0.55F + (var25 < 0.0F ? 0.0F : 3.14F);
                  var26 += Math.max(0.0F, Mth.sin(var68)) * 0.2F * var10;
                  var27 += Mth.cos(var68) * 0.55F * var10;
                  var28 += Mth.sin(var68 + 0.7F) * 0.38F * var10 + var21 * 0.25F;
                  if (var23.z() < -0.9F) {
                     var28 += Math.max(0.0F, Mth.sin(var68 + 1.2F)) * 0.35F * var10;
                  }
               case 2:
               case 3:
               case 4:
               case 10:
               case 11:
               default:
                  break;
               case 5:
               case 15:
               case 16:
                  float var67 = var23.phase() % 1.0F * 0.45F;
                  float var72 = smooth(0.05F + var67, 0.75F + var67, var7);
                  var31 = (0.18F + 0.82F * var72) * (1.0F + var9 * 0.045F + Mth.sin(var4 * 0.07F + var23.phase()) * 0.05F);
                  var28 += Mth.sin(var4 * 0.06F + var23.phase()) * 0.09F;
                  var30 += Mth.cos(var4 * 0.053F + var23.phase()) * 0.09F;
                  var26 += Mth.sin(var4 * 0.065F + var23.phase()) * 0.05F;
                  break;
               case 6:
                  float var66 = var23.phase() % 1.0F * 0.5F;
                  var31 = (0.1F + 0.9F * smooth(0.15F + var66, 0.85F + var66, var7)) * (1.0F + 0.22F * Mth.sin(var4 * 0.14F + var23.phase()));
                  var29 += var4 * 0.02F;
                  break;
               case 7:
                  var28 += Mth.sin(var4 * 0.045F + var23.phase()) * 0.13F + Mth.sin(var2 * 0.55F) * 0.1F * var10;
                  var30 += Mth.cos(var4 * 0.04F + var23.phase()) * 0.1F;
                  var31 = 0.4F + 0.6F * var8;
                  break;
               case 8:
                  var31 = 0.3F + 0.7F * smooth(0.55F, 1.0F, var7);
                  break;
               case 9:
                  var31 = (0.35F + 0.65F * var8) * (1.0F + 0.16F * Mth.sin(var4 * 0.16F));
                  var30 += var4 * 0.015F;
                  break;
               case 12:
               case 13:
                  float var65 = var23.type() == 12 ? -1.0F : 1.0F;
                  float var71 = var2 * 0.55F + (var65 < 0.0F ? 0.0F : 3.14F);
                  float var35 = Mth.sin(var71) * 0.34F * var10 + Mth.sin(var4 * 0.04F + (var65 < 0.0F ? 0.0F : 3.14F)) * 0.025F;
                  float var36 = var26 - 6.6F;
                  float var38 = Mth.cos(var35);
                  float var39 = Mth.sin(var35);
                  var26 = 6.6F + var36 * var38 - var27 * var39;
                  var27 = var36 * var39 + var27 * var38;
                  var28 += var35;
                  if (var23.y() < 4.75F) {
                     float var40 = Math.max(0.0F, Mth.cos(var71)) * 0.55F * var10 + var21 * 0.55F + 0.05F;
                     float var41 = var26 - 4.62F;
                     float var42 = var27 + 0.05F;
                     float var43 = Mth.cos(var40);
                     float var44 = Mth.sin(var40);
                     var26 = 4.62F + var41 * var43 - var42 * var44;
                     var27 = -0.05F + var41 * var44 + var42 * var43;
                     var28 += var40;
                  }
                  break;
               case 14:
                  var28 += Mth.sin(var4 * 0.04F) * 0.03F + Mth.sin(var2 * 0.55F) * 0.08F * var10;
                  var30 += Mth.cos(var4 * 0.033F) * 0.02F;
            }

            if (var23.type() == 4 || var23.type() == 8) {
               float var69 = 0.0F;
               float var73 = 10.55F;
               float var75 = 0.0F;
               float var77 = var25 - var69;
               float var37 = var26 - var73;
               float var80 = var27 - var75;
               float var84 = Mth.cos(var13);
               float var85 = Mth.sin(var13);
               float var87 = var77 * var84 - var80 * var85;
               var80 = var77 * var85 + var80 * var84;
               float var89 = Mth.cos(var14);
               float var91 = Mth.sin(var14);
               float var95 = var37 * var89 - var80 * var91;
               var80 = var37 * var91 + var80 * var89;
               var25 = var69 + var87;
               var26 = var73 + var95;
               var27 = var75 + var80;
               var29 += var13;
               var28 += var14;
            }

            int var70 = var23.type();
            if (var70 == 2 || var70 == 3 || var70 == 10 || var70 == 11 || var70 == 15 || var70 == 16) {
               float var74 = var70 != 2 && var70 != 10 && var70 != 15 ? 1.0F : -1.0F;
               float var76 = var74 * 1.85F;
               float var78 = 9.85F;
               float var79 = Mth.sin(var4 * 0.045F + (var74 < 0.0F ? 0.0F : 3.14F)) * 0.07F
                  + Mth.cos(var2 * 0.55F + (var74 < 0.0F ? 0.0F : 3.14F)) * 0.34F * var10;
               if (var74 > 0.0F) {
                  var79 += var11 * 1.05F;
               }

               float var83 = var26 - var78;
               float var86 = Mth.cos(var79);
               float var88 = Mth.sin(var79);
               var26 = var78 + var83 * var86 - var27 * var88;
               var27 = var83 * var88 + var27 * var86;
               var28 += var79;
               var30 += Mth.sin(var4 * 0.04F + var23.phase()) * 0.02F;
               float var90 = 0.1F + var9 * 0.05F + Math.abs(Mth.cos(var2 * 0.55F + (var74 < 0.0F ? 0.0F : 3.14F))) * 0.16F * var10;
               if (var23.y() < 9.6F) {
                  float var92 = var26 - var78;
                  float var96 = var25 - var76;
                  float var45 = Mth.cos(var74 * var90);
                  float var46 = Mth.sin(var74 * var90);
                  var25 = var76 + var96 * var45 - var92 * var46;
                  var26 = var78 + var96 * var46 + var92 * var45;
                  var30 += var74 * var90;
               }

               if (var23.y() < 7.55F) {
                  float var93 = 0.22F
                     + Mth.sin(var4 * 0.05F + (var74 < 0.0F ? 0.0F : 2.0F)) * 0.12F
                     + Math.max(0.0F, Mth.sin(var2 * 0.55F + (var74 < 0.0F ? 3.14F : 0.0F))) * 0.45F * var10
                     + (var74 > 0.0F ? var11 * 0.5F : 0.0F);
                  float var97 = var26 - 7.15F;
                  float var101 = var27 + 0.04F;
                  float var105 = Mth.cos(var93);
                  float var47 = Mth.sin(var93);
                  var26 = 7.15F + var97 * var105 - var101 * var47;
                  var27 = -0.04F + var97 * var47 + var101 * var105;
                  var28 += var93;
               }

               if (var70 == 10 || var70 == 11) {
                  var28 += Mth.sin(var4 * 0.07F + var23.phase()) * 0.16F + var11 * 0.3F;
                  var30 += Mth.cos(var4 * 0.06F + var23.phase()) * 0.14F;
               }

               float var94 = Math.max(var18, var19);
               if (var94 > 0.001F && var23.y() < 9.6F) {
                  float var98 = var70 != 10 && var70 != 11 && var70 != 15 && var70 != 16 ? 0.55F : 1.0F;
                  float var102 = var74 * 3.1F;
                  float var106 = 13.6F;
                  float var109 = 0.9F;
                  float var48 = var74 * 2.15F;
                  float var49 = 0.55F;
                  float var50 = -4.3F;
                  float var51 = Mth.lerp(var19, var102, var48);
                  float var52 = Mth.lerp(var19, var106, var49);
                  float var53 = Mth.lerp(var19, var109, var50);
                  float var54 = var94 * var98;
                  var25 = Mth.lerp(var54, var25, var51);
                  var26 = Mth.lerp(var54, var26, var52);
                  var27 = Mth.lerp(var54, var27, var53);
                  var28 += var94 * (var19 * 0.9F - var18 * 0.7F);
               }

               if (var20 > 0.001F && var74 > 0.0F && var23.y() < 9.6F) {
                  float var99 = var70 != 11 && var70 != 16 ? 0.5F : 1.0F;
                  float var103 = Mth.lerp(Mth.clamp(this.actionP / 0.42F, 0.0F, 1.0F), -1.0F, 1.0F);
                  float var107 = 2.4F + var103 * 3.4F;
                  float var110 = 7.6F + var20 * 1.1F;
                  float var112 = -2.6F;
                  float var114 = var20 * var99;
                  var25 = Mth.lerp(var114, var25, var107);
                  var26 = Mth.lerp(var114, var26, var110);
                  var27 = Mth.lerp(var114, var27, var112);
                  var30 += var20 * var103 * 0.8F;
                  var28 += var20 * 0.5F;
               }

               float var100 = Math.max(var15, var16);
               if (var100 > 0.001F && (var70 == 10 || var70 == 11 || var70 == 15 || var70 == 16 || var23.y() < 7.4F)) {
                  float var104 = var4 * 0.3F + (var74 < 0.0F ? 0.0F : 3.14F);
                  float var108 = Mth.sin(var104);
                  float var111 = Math.max(0.0F, Mth.cos(var104));
                  boolean var113 = var70 == 10 || var70 == 11 || var70 == 15 || var70 == 16;
                  float var115 = var74 * 2.75F;
                  float var116 = var17 + var111 * 0.85F + (var113 ? 0.0F : 1.15F);
                  float var117 = -1.75F - var108 * 1.05F + (var113 ? 0.0F : 0.55F);
                  float var118 = var74 * 3.15F;
                  float var119 = var17 + (var113 ? 0.0F : 1.35F);
                  float var120 = -0.55F + (var113 ? 0.0F : 0.3F);
                  float var55 = var16 / Math.max(0.001F, var15 + var16);
                  float var56 = Mth.lerp(var55, var115, var118);
                  float var57 = Mth.lerp(var55, var116, var119);
                  float var58 = Mth.lerp(var55, var117, var120);
                  float var59 = var100 * (var113 ? 0.92F : 0.62F);
                  var25 = Mth.lerp(var59, var25, var56);
                  var26 = Mth.lerp(var59, var26, var57);
                  var27 = Mth.lerp(var59, var27, var58);
                  var28 += var100 * (0.45F + var108 * 0.3F * var15);
               }

               if (var23.y() > 9.2F) {
                  var26 += var9 * 0.05F;
               }

               var25 += (var25 - var76) * var9 * 0.012F;
            }

            var24.x = var25 * 16.0F;
            var24.y = 24.0F - var26 * 16.0F;
            var24.z = var27 * 16.0F;
            var24.xRot = var28;
            var24.yRot = var29;
            var24.zRot = var30;
            var24.xScale = var24.yScale = var24.zScale = var31;
         }
      }

      private static float smooth(float var0, float var1, float var2) {
         float var3 = Mth.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
         return var3 * var3 * (3.0F - 2.0F * var3);
      }

      public void renderToBuffer(PoseStack var1, VertexConsumer var2, int var3, int var4, int var5) {
         for (int var6 = 0; var6 < this.parts.size(); var6++) {
            int var7 = DEFS.get(var6).type();
            if (var7 == 8) {
               this.parts.get(var6).render(var1, var2, 15728880, var4, -3604520);
            } else if (var7 == 9) {
               this.parts.get(var6).render(var1, var2, 15728880, var4, -8519778);
            } else if (var7 == 6) {
               this.parts.get(var6).render(var1, var2, 15728880, var4, var5);
            } else {
               this.parts.get(var6).render(var1, var2, var3, var4, var5);
            }
         }
      }

      private record Def(int type, float x, float y, float z, float sx, float sy, float sz, float rx, float ry, float rz, int tx, int ty, float phase) {
      }
   }
}
