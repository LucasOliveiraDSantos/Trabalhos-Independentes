package br.lucas.jadetransmutavel.client.anim;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import org.joml.Vector3f;

@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class MovementFx {
   private static final Map<UUID, float[]> BLEND = new HashMap<>();
   private static final Map<UUID, Float> BLOCK_BLEND = new HashMap<>();
   private static long slideUntil = 0L;
   private static long slideCooldown = 0L;
   private static long landUntil = 0L;
   private static double lastFallSpeed = 0.0;

   private MovementFx() {
   }

   public static float slideProgress() {
      long var0 = System.currentTimeMillis() - (slideUntil - 950L);
      return Math.min(1.0F, (float)var0 / 950.0F);
   }

   public static boolean isSliding() {
      return System.currentTimeMillis() < slideUntil;
   }

   @SubscribeEvent
   public static void onClientTick(Post var0) {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null) {
         long var3 = System.currentTimeMillis();

         try {
            ItemStack var5 = var2.getMainHandItem();
            if (var5.getItem() instanceof TransmutableItem && "spear".equals(TransmutableItem.getForm(var5))) {
               RandomSource var6 = var2.level().random;

               for (int var7 = 0; var7 < 6; var7++) {
                  double var8 = var6.nextDouble() * Math.PI * 2.0;
                  double var10 = 0.25 + var6.nextDouble() * 0.35;
                  double var12 = var2.getX() + Math.cos(var8) * var10;
                  double var14 = var2.getZ() + Math.sin(var8) * var10;
                  double var16 = var2.getY() + var6.nextDouble() * 2.2;
                  var2.level()
                     .addParticle(
                        new DustParticleOptions(new Vector3f(0.62F, 0.15F, 0.95F), 1.6F), var12, var16, var14, 0.0, 0.12 + var6.nextDouble() * 0.1, 0.0
                     );
               }
            }
         } catch (Throwable var18) {
         }

         double var19 = var2.getDeltaMovement().y;
         if (var2.onGround() && lastFallSpeed < -0.55) {
            landUntil = var3 + 420L;
         }

         lastFallSpeed = var19;
         if (var2.isSprinting() && var2.isCrouching() && var2.onGround() && var3 > slideCooldown && !isSliding()) {
            slideUntil = var3 + 950L;
            slideCooldown = var3 + 1400L;
            Vec3 var20 = var2.getLookAngle();
            var2.setDeltaMovement(var20.x * 1.65, var2.getDeltaMovement().y, var20.z * 1.65);
         }

         if (isSliding()) {
            Vec3 var21 = var2.getDeltaMovement();
            var2.setDeltaMovement(var21.x * 0.985, var21.y, var21.z * 0.985);
            if (var2.tickCount % 2 == 0) {
               AnimApi.trail(var2, ParticleTypes.CHERRY_LEAVES, 3);
               AnimApi.ring(var2, ParticleTypes.CLOUD, 0.7, 10);
            }
         }
      }
   }

   public static void applyPose(PlayerModel<?> var0, Player var1, float var2) {
      double var3 = var1.getDeltaMovement().length();
      boolean var6 = var1.getAbilities().flying;
      boolean var7 = var1.isSwimming() || var1.isInWater();
      boolean var8 = var1.onClimbable();
      boolean var9 = !var1.onGround() && var1.getDeltaMovement().y < -0.55 && !var6;
      boolean var10 = isSliding() && var1 == Minecraft.getInstance().player;
      float[] var11 = new float[8];
      if (System.currentTimeMillis() < landUntil && var1.onGround()) {
         var11 = new float[]{0.55F, -0.35F, 0.9F, 0.9F, 0.5F, -0.5F, -0.8F, 0.6F};
      } else if (var10) {
         float var12 = slideProgress();
         float[] var13 = new float[]{0.35F, -0.2F, 0.4F, -0.4F, 0.2F, -0.2F, -0.7F, 0.5F};
         float[] var14 = new float[]{-0.7F, 0.45F, 1.55F, -1.6F, 0.7F, -0.65F, -0.9F, -0.25F};
         float[] var15 = new float[]{0.15F, -0.1F, -0.3F, 0.3F, 0.15F, -0.15F, 0.4F, -0.4F};
         var11 = new float[8];

         for (int var16 = 0; var16 < 8; var16++) {
            var11[var16] = var12 < 0.25F
               ? var13[var16] + (var14[var16] - var13[var16]) * (var12 / 0.25F)
               : (var12 > 0.8F ? var14[var16] + (var15[var16] - var14[var16]) * ((var12 - 0.8F) / 0.2F) : var14[var16]);
         }
      } else if (var6) {
         var11 = var3 > 0.04
            ? new float[]{-0.1F, 0.06F, 0.17F, 0.17F, 0.1F, -0.1F, 0.26F, 0.26F}
            : new float[]{0.06F, -0.04F, 0.05F, 0.05F, 0.12F, -0.12F, 0.03F, 0.03F};
         if (var1.tickCount % 2 == 0 && var2 % 1.0F < 0.2F) {
            AnimApi.trail(var1, ParticleTypes.CHERRY_LEAVES, 4);
            AnimApi.trail(var1, ParticleTypes.END_ROD, 2);
         }
      } else if (var7) {
         float var30 = (float)Math.sin(var2 * 0.3F);
         var11 = new float[]{1.15F, -0.85F, -1.6F + var30 * 1.5F, -1.6F - var30 * 1.5F, 0.0F, 0.0F, var30 * 0.45F, -var30 * 0.45F};
         if (var1.tickCount % 3 == 0 && var2 % 1.0F < 0.2F) {
            AnimApi.trail(var1, ParticleTypes.BUBBLE, 3);
         }
      } else if (var8) {
         float var31 = (float)Math.sin(var2 * 0.48F);
         var11 = new float[]{0.14F, -0.1F, -2.35F + var31 * 0.55F, -2.35F - var31 * 0.55F, 0.18F, -0.18F, var31 * 0.75F, -var31 * 0.75F};
      } else if (var9) {
         float var32 = (float)Math.sin(var2 * 0.55F) * 0.45F;
         var11 = new float[]{-0.12F, 0.18F, -0.4F, -0.4F, 1.55F + var32, -1.55F - var32, 0.45F, -0.35F};
         AnimApi.spiral(var1, ParticleTypes.CHERRY_LEAVES, var1.tickCount % 20 / 20.0F, 0.7, 1.6, 2);
      } else if (var1.isSprinting() && var3 > 0.12) {
         float var33 = (float)Math.sin(var2 * 0.85F);
         var11 = new float[]{-0.08F, 0.05F, -0.55F + var33 * 0.5F, -0.55F - var33 * 0.5F, 0.22F, -0.22F, -var33 * 0.2F, var33 * 0.2F};
         if (var1.tickCount % 2 == 0 && var2 % 1.0F < 0.2F) {
            AnimApi.trail(var1, ParticleTypes.CHERRY_LEAVES, 3);
         }
      } else if (var1.isCrouching()) {
         var11 = new float[]{0.34F, -0.2F, -0.35F, -0.35F, 0.15F, -0.15F, 0.1F, -0.1F};
      }

      float[] var34 = BLEND.computeIfAbsent(var1.getUUID(), var0x -> new float[8]);

      for (int var35 = 0; var35 < 8; var35++) {
         var34[var35] += (var11[var35] - var34[var35]) * 0.45F;
      }

      if (!var10 && (!var6 || !(var3 > 0.04))) {
         var0.body.xRot = var0.body.xRot - var34[0];
         var0.head.xRot = var0.head.xRot - var34[1];
         var0.rightArm.xRot = var0.rightArm.xRot + var34[2];
         var0.leftArm.xRot = var0.leftArm.xRot + var34[3];
         var0.rightArm.zRot = var0.rightArm.zRot + var34[4];
         var0.leftArm.zRot = var0.leftArm.zRot + var34[5];
         var0.rightLeg.xRot = var0.rightLeg.xRot + var34[6];
         var0.leftLeg.xRot = var0.leftLeg.xRot + var34[7];
         if (var1.isSprinting() && var3 > 0.12 && !var6) {
            float var36 = (float)Math.sin(var2 * 0.85F) * 0.38F;
            var0.body.yRot += var36;
            var0.rightArm.yRot += var36;
            var0.leftArm.yRot += var36;
         }
      } else {
         var0.body.xRot = -var34[0];
         var0.head.xRot = -var34[1];
         var0.rightArm.xRot = var34[2];
         var0.leftArm.xRot = var34[3];
         var0.rightArm.zRot = var34[4];
         var0.leftArm.zRot = var34[5];
         var0.rightLeg.xRot = var34[6];
         var0.leftLeg.xRot = var34[7];
      }

      if (System.currentTimeMillis() < landUntil && var1.onGround()) {
         float[] var10000 = new float[]{0.55F, -0.35F, 0.9F, 0.9F, 0.5F, -0.5F, -0.8F, 0.6F};
      } else if (var10) {
         var0.body.y += 2.2F;
         var0.head.y += 2.2F;
         var0.rightArm.y += 2.2F;
         var0.leftArm.y += 2.2F;
         var0.rightLeg.y += 2.2F;
         var0.leftLeg.y += 2.2F;
      }

      boolean var37 = false;
      boolean var38 = true;

      try {
         if (var1.isUsingItem()) {
            ItemStack var39 = var1.getUseItem();
            var37 = var39.getItem() instanceof TransmutableItem && "shield".equals(TransmutableItem.getForm(var39));
            var38 = var1.getUsedItemHand() == InteractionHand.MAIN_HAND;
         }
      } catch (Throwable var29) {
      }

      float var40 = BLOCK_BLEND.getOrDefault(var1.getUUID(), 0.0F);
      var40 += ((var37 ? 1.0F : 0.0F) - var40) * (var37 ? 0.3F : 0.16F);
      if (var40 < 0.003F) {
         var40 = 0.0F;
      }

      BLOCK_BLEND.put(var1.getUUID(), var40);
      if (var40 > 0.0F) {
         float var42 = var40 * var40 * (3.0F - 2.0F * var40);
         float var17 = (float)Math.sin(var2 * 0.14F) * 0.035F * var42;
         float var18 = 0.0F;
         if (var37 && var1.hurtTime > 0) {
            var18 = (float)Math.sin((10.0F - var1.hurtTime) / 10.0F * Math.PI) * var42;
         }

         ModelPart var19 = var38 ? var0.rightArm : var0.leftArm;
         ModelPart var20 = var38 ? var0.leftArm : var0.rightArm;
         float var21 = var38 ? 1.0F : -1.0F;
         var19.xRot = var19.xRot + (-1.32F + var17 + var18 * 0.38F - var19.xRot) * var42;
         var19.yRot = var19.yRot + (-0.55F * var21 - var19.yRot) * var42;
         var19.zRot = var19.zRot + (-0.3F * var21 - var19.zRot) * var42;
         var20.xRot = var20.xRot + (0.48F + var17 - var20.xRot) * var42 * 0.8F;
         var20.zRot = var20.zRot + (-0.42F * var21 - var20.zRot) * var42 * 0.8F;
         var0.body.xRot -= 0.2F * var42;
         var0.body.xRot += var18 * 0.28F;
         var0.body.yRot += 0.38F * var21 * var42;
         var0.head.yRot -= 0.3F * var21 * var42;
         var0.head.xRot += (0.1F + var17) * var42;
         var0.rightLeg.xRot += 0.34F * var42;
         var0.leftLeg.xRot -= 0.3F * var42;
         float var22 = (0.7F + var18 * 0.5F) * var42;
         var0.body.y += var22;
         var0.head.y += var22;
         var0.rightArm.y += var22;
         var0.leftArm.y += var22;
      }

      var0.jacket.copyFrom(var0.body);
      var0.rightSleeve.copyFrom(var0.rightArm);
      var0.leftSleeve.copyFrom(var0.leftArm);
      var0.rightPants.copyFrom(var0.rightLeg);
      var0.leftPants.copyFrom(var0.leftLeg);
      var0.hat.copyFrom(var0.head);
      float var43 = var1.getAttackAnim(0.0F);
      if (var43 > 0.01F && var43 < 0.99F) {
         float var44 = (float)Math.sin(var43 * Math.PI);
         ItemStack var45 = var1.getMainHandItem();
         boolean var46 = var45.is((Item)JadeTransmutavel.TRANSMUTABLE_HEART.get());
         String var47 = var46 ? TransmutableItem.getForm(var45) : "";
         float var48 = var47.equals("scythe") ? 1.4F : (var47.equals("axe") ? 0.9F : 0.65F);
         if (var46 && var47.equals("sword") && var1 == Minecraft.getInstance().player && SwordCombo.step() > 0) {
            int var50 = SwordCombo.step();
            float var24 = var43 < 0.3F ? var43 / 0.3F : 1.0F;
            float var25 = var43 < 0.3F ? 0.0F : (var43 - 0.3F) / 0.7F;
            float var26 = (float)Math.sin(Math.min(1.0F, var24) * Math.PI * 0.5) * 1.15F * (1.0F - var25 * 0.85F);
            float var27 = var50 == 2 ? -1.0F : 1.0F;
            if (var50 == 3) {
               var0.rightArm.xRot += -1.57F * var25 + 0.55F * (1.0F - var25);
               var0.rightArm.yRot += 0.25F * (1.0F - var25);
               var0.body.xRot -= 0.38F * var25;
               var0.head.xRot += 0.18F * var25;
               var0.body.yRot -= 0.3F * var25;
               var0.leftArm.xRot += 0.85F * var25;
               var0.rightLeg.xRot -= 0.55F * var25;
               var0.leftLeg.xRot += 0.45F * var25;
            } else {
               float var28 = -2.45F * var24 + 3.1F * var25;
               var0.rightArm.xRot += var28;
               var0.rightArm.zRot += var27 * (0.85F * var24 - 1.15F * var25);
               var0.rightArm.yRot += var27 * (0.7F * var24 - 0.9F * var25);
               var0.body.yRot += var27 * (0.55F * var24 - 0.85F * var25);
               var0.head.yRot += var27 * (0.35F * var24 - 0.5F * var25);
               var0.leftArm.xRot += -0.45F * var24 + 0.75F * var25;
               var0.leftArm.zRot += -var27 * 0.4F * var25;
               var0.rightLeg.yRot += var27 * 0.3F * var25;
               var0.leftLeg.yRot += var27 * 0.3F * var25;
               var0.body.xRot -= 0.16F * var25;
            }

            var0.rightSleeve.copyFrom(var0.rightArm);
            var0.rightSleeve.xRot -= var26;
            var0.leftSleeve.copyFrom(var0.leftArm);
            var0.jacket.copyFrom(var0.body);
            var0.hat.copyFrom(var0.head);
            var0.rightPants.copyFrom(var0.rightLeg);
            var0.leftPants.copyFrom(var0.leftLeg);
         } else if (var46) {
            var0.body.yRot += var44 * var48;
            var0.head.yRot += var44 * var48;
            var0.rightArm.yRot += var44 * var48;
            var0.leftArm.yRot += var44 * var48;
            var0.rightLeg.yRot += var44 * 0.4F;
            var0.leftLeg.yRot += var44 * 0.4F;
            var0.rightArm.xRot -= var44 * 2.8F;
            var0.rightArm.zRot += var44 * 0.6F;
            var0.leftArm.xRot += var44 * 0.7F;
         } else {
            boolean var49 = var1.tickCount / 10 % 2 == 0;
            if (var49) {
               var0.rightArm.xRot -= var44 * 2.6F;
               var0.body.yRot += var44 * 0.45F;
               var0.head.yRot += var44 * 0.45F;
               var0.rightArm.yRot += var44 * 0.45F;
               var0.leftArm.yRot += var44 * 0.45F;
               var0.leftArm.xRot -= 0.5F;
            } else {
               var0.leftArm.xRot -= var44 * 2.6F;
               var0.body.yRot -= var44 * 0.45F;
               var0.head.yRot -= var44 * 0.45F;
               var0.rightArm.yRot -= var44 * 0.45F;
               var0.leftArm.yRot -= var44 * 0.45F;
               var0.rightArm.xRot -= 0.5F;
            }
         }

         var0.rightSleeve.copyFrom(var0.rightArm);
         var0.leftSleeve.copyFrom(var0.leftArm);
         var0.jacket.copyFrom(var0.body);
         var0.hat.copyFrom(var0.head);
      }

      if (!var1.onGround() && var1.getDeltaMovement().y > 0.25 && var1.tickCount % 2 == 0 && var2 % 1.0F < 0.2F) {
         AnimApi.trail(var1, ParticleTypes.SPLASH, 3);
      }
   }
}
