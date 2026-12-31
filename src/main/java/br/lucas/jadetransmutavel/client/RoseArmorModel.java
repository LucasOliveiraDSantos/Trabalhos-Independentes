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

public final class RoseArmorModel extends HumanoidModel<LivingEntity> {
   private static final int[] WHITE = new int[]{0, 0};
   private static final int[] WHITE_SHADE = new int[]{64, 0};
   private static final int[] RED = new int[]{128, 0};
   private static final int[] DARK = new int[]{192, 0};
   private static final int[] BURGUNDY = new int[]{0, 32};
   private static final int[] ROSE = new int[]{64, 32};
   private static final int[] LEAF = new int[]{128, 32};
   private static final int[] JADE = new int[]{192, 32};
   private static final int[] BLACK = new int[]{0, 64};
   private static final int[] ROSE_DARK = new int[]{64, 64};
   private static final Map<EquipmentSlot, RoseArmorModel> CACHE = new EnumMap<>(EquipmentSlot.class);
   private final ModelPart tiara = this.head.hasChild("tiara") ? this.head.getChild("tiara") : null;
   private final ModelPart chestAnim = this.body.hasChild("chest_anim") ? this.body.getChild("chest_anim") : null;
   private final ModelPart core = this.chestAnim != null && this.chestAnim.hasChild("core") ? this.chestAnim.getChild("core") : null;
   private final ModelPart skirt = this.body.hasChild("skirt") ? this.body.getChild("skirt") : null;
   private final ModelPart pauldronR = this.rightArm.hasChild("pauldron") ? this.rightArm.getChild("pauldron") : null;
   private final ModelPart pauldronL = this.leftArm.hasChild("pauldron") ? this.leftArm.getChild("pauldron") : null;
   private static int counter;

   private RoseArmorModel(ModelPart var1) {
      super(var1);
   }

   public void animate(LivingEntity var1, EquipmentSlot var2) {
      float var3 = var1.tickCount + (float)(System.currentTimeMillis() % 50L) / 50.0F;
      this.animateInternal(var1.walkAnimation.position(), var1.walkAnimation.speed(), var3);
      if (var1 instanceof Player var4) {
         float var5 = TransformFx.slotScale(var4, var2);
         this.head.xScale = this.head.yScale = this.head.zScale = var5;
         this.body.xScale = this.body.yScale = this.body.zScale = var5;
         this.rightArm.xScale = this.rightArm.yScale = this.rightArm.zScale = var5;
         this.leftArm.xScale = this.leftArm.yScale = this.leftArm.zScale = var5;
         this.rightLeg.xScale = this.rightLeg.yScale = this.rightLeg.zScale = var5;
         this.leftLeg.xScale = this.leftLeg.yScale = this.leftLeg.zScale = var5;
      }
   }

   public void setupAnim(LivingEntity var1, float var2, float var3, float var4, float var5, float var6) {
      super.setupAnim(var1, var2, var3, var4, var5, var6);
      this.animateInternal(var2, var3, var4);
   }

   private void animateInternal(float var1, float var2, float var3) {
      float var4 = (float)Math.sin(var3 * 0.09F);
      if (this.chestAnim != null) {
         float var5 = 1.0F + 0.02F * var4;
         this.chestAnim.xScale = var5;
         this.chestAnim.zScale = var5;
         this.chestAnim.y = -0.07F * var4;
      }

      if (this.core != null) {
         float var6 = 1.0F + 0.14F * (float)Math.sin(var3 * 0.16F);
         this.core.xScale = var6;
         this.core.yScale = var6;
         this.core.zScale = var6;
      }

      if (this.pauldronR != null) {
         this.pauldronR.y = 0.2F * (float)Math.sin(var3 * 0.09F + 0.6F);
         this.pauldronR.zRot = 0.035F * (float)Math.sin(var3 * 0.07F);
      }

      if (this.pauldronL != null) {
         this.pauldronL.y = 0.2F * (float)Math.sin(var3 * 0.09F + 2.2F);
         this.pauldronL.zRot = -0.035F * (float)Math.sin(var3 * 0.07F + 1.0F);
      }

      if (this.skirt != null) {
         float var7 = Math.min(1.0F, var2);
         this.skirt.xRot = 0.1F * (float)Math.sin(var1 * 0.75F) * var7 + 0.025F * (float)Math.sin(var3 * 0.07F);
         this.skirt.zRot = 0.04F * (float)Math.sin(var1 * 0.5F) * var7;
      }

      if (this.tiara != null) {
         this.tiara.y = 0.09F * (float)Math.sin(var3 * 0.11F + 1.2F);
         this.tiara.zRot = 0.02F * (float)Math.sin(var3 * 0.08F);
      }
   }

