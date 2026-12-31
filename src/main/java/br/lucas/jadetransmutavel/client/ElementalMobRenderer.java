package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.entity.ElementalMob;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ElementalMobRenderer extends MobRenderer<ElementalMob, ElementalMobRenderer.Model> {
   private final ResourceLocation texture;
   private static final int ROCK = -1;
   private static final int ROCK_D = -4671292;
   private static final int ROCK_DD = -7697768;
   private static final int BONE = -1;
   private static final int STEEL = -2564376;
   private static final int GOLD = -1525686;

   public ElementalMobRenderer(Context var1, ElementalMob.Variant var2) {
      super(var1, new ElementalMobRenderer.Model(var2), var2 == ElementalMob.Variant.MAGMA_HOUND ? 0.6F : 0.75F);
      this.texture = ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "textures/entity/" + var2.name().toLowerCase() + ".png");
   }

   public ResourceLocation getTextureLocation(ElementalMob var1) {
      return this.texture;
   }

   private static ElementalMobRenderer.Spec s(String var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      return new ElementalMobRenderer.Spec(var0, var1, var2, var3, var4, var5, var6, var7);
   }

   private static List<ElementalMobRenderer.Spec> specs(ElementalMob.Variant var0) {
      ArrayList var1 = new ArrayList();
      switch (var0) {
         case VOID_COLOSSUS:
         case ACID_DEVOURER:
            boolean var10 = var0 == ElementalMob.Variant.ACID_DEVOURER;
            int var13 = var10 ? -7536876 : -3931905;
            int var15 = var10 ? -3735734 : -45569;
            var1.add(s("leg_l", -0.28F, 0.32F, 0.0F, 0.44F, 0.6F, 0.5F, -4671292).rot(0.0F, 0.0F, 0.14F).swing(0.0F, 0.55F));
            var1.add(s("leg_r", 0.28F, 0.32F, 0.0F, 0.44F, 0.6F, 0.5F, -4671292).rot(0.0F, 0.0F, -0.14F).swing(3.14F, 0.55F));
            var1.add(s("foot_l", -0.32F, 0.09F, -0.04F, 0.52F, 0.2F, 0.62F, var13).glowPart().swing(0.0F, 0.4F));
            var1.add(s("foot_r", 0.32F, 0.09F, -0.04F, 0.52F, 0.2F, 0.62F, var13).glowPart().swing(3.14F, 0.4F));
            var1.add(s("hips", 0.0F, 0.72F, 0.0F, 0.88F, 0.38F, 0.56F, -7697768));
            var1.add(s("torso", 0.0F, 1.18F, 0.0F, 1.08F, 0.78F, 0.66F, -1).rot(0.16F, 0.0F, 0.0F).bob(1.2F));
            var1.add(s("chest_glow", 0.0F, 1.2F, -0.36F, 0.52F, 0.58F, 0.08F, var13).glowPart().rot(0.16F, 0.0F, 0.2F).bob(1.2F));
            if (var10) {
               var1.add(s("chest_eye_l", -0.24F, 1.34F, -0.42F, 0.13F, 0.13F, 0.05F, -14009838).bob(1.2F));
               var1.add(s("chest_eye_r", 0.24F, 1.34F, -0.42F, 0.13F, 0.13F, 0.05F, -14009838).bob(1.2F));
               var1.add(s("chest_mouth", 0.0F, 1.02F, -0.42F, 0.34F, 0.1F, 0.05F, -14009838).bob(1.2F));
            }

            var1.add(s("head", 0.0F, 1.7F, -0.1F, 0.44F, 0.44F, 0.44F, -4671292).bob(1.6F));
            var1.add(s("eyes", 0.0F, 1.74F, -0.34F, 0.28F, 0.08F, 0.05F, var15).glowPart().bob(1.6F));
            var1.add(s("brow", 0.0F, 1.9F, -0.16F, 0.52F, 0.14F, 0.4F, -7697768).rot(0.3F, 0.0F, 0.0F).bob(1.6F));
            var1.add(s("shoulder_l", -0.8F, 1.56F, 0.0F, 0.64F, 0.88F, 0.72F, -1).rot(0.1F, 0.0F, 0.38F).swing(3.14F, 0.3F));
            var1.add(s("shoulder_r", 0.8F, 1.56F, 0.0F, 0.64F, 0.88F, 0.72F, -1).rot(0.1F, 0.0F, -0.38F).swing(0.0F, 0.3F));
            var1.add(s("spike_l", -0.98F, 1.98F, 0.05F, 0.24F, 0.52F, 0.32F, -7697768).rot(-0.2F, 0.0F, 0.55F).swing(3.14F, 0.3F));
            var1.add(s("spike_r", 0.98F, 1.98F, 0.05F, 0.24F, 0.52F, 0.32F, -7697768).rot(-0.2F, 0.0F, -0.55F).swing(0.0F, 0.3F));
            var1.add(s("arm_l", -0.94F, 1.04F, 0.0F, 0.46F, 0.76F, 0.52F, -4671292).rot(0.0F, 0.0F, 0.16F).swing(3.14F, 0.5F));
            var1.add(s("arm_r", 0.94F, 1.04F, 0.0F, 0.46F, 0.76F, 0.52F, -4671292).rot(0.0F, 0.0F, -0.16F).swing(0.0F, 0.5F));
            var1.add(s("hand_l", -1.0F, 0.56F, -0.02F, 0.56F, 0.62F, 0.62F, var13).glowPart().swing(3.14F, 0.55F));
            var1.add(s("hand_r", 1.0F, 0.56F, -0.02F, 0.56F, 0.62F, 0.62F, var13).glowPart().swing(0.0F, 0.55F));
            var1.add(s("finger_l", -1.12F, 0.18F, -0.14F, 0.16F, 0.3F, 0.2F, var15).glowPart().swing(3.14F, 0.55F));
            var1.add(s("finger_r", 1.12F, 0.18F, -0.14F, 0.16F, 0.3F, 0.2F, var15).glowPart().swing(0.0F, 0.55F));
            var1.add(s("back_shard", 0.0F, 1.5F, 0.42F, 0.3F, 0.7F, 0.24F, -7697768).rot(-0.45F, 0.0F, 0.15F).bob(1.2F));
            break;
         case GLACIAL_LAMENT:
            byte var9 = -1;
            int var12 = -4200718;
            int var14 = -54742;
            var1.add(s("leg_l", -0.26F, 0.38F, 0.05F, 0.32F, 0.76F, 0.36F, -7697768).swing(0.0F, 0.6F));
            var1.add(s("leg_r", 0.26F, 0.38F, 0.05F, 0.32F, 0.76F, 0.36F, -7697768).swing(3.14F, 0.6F));
            var1.add(s("foot_l", -0.26F, 0.07F, -0.03F, 0.38F, 0.16F, 0.52F, var12).swing(0.0F, 0.45F));
            var1.add(s("foot_r", 0.26F, 0.07F, -0.03F, 0.38F, 0.16F, 0.52F, var12).swing(3.14F, 0.45F));
            var1.add(s("torso", 0.0F, 1.28F, 0.05F, 1.18F, 0.98F, 0.82F, var9).rot(0.34F, 0.0F, 0.0F).bob(1.0F));
            var1.add(s("belly", 0.0F, 0.88F, -0.12F, 0.8F, 0.5F, 0.6F, var12).rot(0.34F, 0.0F, 0.0F).bob(1.0F));

            for (int var17 = 0; var17 < 3; var17++) {
               float var19 = (var17 - 1) * 0.36F;
               float var21 = 1.34F - Math.abs(var17 - 1) * 0.07F;
               var1.add(s("skull" + var17, var19, var21, -0.46F, 0.32F, 0.36F, 0.28F, -1).rot(0.25F, (var17 - 1) * 0.25F, 0.0F).bob(1.4F + var17 * 0.5F));
               var1.add(s("skull_eyes" + var17, var19, var21 + 0.03F, -0.62F, 0.2F, 0.07F, 0.04F, var14).glowPart().bob(1.4F + var17 * 0.5F));
               var1.add(s("skull_jaw" + var17, var19, var21 - 0.24F, -0.48F, 0.22F, 0.12F, 0.2F, -2567486).bob(1.4F + var17 * 0.5F));
            }

            float[][] var18 = new float[][]{
               {-0.42F, 1.95F, 0.3F, -0.55F, 0.35F},
               {-0.1F, 2.05F, 0.38F, -0.7F, 0.1F},
               {0.3F, 2.0F, 0.34F, -0.6F, -0.3F},
               {0.58F, 1.82F, 0.26F, -0.5F, -0.55F}
            };

            for (int var20 = 0; var20 < var18.length; var20++) {
               float[] var22 = var18[var20];
               var1.add(s("sword" + var20, var22[0], var22[1], var22[2], 0.08F, 0.85F, 0.18F, -2564376).rot(var22[3], 0.0F, var22[4]).bob(1.0F));
               var1.add(s("guard" + var20, var22[0], var22[1] + 0.42F, var22[2] + 0.24F, 0.34F, 0.07F, 0.22F, -1525686).rot(var22[3], 0.0F, var22[4]).bob(1.0F));
            }

            var1.add(s("ice_shard_l", -0.62F, 1.72F, 0.18F, 0.3F, 0.8F, 0.4F, var9).rot(-0.4F, 0.0F, 0.45F).bob(1.0F));
            var1.add(s("ice_shard_r", 0.62F, 1.72F, 0.18F, 0.3F, 0.8F, 0.4F, var9).rot(-0.4F, 0.0F, -0.45F).bob(1.0F));
            var1.add(s("arm_l", -0.86F, 0.98F, -0.05F, 0.4F, 1.2F, 0.44F, var9).rot(0.12F, 0.0F, 0.18F).swing(3.14F, 0.45F));
            var1.add(s("arm_r", 0.86F, 0.98F, -0.05F, 0.4F, 1.2F, 0.44F, var9).rot(0.12F, 0.0F, -0.18F).swing(0.0F, 0.45F));
            var1.add(s("hand_l", -0.96F, 0.34F, -0.14F, 0.46F, 0.52F, 0.52F, var12).swing(3.14F, 0.5F));
            var1.add(s("hand_r", 0.96F, 0.34F, -0.14F, 0.46F, 0.52F, 0.52F, var12).swing(0.0F, 0.5F));
            var1.add(s("claw_l", -1.06F, 0.1F, -0.3F, 0.14F, 0.34F, 0.18F, -1508609).glowPart().rot(0.5F, 0.0F, 0.2F).swing(3.14F, 0.5F));
            var1.add(s("claw_r", 1.06F, 0.1F, -0.3F, 0.14F, 0.34F, 0.18F, -1508609).glowPart().rot(0.5F, 0.0F, -0.2F).swing(0.0F, 0.5F));
            var1.add(s("chain", -0.4F, 0.78F, -0.42F, 0.08F, 0.55F, 0.08F, -12961212).rot(0.0F, 0.0F, 0.35F).bob(2.2F));
            var1.add(s("lantern", -0.52F, 0.42F, -0.44F, 0.3F, 0.4F, 0.3F, -10861006).bob(2.2F));
            var1.add(s("lantern_glow", -0.52F, 0.42F, -0.44F, 0.2F, 0.26F, 0.2F, -15270).glowPart().bob(2.2F));
            break;
         case MAGMA_HOUND:
            int var8 = -34304;
            short var11 = -15360;
            var1.add(s("body", 0.0F, 0.82F, 0.12F, 0.64F, 0.62F, 1.3F, -1).bob(0.8F));
            var1.add(s("chest_glow", 0.0F, 0.72F, -0.42F, 0.5F, 0.5F, 0.5F, var8).glowPart().bob(0.8F));
            var1.add(s("belly_glow", 0.0F, 0.56F, 0.2F, 0.44F, 0.3F, 0.9F, var11).glowPart().bob(0.8F));
            var1.add(s("head", 0.0F, 0.92F, -0.78F, 0.56F, 0.56F, 0.6F, -4671292).bob(1.2F));
            var1.add(s("snout", 0.0F, 0.76F, -1.16F, 0.38F, 0.32F, 0.38F, -7697768).bob(1.2F));
            var1.add(s("jaw", 0.0F, 0.58F, -1.1F, 0.34F, 0.14F, 0.42F, var8).glowPart().bob(1.2F));
            var1.add(s("eye", 0.0F, 1.02F, -1.1F, 0.32F, 0.32F, 0.07F, var11).glowPart().bob(1.2F));
            var1.add(s("pupil", 0.0F, 1.02F, -1.15F, 0.13F, 0.13F, 0.04F, -12576256).bob(1.2F));
            var1.add(s("eye_side_l", -0.3F, 0.98F, -0.92F, 0.05F, 0.16F, 0.16F, var8).glowPart().bob(1.2F));
            var1.add(s("eye_side_r", 0.3F, 0.98F, -0.92F, 0.05F, 0.16F, 0.16F, var8).glowPart().bob(1.2F));
            var1.add(s("horn_l", -0.2F, 1.48F, -0.62F, 0.18F, 0.85F, 0.3F, -7697768).rot(-0.35F, 0.0F, 0.22F).bob(1.2F));
            var1.add(s("horn_r", 0.2F, 1.48F, -0.62F, 0.18F, 0.85F, 0.3F, -7697768).rot(-0.35F, 0.0F, -0.22F).bob(1.2F));
            float[][] var4 = new float[][]{{-0.25F, 1.3F, 0.75F}, {0.05F, 1.42F, 0.95F}, {0.35F, 1.32F, 0.8F}, {0.62F, 1.18F, 0.6F}};

            for (int var5 = 0; var5 < var4.length; var5++) {
               var1.add(
                  s("spike" + var5, 0.0F, var4[var5][1], var4[var5][0], 0.2F, var4[var5][2], 0.3F, -7697768)
                     .rot(-0.3F, 0.0F, var5 % 2 == 0 ? 0.12F : -0.12F)
                     .bob(0.8F)
               );
            }

            float[][] var16 = new float[][]{{-0.27F, -0.42F, 0.0F}, {0.27F, -0.42F, 3.14F}, {-0.27F, 0.58F, 3.14F}, {0.27F, 0.58F, 0.0F}};
            String[] var6 = new String[]{"leg_fl", "leg_fr", "leg_bl", "leg_br"};

            for (int var7 = 0; var7 < 4; var7++) {
               var1.add(s(var6[var7], var16[var7][0], 0.32F, var16[var7][1], 0.28F, 0.64F, 0.32F, -4671292).swing(var16[var7][2], 0.85F));
               var1.add(s("paw" + var7, var16[var7][0], 0.08F, var16[var7][1] - 0.05F, 0.34F, 0.18F, 0.44F, var8).glowPart().swing(var16[var7][2], 0.7F));
            }

            var1.add(s("tail", 0.0F, 1.0F, 0.92F, 0.2F, 0.24F, 0.55F, var8).glowPart().rot(-0.7F, 0.0F, 0.0F).bob(1.8F));
            var1.add(s("tail_tip", 0.0F, 1.24F, 1.14F, 0.16F, 0.4F, 0.2F, -7697768).rot(-0.5F, 0.0F, 0.0F).bob(2.4F));
            break;
         case MAGMA_PILLAR:
            int var2 = -34304;
            short var3 = -15360;
            var1.add(s("pool", 0.0F, 0.07F, 0.0F, 1.15F, 0.14F, 1.15F, var2).glowPart());
            var1.add(s("column_low", 0.0F, 0.45F, 0.0F, 0.62F, 0.8F, 0.62F, var3).glowPart().bob(0.6F));
            var1.add(s("column_mid", 0.0F, 1.05F, 0.0F, 0.5F, 0.75F, 0.5F, var2).glowPart().bob(0.9F));
            var1.add(s("shell_l", -0.42F, 0.55F, 0.05F, 0.3F, 1.05F, 0.62F, -7697768).rot(0.0F, 0.0F, 0.16F));
            var1.add(s("shell_r", 0.42F, 0.55F, 0.05F, 0.3F, 1.05F, 0.62F, -7697768).rot(0.0F, 0.0F, -0.16F));
            var1.add(s("shell_back", 0.0F, 0.7F, 0.4F, 0.6F, 1.3F, 0.28F, -4671292).rot(-0.14F, 0.0F, 0.0F));
            var1.add(s("torso", 0.0F, 1.66F, 0.0F, 1.02F, 0.62F, 0.66F, -1).bob(1.2F));
            var1.add(s("chest_glow", 0.0F, 1.62F, -0.36F, 0.4F, 0.5F, 0.08F, var3).glowPart().rot(0.0F, 0.0F, 0.15F).bob(1.2F));
            var1.add(s("head", 0.0F, 2.08F, -0.05F, 0.42F, 0.46F, 0.42F, -4671292).bob(1.7F));
            var1.add(s("face_glow", 0.0F, 2.04F, -0.28F, 0.26F, 0.34F, 0.06F, var3).glowPart().bob(1.7F));
            var1.add(s("crest", 0.0F, 2.4F, 0.08F, 0.2F, 0.4F, 0.34F, -7697768).rot(-0.3F, 0.0F, 0.0F).bob(1.7F));
            var1.add(s("shoulder_l", -0.74F, 1.86F, 0.0F, 0.58F, 0.62F, 0.64F, -1).rot(0.0F, 0.0F, 0.3F).swing(3.14F, 0.35F));
            var1.add(s("shoulder_r", 0.74F, 1.86F, 0.0F, 0.58F, 0.62F, 0.64F, -1).rot(0.0F, 0.0F, -0.3F).swing(0.0F, 0.35F));
            var1.add(s("arm_l", -0.88F, 1.22F, 0.0F, 0.36F, 1.0F, 0.4F, var2).glowPart().swing(3.14F, 0.45F));
            var1.add(s("arm_r", 0.88F, 1.22F, 0.0F, 0.36F, 1.0F, 0.4F, var2).glowPart().swing(0.0F, 0.45F));
            var1.add(s("drip_l", -0.72F, 0.95F, 0.14F, 0.1F, 0.6F, 0.1F, var3).glowPart().swing(3.14F, 0.45F));
            var1.add(s("drip_r", 0.72F, 0.95F, 0.14F, 0.1F, 0.6F, 0.1F, var3).glowPart().swing(0.0F, 0.45F));
            var1.add(s("hand_l", -0.92F, 0.58F, -0.02F, 0.52F, 0.56F, 0.54F, -4671292).swing(3.14F, 0.5F));
            var1.add(s("hand_r", 0.92F, 0.58F, -0.02F, 0.52F, 0.56F, 0.54F, -4671292).swing(0.0F, 0.5F));
            var1.add(s("claw_l", -1.04F, 0.22F, -0.16F, 0.15F, 0.36F, 0.18F, var3).glowPart().rot(0.4F, 0.0F, 0.25F).swing(3.14F, 0.5F));
            var1.add(s("claw_r", 1.04F, 0.22F, -0.16F, 0.15F, 0.36F, 0.18F, var3).glowPart().rot(0.4F, 0.0F, -0.25F).swing(0.0F, 0.5F));
      }

      return var1;
   }

   public static class Model extends EntityModel<ElementalMob> {
      private final ElementalMob.Variant variant;
      private final List<ElementalMobRenderer.Spec> specs;
      private final List<ModelPart> parts = new ArrayList<>();

      Model(ElementalMob.Variant var1) {
         this.variant = var1;
         this.specs = ElementalMobRenderer.specs(var1);
         ModelPart var2 = createLayer(var1).bakeRoot();

         for (ElementalMobRenderer.Spec var4 : this.specs) {
            this.parts.add(var2.getChild(var4.name()));
         }
      }

      private static LayerDefinition createLayer(ElementalMob.Variant var0) {
         MeshDefinition var1 = new MeshDefinition();
         PartDefinition var2 = var1.getRoot();

         for (ElementalMobRenderer.Spec var4 : ElementalMobRenderer.specs(var0)) {
            int var5 = var4.glow() ? 112 : (var4.name().startsWith("skull") && !var4.name().contains("eyes") ? 80 : 0);
            int var6 = var4.glow() ? 112 : 0;
            var2.addOrReplaceChild(
               var4.name(),
               CubeListBuilder.create()
                  .texOffs(var5, var6)
                  .addBox(-var4.dx() * 8.0F, -var4.dy() * 8.0F, -var4.dz() * 8.0F, var4.dx() * 16.0F, var4.dy() * 16.0F, var4.dz() * 16.0F),
               PartPose.offsetAndRotation(var4.x() * 16.0F, 24.0F - var4.y() * 16.0F, var4.z() * 16.0F, var4.rx(), var4.ry(), var4.rz())
            );
         }

         return LayerDefinition.create(var1, 128, 128);
      }

      public void setupAnim(ElementalMob var1, float var2, float var3, float var4, float var5, float var6) {
         float var7 = var1.swinging ? Mth.sin(var1.getAttackAnim(0.0F) * 3.14159F) : 0.0F;

         for (int var8 = 0; var8 < this.specs.size(); var8++) {
            ElementalMobRenderer.Spec var9 = this.specs.get(var8);
            ModelPart var10 = this.parts.get(var8);
            var10.x = var9.x() * 16.0F;
            var10.z = var9.z() * 16.0F;
            var10.y = 24.0F - var9.y() * 16.0F - (var9.bobAmp() > 0.0F ? Mth.sin(var4 * 0.09F + var8 * 0.7F) * var9.bobAmp() : 0.0F);
            var10.xRot = var9.rx();
            var10.yRot = var9.ry();
            var10.zRot = var9.rz();
            var10.xScale = var10.yScale = var10.zScale = 1.0F;
            if (!Float.isNaN(var9.swingPhase())) {
               var10.xRot = var10.xRot + Mth.cos(var2 * 0.6662F + var9.swingPhase()) * var9.swingAmp() * var3;
            }

            String var11 = var9.name();
            if (var11.equals("head") || var11.equals("eyes") || var11.equals("face_glow") || var11.equals("brow")) {
               var10.yRot += var5 * (float) (Math.PI / 180.0) * 0.7F;
               var10.xRot += var6 * (float) (Math.PI / 180.0) * 0.7F;
            }

            if (var7 > 0.0F) {
               if (!var11.equals("arm_r") && !var11.equals("hand_r") && !var11.equals("claw_r") && !var11.equals("finger_r")) {
                  if (this.variant != ElementalMob.Variant.MAGMA_HOUND || !var11.equals("head") && !var11.equals("snout") && !var11.equals("eye")) {
                     if (this.variant == ElementalMob.Variant.MAGMA_PILLAR && (var11.equals("arm_l") || var11.equals("hand_l"))) {
                        var10.xRot -= var7 * 1.2F;
                     }
                  } else {
                     var10.z -= var7 * 7.0F;
                     var10.xRot += var7 * 0.35F;
                  }
               } else {
                  var10.xRot -= var7 * 1.7F;
                  var10.z -= var7 * 6.0F;
               }
            }

            if (var9.glow()) {
               float var12 = 1.0F + 0.07F * Mth.sin(var4 * 0.25F + var8);
               var10.xScale = var10.zScale = var12;
            }

            if (var11.equals("tail") || var11.equals("tail_tip")) {
               var10.yRot = var10.yRot + Mth.sin(var4 * 0.3F) * 0.45F;
            }

            if (var11.startsWith("column")) {
               var10.x = var10.x + Mth.sin(var4 * 0.12F + var9.y() * 2.0F) * 0.7F;
            }
         }
      }

      public void renderToBuffer(PoseStack var1, VertexConsumer var2, int var3, int var4, int var5) {
         for (int var6 = 0; var6 < this.parts.size(); var6++) {
            ElementalMobRenderer.Spec var7 = this.specs.get(var6);
            this.parts.get(var6).render(var1, var2, var7.glow() ? 15728880 : var3, var4, var7.color());
         }
      }
   }

   private record Spec(
      String name,
      float x,
      float y,
      float z,
      float dx,
      float dy,
      float dz,
      float rx,
      float ry,
      float rz,
      int color,
      boolean glow,
      float swingPhase,
      float swingAmp,
      float bobAmp
   ) {
      Spec(String var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
         this(var1, var2, var3, var4, var5, var6, var7, 0.0F, 0.0F, 0.0F, var8, false, Float.NaN, 0.0F, 0.0F);
      }

      ElementalMobRenderer.Spec rot(float var1, float var2, float var3) {
         return new ElementalMobRenderer.Spec(
            this.name, this.x, this.y, this.z, this.dx, this.dy, this.dz, var1, var2, var3, this.color, this.glow, this.swingPhase, this.swingAmp, this.bobAmp
         );
      }

      ElementalMobRenderer.Spec glowPart() {
         return new ElementalMobRenderer.Spec(
            this.name,
            this.x,
            this.y,
            this.z,
            this.dx,
            this.dy,
            this.dz,
            this.rx,
            this.ry,
            this.rz,
            this.color,
            true,
            this.swingPhase,
            this.swingAmp,
            this.bobAmp
         );
      }

      ElementalMobRenderer.Spec swing(float var1, float var2) {
         return new ElementalMobRenderer.Spec(
            this.name, this.x, this.y, this.z, this.dx, this.dy, this.dz, this.rx, this.ry, this.rz, this.color, this.glow, var1, var2, this.bobAmp
         );
      }

      ElementalMobRenderer.Spec bob(float var1) {
         return new ElementalMobRenderer.Spec(
            this.name,
            this.x,
            this.y,
            this.z,
            this.dx,
            this.dy,
            this.dz,
            this.rx,
            this.ry,
            this.rz,
            this.color,
            this.glow,
            this.swingPhase,
            this.swingAmp,
            var1
         );
      }
   }
}
