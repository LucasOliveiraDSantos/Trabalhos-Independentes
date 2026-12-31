package br.lucas.jadetransmutavel.client.anim;

import br.lucas.jadetransmutavel.network.JadeNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.kosmx.playerAnim.api.IPlayable;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class CinematicFx {
   private static CinematicFx.Scene current;
   private static int tick;
   private static CameraType savedCameraType;
   private static ModifierLayer<IAnimation> animLayer;
   private static final List<CinematicFx.AnimCue> firedAnims = new ArrayList<>();
   private static int holdCounter;
   private static int spaceHoldCounter;
   private static boolean escArmed;
   private static Vec3 lockPos;

   private CinematicFx() {
   }

   public static CinematicFx.Scene scene(int var0) {
      return new CinematicFx.Scene(var0);
   }

   public static boolean isPlaying() {
      return current != null;
   }

   public static float auraBoost() {
      return 1.0F;
   }

   public static void play(CinematicFx.Scene var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && !var0.camera.isEmpty()) {
         stop();
         var0.camera.sort((var0x, var1x) -> Integer.compare(var0x.tick(), var1x.tick()));
         current = var0;
         tick = 0;
         spaceHoldCounter = 0;

         while (var1.options.keyJump.consumeClick()) {
         }

         escArmed = GLFW.glfwGetKey(var1.getWindow().getWindow(), 256) != 1;
         lockPos = var0.guardianId >= 0 ? var1.player.position() : null;
         firedAnims.clear();
         savedCameraType = var1.options.getCameraType();
         var1.options.setCameraType(CameraType.THIRD_PERSON_BACK);

         try {
            animLayer = new ModifierLayer();
            PlayerAnimationAccess.getPlayerAnimLayer(var1.player).addAnimLayer(1000, animLayer);
         } catch (Throwable var3) {
            animLayer = null;
         }
      }
   }

   public static void stop() {
      if (current != null) {
         Minecraft var0 = Minecraft.getInstance();
         if (current.guardianId >= 0) {
            try {
               PacketDistributor.sendToServer(new JadeNetwork.CinematicControl(current.guardianId, 0), new CustomPacketPayload[0]);
            } catch (Throwable var3) {
            }
         }

         current = null;
         holdCounter = 0;
         spaceHoldCounter = 0;
         lockPos = null;
         if (savedCameraType != null) {
            var0.options.setCameraType(savedCameraType);
         }

         savedCameraType = null;
         if (animLayer != null && var0.player != null) {
            try {
               animLayer.setAnimation(null);
               PlayerAnimationAccess.getPlayerAnimLayer(var0.player).removeLayer(animLayer);
            } catch (Throwable var2) {
            }
         }

         animLayer = null;
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post var0) {
      if (current != null) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player != null && var1.level != null) {
            long var2 = var1.getWindow().getWindow();
            if (lockPos != null) {
               var1.player.setPos(lockPos.x, lockPos.y, lockPos.z);
               var1.player.setDeltaMovement(0.0, 0.0, 0.0);
               var1.player.fallDistance = 0.0F;
            }

            boolean var4 = GLFW.glfwGetKey(var2, 256) == 1;
            if (!var4) {
               escArmed = true;
            } else if (escArmed) {
               stop();
               return;
            }

            if (tick > 10 && GLFW.glfwGetKey(var2, 86) == 1) {
               if (current.guardianId >= 0 && ++holdCounter % 20 == 0) {
                  try {
                     PacketDistributor.sendToServer(new JadeNetwork.CinematicControl(current.guardianId, 1), new CustomPacketPayload[0]);
                  } catch (Throwable var7) {
                  }
               }
            } else {
               holdCounter = 0;
               tick++;

               while (var1.options.keyJump.consumeClick()) {
               }

               if (tick > 20 && GLFW.glfwGetKey(var2, 32) == 1) {
                  if (++spaceHoldCounter >= 24) {
                     stop();
                     return;
                  }
               } else {
                  spaceHoldCounter = 0;
               }

               for (CinematicFx.AnimCue var6 : current.anims) {
                  if (tick >= var6.tick() && !firedAnims.contains(var6)) {
                     firedAnims.add(var6);
                     fireAnimation(var1.player, var6.id());
                  }
               }

               if (current.transformMode != null) {
                  transformParticles(var1);
               }

               if (tick >= current.duration) {
                  stop();
               }
            }
         } else {
            stop();
         }
      }
   }

   private static void fireAnimation(LocalPlayer var0, ResourceLocation var1) {
      if (animLayer != null) {
         try {
            IPlayable var2 = PlayerAnimationRegistry.getAnimation(var1);
            if (var2 != null) {
               animLayer.setAnimation(var2.playAnimation());
            }
         } catch (Throwable var3) {
         }
      }
   }

   @SubscribeEvent
   public static void onMovementInput(MovementInputUpdateEvent var0) {
      if (current != null) {
         Input var1 = var0.getInput();
         var1.up = var1.down = var1.left = var1.right = false;
         var1.jumping = false;
         var1.shiftKeyDown = false;
         var1.forwardImpulse = 0.0F;
         var1.leftImpulse = 0.0F;
      }
   }

   public static boolean applyCamera(Camera var0, float var1) {
      if (current != null && !current.camera.isEmpty()) {
         float var2 = tick + var1;
         CinematicFx.CamKey var3 = current.camera.get(0);
         CinematicFx.CamKey var4 = var3;

         for (CinematicFx.CamKey var6 : current.camera) {
            if (var6.tick() <= var2) {
               var3 = var6;
            }

            if (var6.tick() >= var2) {
               var4 = var6;
               break;
            }

            var4 = var6;
         }

         float var19 = Math.max(1.0F, (float)(var4.tick() - var3.tick()));
         float var20 = AnimApi.easeInOut(Math.max(0.0F, Math.min(1.0F, (var2 - var3.tick()) / var19)));
         Vec3 var7 = var3.pos().lerp(var4.pos(), var20);
         float[] var8 = rotationOf(var3, var7);
         float[] var9 = rotationOf(var4, var7);
         float var10 = AnimApi.lerpAngle(var8[0], var9[0], var20);
         float var11 = var8[1] + (var9[1] - var8[1]) * var20;
         double var12 = 0.0;
         double var14 = 0.0;

         for (float[] var17 : current.shakes) {
            if (var2 >= var17[0] && var2 <= var17[1]) {
               float var18 = 1.0F - (var2 - var17[0]) / Math.max(1.0F, var17[1] - var17[0]);
               var12 += Math.sin(var2 * 2.7F) * var17[2] * var18;
               var14 += Math.cos(var2 * 3.4F) * var17[2] * 0.7F * var18;
            }
         }

         var7 = var7.add(var12, var14, 0.0);
         CinematicFx.CameraBridge.set(var0, var7, var10, var11);
         return true;
      } else {
         return false;
      }
   }

   private static float[] rotationOf(CinematicFx.CamKey var0, Vec3 var1) {
      if (var0.lookAt() == null) {
         return new float[]{var0.yaw(), var0.pitch()};
      } else {
         Vec3 var2 = var0.lookAt().subtract(var1);
         double var3 = Math.sqrt(var2.x * var2.x + var2.z * var2.z);
         float var5 = (float)Math.toDegrees(Math.atan2(-var2.x, var2.z));
         float var6 = (float)Math.toDegrees(Math.atan2(-var2.y, var3));
         return new float[]{var5, var6};
      }
   }

   @SubscribeEvent
   public static void onRenderGuiLayerPre(Pre var0) {
      if (current != null) {
         var0.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onRenderGuiPost(net.neoforged.neoforge.client.event.RenderGuiEvent.Post var0) {
      if (current != null) {
         Minecraft var1 = Minecraft.getInstance();
         GuiGraphics var2 = var0.getGuiGraphics();
         int var3 = var2.guiWidth();
         int var4 = var2.guiHeight();
         float var5 = Math.min(1.0F, Math.min(tick, current.duration - tick) / 10.0F);
         int var6 = current.letterbox ? (int)(var4 * 0.11F * AnimApi.easeOutCubic(var5)) : 0;
         if (var6 > 0) {
            var2.fill(0, 0, var3, var6, -16777216);
            var2.fill(0, var4 - var6, var3, var4, -16777216);
         }

         for (CinematicFx.Line var8 : current.lines) {
            if (tick >= var8.start() && tick <= var8.end()) {
               int var9 = Math.min(var8.text().length(), (tick - var8.start()) * 2);
               String var10 = var8.text().substring(0, var9);
               int var11 = Math.min(var3 - 40, 420);
               byte var12 = 44;
               int var13 = (var3 - var11) / 2;
               int var14 = var4 - var6 - var12 - 10;
               var2.fill(var13, var14, var13 + var11, var14 + var12, -1342177280);
               var2.fill(var13, var14, var13 + var11, var14 + 1, -3976961);
               if (!var8.speaker().isEmpty()) {
                  var2.drawString(var1.font, var8.speaker(), var13 + 8, var14 + 6, -3976961, true);
               }

               var2.drawString(var1.font, var10, var13 + 8, var14 + 20, -1, true);
            }
         }

         if (tick > 20) {
            String var15 = "segurar ESPAÇO/Esc pular • segurar V trava";
            var2.drawString(var1.font, var15, var3 - var1.font.width(var15) - 8, var6 + 6, -1711276033, true);
         }

         if (current.title != null && tick >= current.titleStart && tick <= current.titleEnd) {
            float var16 = Math.min(1.0F, Math.min(tick - current.titleStart, current.titleEnd - tick) / 12.0F);
            int var18 = (int)(255.0F * Math.max(0.0F, var16));
            PoseStack var20 = var2.pose();
            var20.pushPose();
            var20.translate(var3 / 2.0F, var4 * 0.3F, 0.0F);
            var20.scale(2.2F, 2.2F, 1.0F);
            var2.drawCenteredString(var1.font, current.title, 0, 0, var18 << 24 | 15259903);
            var20.popPose();
            var2.fill(var3 / 2 - 70, (int)(var4 * 0.3F) + 22, var3 / 2 + 70, (int)(var4 * 0.3F) + 23, var18 << 24 | 12800255);
         }

         if (current.transformMode != null) {
            drawTransformCards(var1, var2, var3, var4, var6);
         }

         float var17 = 0.0F;
         if (tick < current.fadeIn) {
            var17 = 1.0F - (float)tick / Math.max(1, current.fadeIn);
         }

         int var19 = current.duration - tick;
         if (var19 < current.fadeOut) {
            var17 = Math.max(var17, 1.0F - (float)var19 / Math.max(1, current.fadeOut));
         }

         if (var17 > 0.0F) {
            var2.fill(0, 0, var3, var4, (int)(var17 * 255.0F) << 24);
         }
      }
   }

   private static void octahedron(PoseStack var0, VertexConsumer var1, float var2, int var3, int var4, int var5, int var6) {
      Matrix4f var7 = var0.last().pose();
      float[][] var8 = new float[][]{
         {0.0F, var2 * 1.35F, 0.0F}, {0.0F, -var2 * 1.35F, 0.0F}, {var2, 0.0F, 0.0F}, {-var2, 0.0F, 0.0F}, {0.0F, 0.0F, var2}, {0.0F, 0.0F, -var2}
      };
      int[][] var9 = new int[][]{{0, 2, 4}, {0, 4, 3}, {0, 3, 5}, {0, 5, 2}, {1, 4, 2}, {1, 3, 4}, {1, 5, 3}, {1, 2, 5}};

      for (int[] var13 : var9) {
         float var14 = 0.72F + 0.28F * Math.abs(var13[1] - 2) / 2.0F;

         for (int var18 : var13) {
            var1.addVertex(var7, var8[var18][0], var8[var18][1], var8[var18][2])
               .setColor((int)(var3 * var14), (int)(var4 * var14), (int)(var5 * var14), var6)
               .setUv(0.5F, 0.5F)
               .setOverlay(OverlayTexture.NO_OVERLAY)
               .setLight(15728880)
               .setNormal(0.0F, 1.0F, 0.0F);
         }
      }
   }

   private static void drawTransformCards(Minecraft var0, GuiGraphics var1, int var2, int var3, int var4) {
      boolean var5 = "dragon".equals(current.transformMode);
      var1.pose().pushPose();
      var1.pose().translate(0.0F, 0.0F, 400.0F);
      int var6 = var5 ? -16051 : -36955;
      int var7 = var5 ? -432402924 : -433189342;
      float var8 = AnimApi.easeOutCubic(Math.min(1.0F, tick / 12.0F));
      float var9 = Math.max(0.0F, Math.min(1.0F, (current.duration - tick) / 10.0F));
      float var10 = Math.min(var8, var9);
      if (var10 <= 0.02F) {
         var1.pose().popPose();
      } else {
         for (int var11 = 0; var11 < 26; var11++) {
            float var12 = 0.55F + var11 % 5 * 0.16F;
            float var13 = (var11 * 97.3F + (float)Math.sin(tick * 0.05F + var11) * 14.0F) % Math.max(1, var2);
            float var14 = (var11 * 61.7F + tick * var12) % Math.max(1, var3);
            PoseStack var15 = var1.pose();
            var15.pushPose();
            var15.translate(var13, var14, 0.0F);
            var15.mulPose(Axis.ZP.rotationDegrees(tick * (1.5F + var11 % 4) + var11 * 37.0F));
            int var16 = (int)(170.0F * var10);
            var1.fill(-4, -2, 4, 2, var16 << 24 | (var5 ? 16742972 : 16748472));
            var1.fill(-2, -3, 2, 3, var16 << 24 | (var5 ? 16761165 : 16761561));
            var15.popPose();
         }

         int var25 = (int)((1.0F - var10) * -160.0F);
         int var26 = 14 + var25;
         int var27 = var4 + 12;
         short var28 = 196;
         byte var29 = 64;
         var1.fill(var26, var27, var26 + var28, var27 + var29, var7);
         var1.fill(var26, var27, var26 + var28, var27 + 2, var6);
         var1.fill(var26, var27 + var29 - 2, var26 + var28, var27 + var29, var6);
         var1.fill(var26 + 6, var27 + 6, var26 + 58, var27 + 58, -15464417);

         try {
            ResourceLocation var30 = var0.player.getSkin().texture();
            var1.blit(var30, var26 + 8, var27 + 8, 48, 48, 8.0F, 8.0F, 8, 8, 64, 64);
            var1.blit(var30, var26 + 8, var27 + 8, 48, 48, 40.0F, 8.0F, 8, 8, 64, 64);
         } catch (Throwable var24) {
         }

         var1.fill(var26 + 6, var27 + 6, var26 + 58, var27 + 8, var6);
         String var31 = ".".repeat(1 + tick / 8 % 3);
         PoseStack var17 = var1.pose();
         var17.pushPose();
         var17.translate(var26 + 68, var27 + 16, 0.0F);
         var17.scale(1.45F, 1.45F, 1.0F);
         var1.drawString(var0.font, "Eu ativo" + var31, 0, 0, -1, true);
         var17.popPose();
         var1.drawString(var0.font, var5 ? "membrana dracônica" : "membrana de rosas", var26 + 68, var27 + 42, var6, true);
         short var18 = 228;
         byte var19 = 58;
         int var20 = var2 - var18 - 14 + (int)((1.0F - var10) * 160.0F);
         int var21 = var3 - var4 - var19 - 12;
         var1.fill(var20, var21, var20 + var18, var21 + var19, var7);
         var1.fill(var20, var21, var20 + var18, var21 + 2, var6);
         var1.fill(var20, var21 + var19 - 2, var20 + var18, var21 + var19, var6);
         var17 = var1.pose();
         var17.pushPose();
         var17.translate(var20 + var18 - 10, var21 + 9, 0.0F);
         var17.scale(1.35F, 1.35F, 1.0F);
         String var22 = var5 ? "O caminho do dragão" : "O caminho das rosas";
         var1.drawString(var0.font, var22, -var0.font.width(var22), 0, -1, true);
         var17.popPose();
         String var23 = var5 ? "Armadura dracônica" : "Armadura básica";
         var1.drawString(var0.font, var23, var20 + var18 - 10 - var0.font.width(var23), var21 + 36, var6, true);
         var1.pose().popPose();
      }
   }

   public static void playArmorTransform(LocalPlayer var0, String var1) {
      Vec3 var2 = var0.position();
      double var3 = Math.toRadians(var0.getYRot());
      Vec3 var5 = new Vec3(-Math.sin(var3), 0.0, Math.cos(var3));
      Vec3 var6 = new Vec3(var5.z, 0.0, -var5.x);
      Vec3 var7 = var2.add(0.0, 1.15, 0.0);
      CinematicFx.Scene var8 = scene(78).fade(6, 10).membraneTransform(var1);
      var8.camera(0, var2.add(var5.scale(3.4)).add(var6.scale(1.4)).add(0.0, 1.5, 0.0), var7);
      var8.camera(34, var2.add(var5.scale(2.6)).add(var6.scale(-1.9)).add(0.0, 1.25, 0.0), var7);
      var8.camera(58, var2.add(var5.scale(3.8)).add(var6.scale(-0.8)).add(0.0, 1.7, 0.0), var7);
      var8.camera(78, var2.add(var5.scale(4.4)).add(0.0, 1.9, 0.0), var7);
      play(var8);
   }

   private static void transformParticles(Minecraft var0) {
      RandomSource var1 = var0.player.getRandom();
      Vec3 var2 = var0.player.position();
      boolean var3 = "dragon".equals(current.transformMode);

      for (int var4 = 0; var4 < 6; var4++) {
         double var5 = var1.nextDouble() * Math.PI * 2.0;
         double var7 = 0.55 + var1.nextDouble() * 0.35;
         var0.level
            .addParticle(
               new DustParticleOptions(var3 ? new Vector3f(1.0F, 0.25F, 0.35F) : new Vector3f(1.0F, 0.35F, 0.65F), 1.3F),
               var2.x + Math.cos(var5) * var7,
               var2.y + var1.nextDouble() * 2.0,
               var2.z + Math.sin(var5) * var7,
               0.0,
               0.045,
               0.0
            );
      }

      if (tick % 4 == 0) {
         var0.level
            .addParticle(
               ParticleTypes.CHERRY_LEAVES,
               var2.x + (var1.nextDouble() - 0.5),
               var2.y + 0.4 + var1.nextDouble() * 1.6,
               var2.z + (var1.nextDouble() - 0.5),
               0.0,
               0.03,
               0.0
            );
      }
   }

   private static void renderMembrane(RenderLevelStageEvent var0) {
      try {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player == null) {
            return;
         }

         float var2 = tick + var0.getPartialTick().getGameTimeDeltaPartialTick(false);
         boolean var3 = "dragon".equals(current.transformMode);
         Vec3 var4 = var1.player.position();
         Vec3 var5 = var0.getCamera().getPosition();
         PoseStack var6 = var0.getPoseStack();
         var6.pushPose();
         var6.translate(var4.x - var5.x, var4.y - var5.y, var4.z - var5.z);
         BufferSource var7 = var1.renderBuffers().bufferSource();
         VertexConsumer var8 = var7.getBuffer(RenderType.entityTranslucentCull(ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png")));
         float var9 = AnimApi.easeOutCubic(Math.max(0.0F, Math.min(1.0F, var2 / 30.0F)));
         float var10 = Math.max(0.0F, Math.min(1.0F, (var2 - 52.0F) / 22.0F));
         int var11 = (int)(185.0F * (1.0F - var10));
         if (var11 > 4) {
            int var12 = var3 ? 150 : 190;
            int var13 = var3 ? 30 : 45;
            int var14 = var3 ? 55 : 110;
            byte var15 = 9;

            for (int var16 = 0; var16 < var15; var16++) {
               float var17 = (float)var16 / (var15 - 1);
               if (var17 > var9) {
                  break;
               }

               float var18 = 0.12F + var17 * 1.85F;
               float var19 = 1.0F + 0.13F * (float)Math.sin(var2 * 0.45F + var17 * 7.0F);
               float var20 = (0.52F - 0.14F * Math.abs(var17 - 0.45F)) * var19;
               var6.pushPose();
               var6.translate(0.0F, var18, 0.0F);
               var6.mulPose(Axis.YP.rotation(var2 * 0.05F + var17 * 2.4F));
               octahedron(var6, var8, var20, var12, var13, var14, var11);
               var6.popPose();
            }

            var6.pushPose();
            var6.translate(0.0F, 1.25F, 0.0F);
            var6.mulPose(Axis.YP.rotation(var2 * 0.09F));
            octahedron(var6, var8, 0.3F * var9, 255, var3 ? 90 : 140, var3 ? 90 : 190, (int)(230.0F * (1.0F - var10)));
            var6.popPose();
         }

         var7.endBatch();
         var6.popPose();
      } catch (Throwable var21) {
      }
   }

   public static void playGuardianSpawn(Vec3 var0, int var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null && !isPlaying()) {
         Vec3 var3 = var2.player.position();
         Vec3 var4 = var0.subtract(var3);
         double var5 = Math.max(1.0, Math.sqrt(var4.x * var4.x + var4.z * var4.z));
         Vec3 var7 = new Vec3(var4.x / var5, 0.0, var4.z / var5);
         Vec3 var8 = new Vec3(var7.z, 0.0, -var7.x);
         Vec3 var9 = var0.add(0.0, 6.8, 0.0);
         CinematicFx.Scene var10 = scene(190).fade(8, 14).guardian(var1).shake(10, 70, 0.05F).shake(95, 120, 0.07F).title(122, 182, "ESPÍRITO DA FLORESTA");
         var10.camera(0, var0.add(var7.scale(-17.0)).add(var8.scale(5.5)).add(0.0, 2.0, 0.0), var0.add(0.0, 1.2, 0.0));
         var10.camera(55, var0.add(var7.scale(-13.0)).add(var8.scale(-7.0)).add(0.0, 3.2, 0.0), var0.add(0.0, 2.6, 0.0));
         var10.camera(115, var0.add(var8.scale(14.0)).add(var7.scale(-6.0)).add(0.0, 7.5, 0.0), var9);
         var10.camera(190, var0.add(var7.scale(-20.0)).add(var8.scale(-8.0)).add(0.0, 8.0, 0.0), var9);
         var10.dialogue(18, 82, "???", "As raízes... elas estão acordando.");
         var10.dialogue(128, 184, "Membrana", "O Espírito da Floresta emergiu. Segura firme.");
         play(var10);
      }
   }

   public record AnimCue(int tick, ResourceLocation id) {
   }

   public record CamKey(int tick, Vec3 pos, Vec3 lookAt, float yaw, float pitch) {
   }

   public interface CameraBridge {
      static void set(Camera var0, Vec3 var1, float var2, float var3) {
         ((CinematicFx.CameraBridge.Accessor)var0).jadetransmutavel$set(var1, var2, var3);
      }

      public interface Accessor {
         void jadetransmutavel$set(Vec3 var1, float var2, float var3);
      }
   }

   public record Line(int start, int end, String speaker, String text) {
   }

   public static final class Scene {
      final int duration;
      final List<CinematicFx.CamKey> camera = new ArrayList<>();
      final List<CinematicFx.Line> lines = new ArrayList<>();
      final List<CinematicFx.AnimCue> anims = new ArrayList<>();
      int fadeIn = 10;
      int fadeOut = 10;
      boolean letterbox = true;
      String transformMode;
      final List<float[]> shakes = new ArrayList<>();
      String title;
      int titleStart;
      int titleEnd;
      int guardianId = -1;

      private Scene(int var1) {
         this.duration = var1;
      }

      public CinematicFx.Scene camera(int var1, Vec3 var2, Vec3 var3) {
         this.camera.add(new CinematicFx.CamKey(var1, var2, var3, 0.0F, 0.0F));
         return this;
      }

      public CinematicFx.Scene camera(int var1, Vec3 var2, float var3, float var4) {
         this.camera.add(new CinematicFx.CamKey(var1, var2, null, var3, var4));
         return this;
      }

      public CinematicFx.Scene dialogue(int var1, int var2, String var3, String var4) {
         this.lines.add(new CinematicFx.Line(var1, var2, var3, var4));
         return this;
      }

      public CinematicFx.Scene animation(String var1, int var2) {
         this.anims.add(new CinematicFx.AnimCue(var2, ResourceLocation.fromNamespaceAndPath("jadetransmutavel", var1)));
         return this;
      }

      public CinematicFx.Scene membraneTransform(String var1) {
         this.transformMode = var1;
         return this;
      }

      public CinematicFx.Scene shake(int var1, int var2, float var3) {
         this.shakes.add(new float[]{var1, var2, var3});
         return this;
      }

      public CinematicFx.Scene title(int var1, int var2, String var3) {
         this.titleStart = var1;
         this.titleEnd = var2;
         this.title = var3;
         return this;
      }

      public CinematicFx.Scene fade(int var1, int var2) {
         this.fadeIn = var1;
         this.fadeOut = var2;
         return this;
      }

      public CinematicFx.Scene letterbox(boolean var1) {
         this.letterbox = var1;
         return this;
      }

      public CinematicFx.Scene guardian(int var1) {
         this.guardianId = var1;
         return this;
      }
   }
}
