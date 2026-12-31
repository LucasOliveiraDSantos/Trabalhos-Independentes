package br.lucas.jadetransmutavel.client;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class DragonArmorModel extends HumanoidModel<LivingEntity> {
   private static final Map<EquipmentSlot, DragonArmorModel> CACHE = new EnumMap<>(EquipmentSlot.class);
   private static final int[] SILVER = new int[]{0, 0};
   private static final int[] SHADE = new int[]{64, 0};
   private static final int[] GOLD = new int[]{128, 0};
   private static final int[] DARK = new int[]{192, 0};
   private static final int[] RED = new int[]{0, 32};
   private static final int[] CAPE = new int[]{64, 32};
   private static final int[] FEATHER = new int[]{128, 32};
   private static final int[] GEM = new int[]{192, 32};
   private static final int[] BLACK = new int[]{0, 64};
   private static final int[] FEATHER_DARK = new int[]{64, 64};
   private final ModelPart chestAnim;
   private final ModelPart capeSeam;
   private final ModelPart capeR;
   private final ModelPart capeL;
   private final ModelPart wingR;
   private final ModelPart wingL;
   private final ModelPart pauldronR;
   private final ModelPart pauldronL;
   private float wingProgress;
   private float lastAge = -1.0F;
   private static int counter;

   private DragonArmorModel(ModelPart var1) {
      super(var1);
      this.chestAnim = this.body.hasChild("chest_anim") ? this.body.getChild("chest_anim") : null;
      this.capeSeam = this.body.hasChild("cape_seam") ? this.body.getChild("cape_seam") : null;
      this.capeR = this.body.hasChild("cape_r") ? this.body.getChild("cape_r") : null;
      this.capeL = this.body.hasChild("cape_l") ? this.body.getChild("cape_l") : null;
      this.wingR = this.body.hasChild("wing_r") ? this.body.getChild("wing_r") : null;
      this.wingL = this.body.hasChild("wing_l") ? this.body.getChild("wing_l") : null;
      this.pauldronR = this.rightArm.hasChild("pauldron") ? this.rightArm.getChild("pauldron") : null;
      this.pauldronL = this.leftArm.hasChild("pauldron") ? this.leftArm.getChild("pauldron") : null;
   }

   public static DragonArmorModel forSlot(EquipmentSlot var0) {
      return CACHE.computeIfAbsent(var0, var0x -> new DragonArmorModel(createLayer(var0x).bakeRoot()));
   }

   private static LayerDefinition createLayer(EquipmentSlot var0) {
      MeshDefinition var1 = new MeshDefinition();
      PartDefinition var2 = var1.getRoot();
      PartDefinition var3 = var2.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
      var2.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition var4 = var2.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition var5 = var2.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
      PartDefinition var6 = var2.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
      PartDefinition var7 = var2.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));
      PartDefinition var8 = var2.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));
      switch (var0) {
         case HEAD:
            buildHelmet(var3);
            break;
         case CHEST:
            buildChest(var4);
            buildCape(var4);
            buildWing(var4, -1, "wing_r");
            buildWing(var4, 1, "wing_l");
            buildArm(var5, -1);
            buildArm(var6, 1);
            break;
         case LEGS:
            buildWaist(var4);
            buildLeg(var7, -1, true);
            buildLeg(var8, 1, true);
            break;
         case FEET:
            buildLeg(var7, -1, false);
            buildLeg(var8, 1, false);
      }

      return LayerDefinition.create(var1, 256, 256);
   }

   public void setupAnim(LivingEntity var1, float var2, float var3, float var4, float var5, float var6) {
      super.setupAnim(var1, var2, var3, var4, var5, var6);
   }

   public void animate(LivingEntity var1, EquipmentSlot var2) {
      float var3 = var1.tickCount + (float)(System.currentTimeMillis() % 50L) / 50.0F;
      float var4 = var1.walkAnimation.speed();
      float var5 = var1.walkAnimation.position();
      float var6 = (float)Math.sin(var3 * 0.08F);
      if (this.chestAnim != null) {
         float var7 = 1.0F + 0.018F * var6;
         this.chestAnim.xScale = var7;
         this.chestAnim.zScale = var7;
         this.chestAnim.y = -0.06F * var6;
      }

      if (this.pauldronR != null) {
         this.pauldronR.y = 0.16F * (float)Math.sin(var3 * 0.08F + 0.5F);
         this.pauldronR.zRot = 0.03F * (float)Math.sin(var3 * 0.06F);
      }

      if (this.pauldronL != null) {
         this.pauldronL.y = 0.16F * (float)Math.sin(var3 * 0.08F + 2.0F);
         this.pauldronL.zRot = -0.03F * (float)Math.sin(var3 * 0.06F + 1.0F);
      }

      boolean var24 = var1 instanceof Player var8
         && (var8.getAbilities().flying || var8.isFallFlying() || !var8.onGround() && var8.getDeltaMovement().y < -0.55);
      float var25 = this.lastAge < 0.0F ? 1.0F : Math.min(4.0F, Math.max(0.0F, var3 - this.lastAge));
      this.lastAge = var3;
      float var9 = var24 ? 1.0F : 0.0F;
      this.wingProgress = this.wingProgress + Math.signum(var9 - this.wingProgress) * Math.min(Math.abs(var9 - this.wingProgress), var25 * 0.05F);
      float var10 = this.wingProgress;
      float var11 = var10 * var10 * (3.0F - 2.0F * var10);
      if (this.capeSeam != null) {
         this.capeSeam.visible = var10 < 0.18F;
         float var12 = Math.min(1.0F, var4 * 2.2F);
         this.capeSeam.xRot = 0.06F + var12 * 0.42F + 0.06F * (float)Math.sin(var3 * 0.11F);
         this.capeSeam.zRot = 0.05F * (float)Math.sin(var3 * 0.09F + 0.7F);
         float var13 = Math.max(0.04F, 1.0F - var10 * 5.0F);
         this.capeSeam.xScale = var13;
      }

      for (ModelPart var15 : new ModelPart[]{this.capeR, this.capeL}) {
         if (var15 != null) {
            int var16 = var15 == this.capeL ? 1 : -1;
            var15.visible = var10 < 0.94F;
            float var17 = Math.min(1.0F, var4 * 2.2F);
            var15.xRot = 0.06F + var17 * 0.42F + 0.05F * (float)Math.sin(var3 * 0.09F + var16) + 0.04F * (float)Math.sin(var5 * 0.9F) * var17 - var11 * 0.9F;
            var15.zRot = var16 * var11 * 1.35F
               + (0.05F + 0.03F * (float)Math.sin(var3 * 0.05F + var16)) * (float)Math.sin(var3 * 0.09F + var16 * 2.0F) * (1.0F - var11);
            var15.yRot = var16 * var11 * 0.55F;
            float var18 = Math.max(0.04F, 1.0F - var11 * 0.94F);
            var15.xScale = var18;
            var15.yScale = Math.max(0.04F, 1.0F - var11 * 0.75F);
            var15.zScale = var18;
         }
      }

      float var27 = var24 ? (float)Math.sin(var3 * 0.42F) * 0.55F : (float)Math.sin(var3 * 0.07F) * 0.04F;

      for (ModelPart var32 : new ModelPart[]{this.wingR, this.wingL}) {
         if (var32 != null) {
            int var33 = var32 == this.wingL ? 1 : -1;
            var32.visible = var10 > 0.04F;
            float var34 = Math.max(0.04F, var11) * 2.3F;
            var32.xScale = var34;
            var32.yScale = var34;
            var32.zScale = var34;
            var32.zRot = var33 * ((1.0F - var11) * 1.25F - 0.4F * var11 - var27);
            var32.yRot = -var33 * ((1.0F - var11) * 0.55F + var11 * 0.05F);
            var32.xRot = -0.2F - var11 * 0.22F;
            ModelPart var19 = var32.hasChild("seg0") ? var32.getChild("seg0") : null;

            for (int var20 = 0; var19 != null && var20 < 4; var20++) {
               float var21 = 0.035F + var20 * var20 * 0.028F;
               float var22 = var24 ? (float)Math.sin(var3 * 0.34F - var20 * 0.8F) * var21 : (float)Math.sin(var3 * 0.07F - var20 * 0.6F) * 0.03F;
               var19.zRot = var33 * ((1.0F - var11) * (0.55F - var20 * 0.1F) + var11 * 0.02F - var22);
               float var23 = var24 ? 0.05F + var20 * 0.02F : 0.04F;
               var19.yRot = -var33 * ((1.0F - var11) * 0.3F + var11 * var23);
               var19.xRot = var24 ? 0.03F * (var20 + 1) * (float)Math.sin(var3 * 0.34F - var20 * 0.9F) : 0.0F;
               var19 = var19.hasChild("seg" + (var20 + 1)) ? var19.getChild("seg" + (var20 + 1)) : null;
            }
         }
      }

      this.applyTransformScale(var1, var2);
   }

   private void applyTransformScale(LivingEntity var1, EquipmentSlot var2) {
      if (var1 instanceof Player var3) {
         float var4 = TransformFx.slotScale(var3, var2);
         this.head.xScale = this.head.yScale = this.head.zScale = var4;
         this.body.xScale = this.body.yScale = this.body.zScale = var4;
         this.rightArm.xScale = this.rightArm.yScale = this.rightArm.zScale = var4;
         this.leftArm.xScale = this.leftArm.yScale = this.leftArm.zScale = var4;
         this.rightLeg.xScale = this.rightLeg.yScale = this.rightLeg.zScale = var4;
         this.leftLeg.xScale = this.leftLeg.yScale = this.leftLeg.zScale = var4;
      }
   }

   private static void buildHelmet(PartDefinition var0) {
      box(var0, SILVER, -4.6F, -8.6F, -4.6F, 9.2F, 8.8F, 9.2F);
      box(var0, SHADE, -4.6F, -8.6F, 3.4F, 9.2F, 8.8F, 1.2F);
      box(var0, GOLD, -4.8F, -5.4F, -4.8F, 9.6F, 0.9F, 9.6F);
      box(var0, DARK, -3.6F, -4.4F, -4.9F, 7.2F, 1.7F, 0.7F);
      box(var0, GEM, -3.2F, -4.0F, -5.15F, 2.4F, 0.8F, 0.4F);
      box(var0, GEM, 0.8F, -4.0F, -5.15F, 2.4F, 0.8F, 0.4F);
      boxRot(var0, SILVER, 0.0F, -1.2F, -4.7F, 0.3F, 0.0F, 0.0F, -2.6F, 0.0F, -0.5F, 5.2F, 2.6F, 1.0F);
      box(var0, GOLD, -0.5F, -0.4F, -5.5F, 1.0F, 1.8F, 0.6F);
      boxRot(var0, GEM, 0.0F, -7.6F, -4.9F, 0.0F, 0.0F, 0.785F, -0.9F, -0.9F, -0.35F, 1.8F, 1.8F, 0.7F);

      for (int var4 : new int[]{-1, 1}) {
         boxRot(var0, GOLD, var4 * 3.9F, -8.2F, -0.6F, -0.35F, 0.0F, var4 * 0.55F, -0.8F, -5.0F, -0.8F, 1.6F, 5.2F, 1.6F);
         boxRot(var0, GOLD, var4 * 6.2F, -12.4F, -2.0F, -0.55F, 0.0F, var4 * 0.3F, -0.55F, -4.6F, -0.55F, 1.1F, 4.8F, 1.1F);
         boxRot(var0, RED, var4 * 7.3F, -16.6F, -3.6F, -0.7F, 0.0F, var4 * 0.18F, -0.32F, -3.2F, -0.32F, 0.64F, 3.4F, 0.64F);
         boxRot(var0, GOLD, var4 * 1.7F, -8.6F, 0.6F, -0.25F, 0.0F, var4 * 0.22F, -0.5F, -3.8F, -0.5F, 1.0F, 4.0F, 1.0F);
         boxRot(var0, RED, var4 * 4.9F, -4.6F, 1.2F, 0.2F, var4 * 0.5F, var4 * 0.85F, -0.35F, -4.4F, -1.6F, 0.7F, 4.6F, 3.2F);
         boxRot(var0, GOLD, var4 * 4.4F, -1.6F, -3.4F, 0.5F, 0.0F, var4 * 0.4F, -0.4F, 0.0F, -0.4F, 0.8F, 2.8F, 0.8F);
      }

      for (int var5 = 0; var5 < 4; var5++) {
         boxRot(
            var0,
            RED,
            0.0F,
            -8.8F,
            -3.4F + var5 * 2.2F,
            -0.35F - var5 * 0.12F,
            0.0F,
            0.0F,
            -0.35F,
            -2.6F + var5 * 0.25F,
            -0.7F,
            0.7F,
            2.8F - var5 * 0.25F,
            1.4F
         );
      }
   }

   private static void buildChest(PartDefinition var0) {
      PartDefinition var1 = part(var0, "chest_anim");
      box(var1, DARK, -4.4F, 0.0F, -2.4F, 8.8F, 12.2F, 4.8F);
      box(var1, SILVER, -4.9F, -0.4F, -3.2F, 9.8F, 7.6F, 6.4F);
      box(var1, SHADE, -4.9F, 5.2F, -3.3F, 9.8F, 1.2F, 6.6F);

      for (int var2 = 0; var2 < 3; var2++) {
         float var3 = 0.8F + var2 * 1.9F;
         float var4 = 8.6F - var2 * 1.5F;
         boxRot(var1, var2 % 2 == 0 ? SILVER : SHADE, 0.0F, var3, -3.55F, 0.16F, 0.0F, 0.0F, -var4 / 2.0F, -0.8F, -0.4F, var4, 1.7F, 0.8F);
         box(var1, GOLD, -var4 / 2.0F, var3 + 0.75F, -3.95F, var4, 0.4F, 0.45F);
      }

      boxRot(var1, GEM, 0.0F, 2.6F, -4.1F, 0.0F, 0.0F, 0.785F, -1.25F, -1.25F, -0.4F, 2.5F, 2.5F, 0.8F);
      box(var1, GOLD, -5.1F, -1.0F, -3.4F, 10.2F, 1.0F, 6.8F);
      box(var1, RED, -2.2F, 7.4F, -3.0F, 4.4F, 4.6F, 0.7F);
      box(var1, GOLD, -5.0F, 11.4F, -3.3F, 10.0F, 1.3F, 6.6F);
      boxRot(var1, GEM, 0.0F, 12.05F, -3.6F, 0.0F, 0.0F, 0.785F, -0.8F, -0.8F, -0.3F, 1.6F, 1.6F, 0.6F);
      box(var1, SILVER, -4.6F, 0.2F, 2.6F, 9.2F, 7.0F, 1.0F);
      box(var1, GOLD, -0.6F, 0.4F, 3.6F, 1.2F, 8.6F, 0.7F);

      for (int var5 = 0; var5 < 4; var5++) {
         boxRot(var1, GOLD, 0.0F, 1.2F + var5 * 2.1F, 4.0F, 0.7F, 0.0F, 0.0F, -0.35F, -1.5F, -0.35F, 0.7F, 1.7F, 0.7F);
      }
   }

   private static void buildCape(PartDefinition var0) {
      buildCapeHalf(var0, -1, "cape_r");
      buildCapeHalf(var0, 1, "cape_l");
      PartDefinition var1 = var0.addOrReplaceChild("cape_seam", CubeListBuilder.create(), PartPose.offset(0.0F, 0.4F, 3.4F));
      box(var1, CAPE, -1.6F, 0.0F, 0.55F, 3.2F, 31.0F, 0.9F);
      box(var1, RED, -0.45F, 0.0F, 1.35F, 0.9F, 31.0F, 0.35F);
      boxRot(var1, CAPE, 0.0F, 31.2F, 1.9F, 0.12F, 0.0F, 0.785F, -1.5F, -1.5F, -0.4F, 3.0F, 3.0F, 0.8F);
   }

   private static void buildCapeHalf(PartDefinition var0, int var1, String var2) {
      PartDefinition var3 = var0.addOrReplaceChild(var2, CubeListBuilder.create(), PartPose.offset(0.0F, 0.4F, 3.4F));
      float[][] var4 = new float[][]{{0.0F, 9.5F}, {9.0F, 8.5F}, {17.0F, 7.5F}, {24.0F, 7.0F}};

      for (int var5 = 0; var5 < var4.length; var5++) {
         float var6 = var4[var5][0];
         float var7 = var4[var5][1];
         float var8 = 8.4F + var5 * 0.55F;
         float var9 = var1 < 0 ? -var8 : 0.0F;
         float var10 = var5 * 0.45F;
         box(var3, CAPE, var9, var6, var10, var8, var7, 1.15F);
         box(var3, RED, var9, var6, var10 - 0.35F, var8, 0.9F, 0.45F);
         box(var3, FEATHER_DARK, var9 + (var1 < 0 ? 0.0F : var8 - 0.8F), var6, var10 + 0.2F, 0.8F, var7, 0.8F);
      }

      for (int var11 = 0; var11 < 4; var11++) {
         float var13 = var1 * (1.0F + var11 * 2.6F);
         boxRot(var3, CAPE, var13, 30.8F, 1.9F, 0.12F, 0.0F, 0.785F, -1.15F, -1.15F, -0.28F, 2.3F, 2.3F, 0.56F);
         box(var3, FEATHER_DARK, var13 - 0.35F, 31.8F, 1.75F, 0.7F, 1.4F, 0.4F);
      }

      float var12 = var1 < 0 ? -8.6F : 0.0F;
      box(var3, GOLD, var12, -0.6F, -0.5F, 8.6F, 1.3F, 1.6F);
      boxRot(var3, GEM, var1 * 2.4F, 6.0F, 0.75F, 0.0F, 0.0F, 0.785F, -0.8F, -0.8F, -0.25F, 1.6F, 1.6F, 0.5F);
   }

   private static void buildWing(PartDefinition var0, int var1, String var2) {
      PartDefinition var3 = var0.addOrReplaceChild(var2, CubeListBuilder.create(), PartPose.offset(var1 * 2.4F, 0.6F, 3.6F));
      box(var3, DARK, -1.1F, -1.6F, -1.0F, 2.2F, 3.4F, 1.8F);
      boxRot(var3, RED, 0.0F, -0.4F, 0.9F, 0.0F, 0.0F, 0.785F, -0.65F, -0.65F, -0.25F, 1.3F, 1.3F, 0.5F);
      PartDefinition var4 = var3;
      float[] var5 = new float[]{8.5F, 8.0F, 7.5F, 7.0F};
      float[] var6 = new float[]{13.0F, 17.0F, 20.0F, 18.0F};

      for (int var7 = 0; var7 < 4; var7++) {
         PartDefinition var8 = var4.addOrReplaceChild(
            "seg" + var7, CubeListBuilder.create(), var7 == 0 ? PartPose.ZERO : PartPose.offset(var1 * var5[var7 - 1], -0.6F, -0.2F)
         );
         boxRot(var8, DARK, 0.0F, 0.0F, 0.0F, -0.08F, 0.0F, var1 * 1.42F, -0.42F, -var5[var7], -0.42F, 0.84F, var5[var7] + 0.4F, 0.84F);
         box(var8, SHADE, -0.65F, -0.65F, -0.6F, 1.3F, 1.3F, 1.2F);

         for (int var9 = 0; var9 < 3; var9++) {
            int var10 = 5 - var9;

            for (int var11 = 0; var11 < var10; var11++) {
               float var12 = var1 * (0.8F + var11 * (var5[var7] / var10));
               float var13 = var6[var7] - var9 * 4.0F - var11 * 0.4F;
               if (var7 == 3) {
                  var13 *= 1.0F - var11 * 0.15F;
               }

               int[] var14 = var9 == 0 ? FEATHER : (var9 == 1 ? RED : FEATHER_DARK);
               float var15 = var1 * (0.2F + var11 * 0.06F + var7 * 0.03F);
               float var16 = 0.65F - var9 * 0.6F;
               boxRot(
                  var8,
                  var14,
                  var12,
                  -0.4F + var9 * 1.7F,
                  var16,
                  0.1F,
                  var1 * (0.05F + var11 * 0.04F),
                  var15,
                  -1.25F,
                  -0.3F,
                  -0.28F,
                  2.5F,
                  var13 * 0.62F,
                  0.56F
               );
               boxRot(
                  var8,
                  var9 == 2 ? FEATHER_DARK : FEATHER,
                  var12 + var1 * var13 * 0.13F,
                  var13 * 0.58F + var9 * 1.7F,
                  var16,
                  0.1F,
                  var1 * (0.05F + var11 * 0.04F),
                  var15,
                  -0.62F,
                  -0.3F,
                  -0.26F,
                  1.24F,
                  var13 * 0.46F,
                  0.52F
               );
               boxRot(
                  var8,
                  BLACK,
                  var12,
                  -0.2F + var9 * 1.7F,
                  var16 - 0.34F,
                  0.1F,
                  var1 * (0.05F + var11 * 0.04F),
                  var15,
                  -0.16F,
                  -0.3F,
                  -0.1F,
                  0.32F,
                  var13 * 0.92F,
                  0.2F
               );
            }
         }

         if (var7 == 3) {
            boxRot(var8, FEATHER_DARK, var1 * var5[var7], -0.8F, -0.4F, 0.0F, 0.0F, var1 * 1.9F, -0.4F, -6.5F, -0.4F, 0.8F, 6.8F, 0.8F);
         }

         var4 = var8;
      }
   }

   private static void buildArm(PartDefinition var0, int var1) {
      float var2 = var1 < 0 ? -3.4F : -0.6F;
      box(var0, DARK, var2 - 0.3F, -2.0F, -2.3F, 4.6F, 12.4F, 4.6F);
      PartDefinition var3 = part(var0, "pauldron");
      float var4 = var2 + 2.0F;
      box(var3, SILVER, var4 - 4.4F, -4.6F, -4.4F, 8.8F, 3.2F, 8.8F);
      box(var3, SHADE, var4 - 4.9F, -2.2F, -4.9F, 9.8F, 2.4F, 9.8F);
      box(var3, SILVER, var4 - 4.2F, 0.0F, -4.2F, 8.4F, 2.0F, 8.4F);
      box(var3, GOLD, var4 - 4.9F, -2.5F, -4.9F, 9.8F, 0.55F, 9.8F);
      box(var3, GOLD, var4 - 4.2F, 1.8F, -4.2F, 8.4F, 0.5F, 8.4F);

      for (int var5 = 0; var5 < 3; var5++) {
         boxRot(
            var3,
            GOLD,
            var4 + var1 * (3.6F + var5 * 0.7F),
            -4.4F + var5 * 1.8F,
            -2.6F + var5 * 2.6F,
            0.0F,
            0.0F,
            var1 * (0.85F - var5 * 0.15F),
            -0.5F,
            -4.2F,
            -0.5F,
            1.0F,
            4.4F,
            1.0F
         );
      }

      boxRot(var3, GEM, var4 + var1 * 4.6F, -3.4F, 0.0F, 0.0F, 0.0F, 0.785F, -0.8F, -0.8F, -0.3F, 1.6F, 1.6F, 0.6F);
      box(var0, SILVER, var2 - 0.5F, 3.4F, -2.6F, 5.0F, 5.4F, 5.2F);
      box(var0, GOLD, var2 - 0.5F, 8.4F, -2.6F, 5.0F, 0.8F, 5.2F);
      box(var0, DARK, var2 - 0.2F, 9.2F, -2.3F, 4.4F, 3.0F, 4.6F);

      for (int var6 = 0; var6 < 3; var6++) {
         boxRot(var0, GOLD, var2 + 0.6F + var6 * 1.5F, 12.0F, -1.8F, 0.45F, 0.0F, 0.0F, -0.35F, 0.0F, -0.35F, 0.7F, 2.2F, 0.7F);
      }
   }

   private static void buildWaist(PartDefinition var0) {
      box(var0, GOLD, -5.0F, 11.2F, -3.3F, 10.0F, 1.4F, 6.6F);

      for (int var4 : new int[]{-1, 1}) {
         boxRot(var0, SILVER, var4 * 4.6F, 12.4F, -0.6F, 0.1F, 0.0F, var4 * 0.22F, -1.9F, 0.0F, -2.4F, 3.8F, 6.4F, 4.8F);
         boxRot(var0, GOLD, var4 * 5.4F, 18.2F, -0.6F, 0.1F, 0.0F, var4 * 0.22F, -0.45F, 0.0F, -0.45F, 0.9F, 2.6F, 0.9F);
      }

      box(var0, RED, -1.7F, 12.4F, -3.5F, 3.4F, 7.6F, 0.6F);
      box(var0, GOLD, -1.7F, 19.4F, -3.6F, 3.4F, 0.6F, 0.7F);
   }

   private static void buildLeg(PartDefinition var0, int var1, boolean var2) {
      if (var2) {
         box(var0, SILVER, -2.5F, -1.2F, -2.7F, 5.0F, 7.4F, 5.4F);
         box(var0, SHADE, -2.5F, 4.6F, -2.8F, 5.0F, 1.0F, 5.6F);
         boxRot(var0, GOLD, var1 * 2.7F, 0.6F, 0.0F, 0.0F, 0.0F, var1 * 0.7F, -0.45F, -3.4F, -0.45F, 0.9F, 3.6F, 0.9F);
         box(var0, RED, -0.5F, 0.4F, -3.0F, 1.0F, 4.6F, 0.5F);
      } else {
         box(var0, SILVER, -2.4F, 5.4F, -2.6F, 4.8F, 6.4F, 5.2F);
         box(var0, GOLD, -2.4F, 5.4F, -2.7F, 4.8F, 0.8F, 5.4F);
         boxRot(var0, GOLD, 0.0F, 7.2F, -2.9F, 0.0F, 0.0F, 0.785F, -1.0F, -1.0F, -0.3F, 2.0F, 2.0F, 0.6F);
         boxRot(var0, GOLD, var1 * 2.6F, 8.6F, 0.8F, -0.4F, 0.0F, var1 * 0.55F, -0.4F, -3.0F, -0.4F, 0.8F, 3.2F, 0.8F);
         box(var0, DARK, -2.3F, 11.4F, -2.5F, 4.6F, 1.6F, 5.0F);
         boxRot(var0, DARK, 0.0F, 12.6F, -3.4F, 0.35F, 0.0F, 0.0F, -1.7F, -0.7F, -2.2F, 3.4F, 1.4F, 2.6F);
         box(var0, GOLD, -2.3F, 11.0F, -2.6F, 4.6F, 0.55F, 5.2F);
      }
   }

   private static PartDefinition part(PartDefinition var0, String var1) {
      return var0.addOrReplaceChild(var1, CubeListBuilder.create(), PartPose.ZERO);
   }

   private static void box(PartDefinition var0, int[] var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      var0.addOrReplaceChild("p" + counter++, CubeListBuilder.create().texOffs(var1[0], var1[1]).addBox(var2, var3, var4, var5, var6, var7), PartPose.ZERO);
   }

   private static void boxRot(
      PartDefinition var0,
      int[] var1,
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
      float var13
   ) {
      var0.addOrReplaceChild(
         "p" + counter++,
         CubeListBuilder.create().texOffs(var1[0], var1[1]).addBox(var8, var9, var10, var11, var12, var13),
         PartPose.offsetAndRotation(var2, var3, var4, var5, var6, var7)
      );
   }
}
