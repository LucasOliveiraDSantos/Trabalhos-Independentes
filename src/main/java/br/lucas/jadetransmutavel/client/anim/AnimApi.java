package br.lucas.jadetransmutavel.client.anim;

import br.lucas.jadetransmutavel.client.JadeQuality;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class AnimApi {
   private AnimApi() {
   }

   public static float easeOutCubic(float var0) {
      float var1 = 1.0F - var0;
      return 1.0F - var1 * var1 * var1;
   }

   public static float easeInOut(float var0) {
      return var0 < 0.5F ? 2.0F * var0 * var0 : 1.0F - (float)Math.pow(-2.0F * var0 + 2.0F, 2.0) / 2.0F;
   }

   public static float lerpAngle(float var0, float var1, float var2) {
      float var3 = (var1 - var0) % 360.0F;
      if (var3 > 180.0F) {
         var3 -= 360.0F;
      }

      if (var3 < -180.0F) {
         var3 += 360.0F;
      }

      return var0 + var3 * var2;
   }

   public static double catmull(double var0, double var2, double var4, double var6, double var8) {
      double var10 = var8 * var8;
      double var12 = var10 * var8;
      return 0.5
         * (2.0 * var2 + (-var0 + var4) * var8 + (2.0 * var0 - 5.0 * var2 + 4.0 * var4 - var6) * var10 + (-var0 + 3.0 * var2 - 3.0 * var4 + var6) * var12);
   }

   public static float overshoot(float var0) {
      float var1 = var0 - 1.0F;
      return 1.0F + 2.2F * var1 * var1 * var1 + 1.2F * var1 * var1;
   }

   public static void arc(Player var0, ParticleOptions var1, double var2, double var4, double var6, double var8, int var10) {
      var10 = JadeQuality.scale(var10);
      Level var11 = var0.level();

      for (int var12 = 0; var12 < var10; var12++) {
         double var13 = var6 + var8 * var12 / Math.max(1, var10 - 1);
         double var15 = var0.getX() + Math.cos(var13) * var2;
         double var17 = var0.getZ() + Math.sin(var13) * var2;
         var11.addParticle(var1, var15, var0.getY() + var4, var17, 0.0, 0.01, 0.0);
      }
   }

   public static void spiral(Player var0, ParticleOptions var1, float var2, double var3, double var5, int var7) {
      var7 = JadeQuality.scale(var7);
      Level var8 = var0.level();

      for (int var9 = 0; var9 < var7; var9++) {
         double var10 = var2 * Math.PI * 10.0 + var9 * Math.PI * 2.0 / var7;
         double var12 = var0.getX() + Math.cos(var10) * var3;
         double var14 = var0.getZ() + Math.sin(var10) * var3;
         double var16 = var0.getY() + var2 * var5 + var9 * 0.06;
         var8.addParticle(var1, var12, var16, var14, 0.0, 0.03, 0.0);
      }
   }

   public static void trail(Player var0, ParticleOptions var1, int var2) {
      var2 = JadeQuality.scale(var2);
      Level var3 = var0.level();
      Vec3 var4 = var0.getDeltaMovement();

      for (int var5 = 0; var5 < var2; var5++) {
         double var6 = var5 * 0.22;
         var3.addParticle(
            var1, var0.getX() - var4.x * var6 * 4.0, var0.getY() + 0.4 + var5 * 0.18, var0.getZ() - var4.z * var6 * 4.0, -var4.x * 0.05, 0.01, -var4.z * 0.05
         );
      }
   }

   public static void ring(Player var0, ParticleOptions var1, double var2, int var4) {
      var4 = JadeQuality.scale(var4);
      Level var5 = var0.level();

      for (int var6 = 0; var6 < var4; var6++) {
         double var7 = var6 * Math.PI * 2.0 / var4;
         var5.addParticle(var1, var0.getX() + Math.cos(var7) * var2, var0.getY() + 0.15, var0.getZ() + Math.sin(var7) * var2, 0.0, 0.02, 0.0);
      }
   }
}