   public static RoseArmorModel forSlot(EquipmentSlot var0) {
      return CACHE.computeIfAbsent(var0, var0x -> new RoseArmorModel(createLayer(var0x).bakeRoot()));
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
      if (var0 == EquipmentSlot.HEAD) {
         buildHelmet(var3);
      }

      if (var0 == EquipmentSlot.CHEST) {
         buildChest(var4);
         buildArm(var5, true);
         buildArm(var6, false);
      }

      if (var0 == EquipmentSlot.LEGS) {
         buildLeg(var7, true, false);
         buildLeg(var8, false, false);
         buildSkirt(var4);
      }

      if (var0 == EquipmentSlot.FEET) {
         buildLeg(var7, true, true);
         buildLeg(var8, false, true);
      }

      return LayerDefinition.create(var1, 256, 256);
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

   private static void rose(PartDefinition var0, float var1, float var2, float var3, float var4) {
      box(var0, ROSE, var1 - var4 / 2.0F, var2 - var4 / 2.0F, var3 - var4 / 2.0F, var4, var4, var4);
      box(var0, ROSE_DARK, var1 - var4 * 0.32F, var2 - var4 * 0.32F, var3 - var4 * 0.62F, var4 * 0.64F, var4 * 0.64F, var4 * 0.3F);
   }

   private static void leaf(PartDefinition var0, float var1, float var2, float var3, float var4) {
      boxRot(var0, LEAF, var1, var2, var3, 0.0F, 0.0F, var4, -1.6F, -0.5F, -0.25F, 3.2F, 1.0F, 0.5F);
   }

   private static void spike(PartDefinition var0, int[] var1, float var2, float var3, float var4, float var5, float var6) {
      boxRot(var0, var1, var2, var3, var4, 0.0F, 0.0F, var5, -0.55F, -var6, -0.55F, 1.1F, var6, 1.1F);
      boxRot(var0, var1, var2, var3, var4, 0.0F, 0.0F, var5, -0.3F, -var6 - 1.6F, -0.3F, 0.6F, 1.8F, 0.6F);
   }

   private static void buildHelmet(PartDefinition var0) {
      PartDefinition var1 = part(var0, "tiara");
      box(var1, BLACK, -4.5F, -7.9F, -4.9F, 9.0F, 1.5F, 1.1F);
      box(var1, RED, -4.5F, -6.7F, -5.05F, 9.0F, 0.45F, 0.5F);
      boxRot(var1, BLACK, -4.3F, -7.4F, -2.4F, 0.0F, 0.7F, 0.0F, -0.55F, -0.75F, -2.6F, 1.1F, 1.5F, 5.2F);
      boxRot(var1, BLACK, 4.3F, -7.4F, -2.4F, 0.0F, -0.7F, 0.0F, -0.55F, -0.75F, -2.6F, 1.1F, 1.5F, 5.2F);
      boxRot(var1, BLACK, 0.0F, -6.6F, -5.0F, 0.25F, 0.0F, 0.0F, -0.8F, 0.0F, -0.4F, 1.6F, 2.8F, 0.8F);
      boxRot(var1, RED, 0.0F, -4.2F, -5.35F, 0.25F, 0.0F, 0.785F, -0.55F, -0.55F, -0.3F, 1.1F, 1.1F, 0.6F);
      boxRot(var1, JADE, 0.0F, -7.15F, -5.25F, 0.0F, 0.0F, 0.785F, -0.8F, -0.8F, -0.35F, 1.6F, 1.6F, 0.7F);

      for (int var5 : new int[]{-1, 1}) {
         float var6 = var5 * 3.7F;
         boxRot(var1, BLACK, var6, -7.6F, -0.6F, -0.18F, 0.0F, var5 * 0.48F, -0.85F, -5.2F, -0.85F, 1.7F, 5.4F, 1.7F);
         boxRot(var1, BLACK, var6 + var5 * 2.5F, -12.2F, -1.4F, -0.28F, 0.0F, var5 * 0.3F, -0.62F, -5.6F, -0.62F, 1.24F, 5.8F, 1.24F);
         boxRot(var1, RED, var6 + var5 * 4.1F, -17.4F, -2.2F, -0.35F, 0.0F, var5 * 0.22F, -0.36F, -3.4F, -0.36F, 0.72F, 3.6F, 0.72F);
         boxRot(var1, BLACK, var6 - var5 * 0.6F, -8.2F, 0.8F, -0.1F, 0.0F, var5 * 0.16F, -0.55F, -4.6F, -0.55F, 1.1F, 4.8F, 1.1F);
         boxRot(var1, RED, var6 + var5 * 0.2F, -12.6F, 0.5F, -0.15F, 0.0F, var5 * 0.1F, -0.3F, -2.6F, -0.3F, 0.6F, 2.8F, 0.6F);
         boxRot(var1, BLACK, var6 + var5 * 1.6F, -10.4F, -1.0F, 0.0F, 0.0F, var5 * 1.05F, -0.42F, -3.6F, -0.42F, 0.84F, 3.8F, 0.84F);
         boxRot(var1, BLACK, var6 + var5 * 3.2F, -14.6F, -1.8F, 0.0F, 0.0F, var5 * 0.95F, -0.34F, -3.0F, -0.34F, 0.68F, 3.2F, 0.68F);
         boxRot(var1, BLACK, var6 + var5 * 0.9F, -9.2F, 1.6F, 0.55F, 0.0F, var5 * 0.65F, -0.4F, -3.2F, -0.4F, 0.8F, 3.4F, 0.8F);
         boxRot(var1, RED, var6 + var5 * 0.55F, -7.7F, -1.55F, -0.18F, 0.0F, var5 * 0.48F, -0.22F, -5.0F, -0.22F, 0.44F, 5.2F, 0.44F);
         rose(var1, var6 + var5 * 0.9F, -7.9F, -3.6F, 2.7F);
         rose(var1, var6 - var5 * 1.4F, -8.6F, -4.2F, 2.1F);
         leaf(var1, var6 + var5 * 1.9F, -6.9F, -3.8F, var5 * 0.9F);
      }
   }

   private static void buildChest(PartDefinition var0) {
      PartDefinition var1 = part(var0, "chest_anim");
      box(var1, DARK, -4.4F, -0.4F, -2.7F, 8.8F, 12.6F, 5.4F);
      box(var1, WHITE, -4.9F, 0.1F, -3.2F, 9.8F, 7.6F, 6.4F);
      box(var1, WHITE_SHADE, -4.9F, 7.0F, -3.35F, 9.8F, 1.1F, 6.7F);
      box(var1, RED, -4.9F, -0.5F, -3.35F, 9.8F, 1.2F, 6.7F);
      box(var1, WHITE_SHADE, -0.7F, 0.6F, -3.75F, 1.4F, 6.6F, 0.7F);
      PartDefinition var2 = var1.addOrReplaceChild(
         "core",
         CubeListBuilder.create().texOffs(JADE[0], JADE[1]).addBox(-1.15F, -1.15F, -0.35F, 2.3F, 2.3F, 0.7F),
         PartPose.offsetAndRotation(0.0F, 3.4F, -3.9F, 0.0F, 0.0F, 0.785F)
      );
      boxRot(var1, RED, -2.7F, 2.2F, -3.55F, 0.0F, 0.0F, 0.62F, -2.6F, -0.55F, -0.3F, 5.2F, 1.1F, 0.6F);
      boxRot(var1, RED, 2.7F, 2.2F, -3.55F, 0.0F, 0.0F, -0.62F, -2.6F, -0.55F, -0.3F, 5.2F, 1.1F, 0.6F);
      boxRot(var1, RED, -2.9F, 5.6F, -3.55F, 0.0F, 0.0F, -0.5F, -2.4F, -0.5F, -0.3F, 4.8F, 1.0F, 0.6F);
      boxRot(var1, RED, 2.9F, 5.6F, -3.55F, 0.0F, 0.0F, 0.5F, -2.4F, -0.5F, -0.3F, 4.8F, 1.0F, 0.6F);
      box(var1, DARK, -4.3F, 7.8F, -2.6F, 8.6F, 4.4F, 5.2F);
      boxRot(var1, WHITE, 0.0F, 10.0F, -2.95F, 0.0F, 0.0F, 0.72F, -4.6F, -0.65F, -0.3F, 9.2F, 1.3F, 0.6F);
      boxRot(var1, WHITE, 0.0F, 10.0F, -3.05F, 0.0F, 0.0F, -0.72F, -4.6F, -0.65F, -0.3F, 9.2F, 1.3F, 0.6F);
      box(var1, BURGUNDY, -4.6F, 11.7F, -2.9F, 9.2F, 1.5F, 5.8F);
      rose(var1, 0.0F, 12.4F, -3.3F, 2.6F);
      box(var1, WHITE_SHADE, -4.2F, 0.6F, 3.1F, 8.4F, 6.8F, 0.9F);
      rose(var1, 0.0F, 3.6F, 4.3F, 3.6F);
      leaf(var1, -2.6F, 5.6F, 4.2F, 0.9F);
      leaf(var1, 2.6F, 5.6F, 4.2F, -0.9F);
      boxRot(var1, LEAF, -3.4F, 8.5F, 3.0F, 0.0F, 0.0F, 0.5F, -0.35F, -3.4F, -0.35F, 0.7F, 6.8F, 0.7F);
      boxRot(var1, LEAF, 3.4F, 8.5F, 3.0F, 0.0F, 0.0F, -0.5F, -0.35F, -3.4F, -0.35F, 0.7F, 6.8F, 0.7F);
   }

   private static void buildSkirt(PartDefinition var0) {
      var0 = part(var0, "skirt");
      boxRot(var0, BURGUNDY, 0.0F, 12.6F, -2.9F, -0.13F, 0.0F, 0.0F, -3.1F, 0.0F, -0.45F, 6.2F, 7.6F, 0.9F);
      boxRot(var0, BURGUNDY, 0.0F, 12.6F, 2.9F, 0.16F, 0.0F, 0.0F, -3.4F, 0.0F, -0.45F, 6.8F, 8.6F, 0.9F);
      boxRot(var0, WHITE, -4.9F, 12.4F, -0.6F, 0.0F, 0.0F, 0.2F, -1.5F, 0.0F, -2.5F, 3.0F, 6.4F, 5.0F);
      boxRot(var0, WHITE, 4.9F, 12.4F, -0.6F, 0.0F, 0.0F, -0.2F, -1.5F, 0.0F, -2.5F, 3.0F, 6.4F, 5.0F);
      boxRot(var0, RED, -5.6F, 18.2F, -0.6F, 0.0F, 0.0F, 0.2F, -1.5F, 0.0F, -2.5F, 3.0F, 1.0F, 5.0F);
      boxRot(var0, RED, 5.6F, 18.2F, -0.6F, 0.0F, 0.0F, -0.2F, -1.5F, 0.0F, -2.5F, 3.0F, 1.0F, 5.0F);
      rose(var0, -5.4F, 14.6F, -3.0F, 3.0F);
      rose(var0, 5.2F, 15.4F, -2.8F, 2.6F);
      leaf(var0, -5.8F, 16.6F, -2.9F, 0.8F);
      leaf(var0, 5.6F, 17.2F, -2.7F, -0.8F);
   }

   private static void buildArm(PartDefinition var0, boolean var1) {
      float var2 = var1 ? -1.0F : 1.0F;
      float var3 = var1 ? -3.0F : -1.0F;
      box(var0, DARK, var3 - 0.4F, -2.2F, -2.4F, 4.8F, 12.6F, 4.8F);
      PartDefinition var4 = part(var0, "pauldron");
      box(var4, WHITE, var3 - 2.2F, -4.6F, -4.3F, 8.4F, 4.2F, 8.6F);
      box(var4, RED, var3 - 2.5F, -1.2F, -4.6F, 9.0F, 1.3F, 9.2F);
      box(var4, WHITE_SHADE, var3 - 1.8F, 0.1F, -3.9F, 7.6F, 2.6F, 7.8F);
      box(var4, RED, var3 - 2.0F, 2.5F, -4.1F, 8.0F, 1.0F, 8.2F);
      spike(var4, RED, var3 + (var1 ? -1.6F : 5.6F), -4.4F, -1.6F, var2 * 0.55F, 5.6F);
      spike(var4, WHITE, var3 + (var1 ? -1.4F : 5.4F), -4.2F, 2.6F, var2 * 0.85F, 4.2F);
      if (!var1) {
         rose(var4, 4.6F, -3.4F, -3.4F, 4.2F);
         rose(var4, 6.4F, -1.2F, -2.6F, 3.4F);
         rose(var4, 3.4F, -0.6F, -4.4F, 3.0F);
         rose(var4, 6.8F, 1.8F, -1.4F, 2.8F);
         rose(var4, 5.2F, 3.8F, -2.8F, 2.5F);
         leaf(var4, 2.6F, -4.6F, -4.0F, 0.8F);
         leaf(var4, 7.4F, -3.0F, -3.4F, -1.0F);
         leaf(var4, 4.2F, 2.2F, -4.6F, 0.5F);
         boxRot(var4, LEAF, 5.6F, 5.5F, -2.9F, 0.0F, 0.0F, 0.28F, -0.35F, -4.5F, -0.35F, 0.7F, 9.0F, 0.7F);
      } else {
         rose(var4, -4.4F, -3.0F, -3.2F, 3.2F);
         rose(var4, -5.8F, -0.4F, -2.2F, 2.6F);
         leaf(var4, -3.2F, -4.4F, -3.8F, -0.8F);
         boxRot(var4, LEAF, -4.6F, 5.0F, -2.8F, 0.0F, 0.0F, -0.25F, -0.35F, -4.0F, -0.35F, 0.7F, 8.0F, 0.7F);
      }

      box(var0, WHITE, var3 - 0.7F, 5.6F, -2.7F, 5.4F, 5.2F, 5.4F);
      box(var0, RED, var3 - 0.8F, 5.0F, -2.8F, 5.6F, 1.0F, 5.6F);
      box(var0, BLACK, var3 - 0.5F, 10.6F, -2.5F, 5.0F, 2.4F, 5.0F);

      for (int var5 = 0; var5 < 3; var5++) {
         boxRot(var0, BLACK, var3 + 0.4F + var5 * 1.7F, 13.0F, -1.2F, 0.35F, 0.0F, 0.0F, -0.45F, 0.0F, -0.45F, 0.9F, 2.6F, 0.9F);
      }

      rose(var0, var3 + 2.0F, 7.8F, -3.2F, 2.2F);
   }

   private static void buildLeg(PartDefinition var0, boolean var1, boolean var2) {
      if (!var2) {
         box(var0, DARK, -2.4F, -0.4F, -2.4F, 4.8F, 12.4F, 4.8F);
         box(var0, WHITE, -2.6F, 0.2F, -3.1F, 5.2F, 5.6F, 1.6F);
         box(var0, WHITE_SHADE, -2.6F, 0.2F, 1.7F, 5.2F, 5.6F, 1.4F);
         box(var0, RED, -2.7F, 5.6F, -2.9F, 5.4F, 1.6F, 5.8F);
         rose(var0, 0.0F, 6.4F, -3.6F, 2.4F);
         boxRot(var0, LEAF, var1 ? -2.9F : 2.9F, 4.2F, -2.2F, 0.0F, 0.0F, var1 ? 0.4F : -0.4F, -0.35F, -3.6F, -0.35F, 0.7F, 7.2F, 0.7F);
         leaf(var0, var1 ? -3.2F : 3.2F, 1.6F, -2.4F, var1 ? 1.0F : -1.0F);
      }

      box(var0, WHITE, -2.6F, 7.4F, -3.0F, 5.2F, 4.8F, 5.9F);
      box(var0, RED, -2.75F, 11.6F, -3.15F, 5.5F, 1.1F, 6.2F);
      box(var0, BLACK, -2.5F, 12.4F, -3.4F, 5.0F, 1.8F, 7.6F);
      boxRot(var0, BLACK, 0.0F, 13.4F, -4.4F, 0.18F, 0.0F, 0.0F, -1.7F, -0.7F, -2.6F, 3.4F, 1.4F, 2.8F);
      spike(var0, RED, var1 ? -2.4F : 2.4F, 8.2F, 2.6F, var1 ? 0.5F : -0.5F, 3.4F);
      rose(var0, var1 ? -2.9F : 2.9F, 9.6F, -2.6F, 2.0F);
   }
}
