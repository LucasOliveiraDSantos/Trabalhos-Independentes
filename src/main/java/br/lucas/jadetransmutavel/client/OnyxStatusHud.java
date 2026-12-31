package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.client.anim.CinematicFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent.Post;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class OnyxStatusHud {
   private static final ResourceLocation PARCHMENT = ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "textures/gui/life_hud_parchment.png");
   private static final int ACCENT = -4684242;
   private static final int INK = -11913952;
   private static final int SOFT = -8757438;
   private static float lastHealth = -1.0F;
   private static float displayHealth = -1.0F;
   private static float ghostHealth = -1.0F;
   private static int damageFlashUntil = -1;
   private static int healFlashUntil = -1;

   private OnyxStatusHud() {
   }

   private static void diamond(GuiGraphics var0, int var1, int var2, int var3, int var4) {
      for (int var5 = -var3; var5 <= var3; var5++) {
         int var6 = var3 - Math.abs(var5);
         var0.fill(var1 - var6, var2 + var5, var1 + var6 + 1, var2 + var5 + 1, var4);
      }
   }

   private static void diamondFrame(GuiGraphics var0, int var1, int var2, int var3, int var4, int var5) {
      diamond(var0, var1, var2, var3, var4);
      diamond(var0, var1, var2, Math.max(0, var3 - 2), var5);
   }

   private static void frame(GuiGraphics var0, int var1, int var2, int var3, int var4, int var5) {
      var0.fill(var1, var2, var1 + var3, var2 + 1, var5);
      var0.fill(var1, var2 + var4 - 1, var1 + var3, var2 + var4, var5);
      var0.fill(var1, var2, var1 + 1, var2 + var4, var5);
      var0.fill(var1 + var3 - 1, var2, var1 + var3, var2 + var4, var5);
   }

   private static void inkBar(GuiGraphics var0, int var1, int var2, int var3, int var4, float var5, float var6, int var7, int var8) {
      var0.fill(var1, var2, var1 + var3, var2 + var4, -2047342);
      if (var6 > var5) {
         var0.fill(var1 + 1, var2 + 1, var1 + 1 + Math.max(1, (int)((var3 - 2) * var6)), var2 + var4 - 1, -1524152);
      }

      if (var5 > 0.0F) {
         int var9 = Math.max(1, (int)((var3 - 2) * var5));
         var0.fill(var1 + 1, var2 + 1, var1 + 1 + var9, var2 + var4 - 1, var7);
         var0.fill(var1 + 1, var2 + 1, var1 + 1 + var9, var2 + 3, var8);
      }

      for (int var11 = 1; var11 < 10; var11++) {
         int var10 = var1 + var3 * var11 / 10;
         var0.fill(var10, var2 + 1, var10 + 1, var2 + var4 - 1, -2008402656);
      }

      frame(var0, var1, var2, var3, var4, -11913952);
   }

   @SubscribeEvent
   public static void onRenderGuiLayerPre(Pre var0) {
      ResourceLocation var1 = var0.getName();
      if (var1.equals(VanillaGuiLayers.PLAYER_HEALTH) || var1.equals(VanillaGuiLayers.FOOD_LEVEL) || var1.equals(VanillaGuiLayers.ARMOR_LEVEL)) {
         var0.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onRenderGui(Post var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.screen == null && !var1.options.hideGui) {
         if (var1.gameMode == null || var1.gameMode.getPlayerMode().isSurvival() || var1.gameMode.getPlayerMode().getId() != 3) {
            if (!CinematicFx.isPlaying()) {
               GuiGraphics var2 = var0.getGuiGraphics();
               LocalPlayer var3 = var1.player;
               boolean var4 = false;
               float var5 = var3.getHealth();
               float var6 = Math.max(1.0F, var3.getMaxHealth());
               float var7 = var3.getAbsorptionAmount();
               int var8 = var3.getFoodData().getFoodLevel();
               float var9 = var3.getFoodData().getSaturationLevel();
               int var10 = (int)Math.round(var3.getAttributeValue(Attributes.ARMOR));
               int var11 = var3.experienceLevel;
               int var12 = Math.round(var3.experienceProgress * 100.0F);
               int var13 = -4684242;
               int var14 = var3.tickCount;
               if (lastHealth < 0.0F || Math.abs(var5 - lastHealth) > var6) {
                  lastHealth = var5;
                  displayHealth = var5;
                  ghostHealth = var5;
               }

               if (var5 < lastHealth - 0.01F) {
                  ghostHealth = Math.max(ghostHealth, lastHealth);
                  damageFlashUntil = var14 + 12;
               } else if (var5 > lastHealth + 0.01F) {
                  healFlashUntil = var14 + 16;
               }

               lastHealth = var5;
               displayHealth = displayHealth + (var5 - displayHealth) * (var4 ? 0.55F : 0.22F);
               if (Math.abs(var5 - displayHealth) < 0.03F) {
                  displayHealth = var5;
               }

               if (ghostHealth > var5 && var14 > damageFlashUntil - 4) {
                  ghostHealth = Math.max(var5, ghostHealth - var6 * 0.012F);
               } else if (ghostHealth < var5) {
                  ghostHealth = var5;
               }

               boolean var15 = var14 <= damageFlashUntil;
               boolean var16 = var14 <= healFlashUntil;
               boolean var17 = var5 <= var6 * 0.25F && var5 > 0.0F;
               float var18 = var4 ? 0.5F : 0.5F + 0.5F * (float)Math.sin(var14 * (var17 ? 0.42F : 0.12F));
               short var19 = 264;
               byte var20 = 110;
               var2.blit(PARCHMENT, 2, 2, var19, var20, 0.0F, 0.0F, 768, 320, 768, 320);
               var2.drawString(var1.font, Component.translatable("hud.jadetransmutavel.xp_level", new Object[]{var11}), 82, 24, -11913952, false);
               var2.fill(82, 35, 176, 36, var13);
               byte var21 = 88;
               byte var22 = 42;
               byte var23 = 104;
               byte var24 = 10;
               int var25 = var7 > 0.0F ? -15296 : (var17 && !var4 && var18 > 0.55F ? -53683 : -3328980);
               var2.drawString(var1.font, "♥", 76, var22, var25, false);
               if (var7 > 0.0F) {
                  int var26 = var4 ? 90 : (int)(110.0F + var18 * 90.0F);

                  for (int var27 = 3; var27 >= 1; var27--) {
                     frame(var2, var21 - var27, var22 - var27, var23 + var27 * 2, var24 + var27 * 2, var26 << 24 | 16761920);
                  }
               }

               float var42 = Math.max(0.0F, Math.min(1.0F, displayHealth / var6));
               float var43 = Math.max(0.0F, Math.min(1.0F, ghostHealth / var6));
               int var28 = var15 ? -42384 : (var16 ? -11034553 : -3328980);
               inkBar(var2, var21, var22, var23, var24, var42, var43, var28, -1537414);
               String var29 = Math.round(var5) + "/" + Math.round(var6) + (var7 > 0.0F ? " +" + Math.round(var7) : "");
               int var30 = var21 + var23 - var1.font.width(var29) - 3;
               var2.drawString(var1.font, var29, var30, var22 + 1, -2858, true);
               if (var16 && !var4) {
                  for (int var31 = 0; var31 < 3; var31++) {
                     int var32 = var21 + 18 + var31 * 34;
                     int var33 = var22 - 4 - (var14 * 2 + var31 * 7) % 10;
                     var2.drawString(var1.font, "+", var32, var33, -11034553, false);
                  }
               }

               byte var44 = 56;
               var2.drawString(var1.font, "★", 76, var44, -8504666, false);
               float var45 = Math.max(0.0F, Math.min(1.0F, var8 / 20.0F));
               inkBar(var2, var21, var44, 70, 7, var45, 0.0F, var8 <= 6 ? -2065622 : -8504666, -4617504);
               float var46 = Math.max(0.0F, Math.min(1.0F, var9 / 20.0F));
               if (var46 > 0.0F) {
                  var2.fill(var21 + 1, var44 + 5, var21 + 1 + Math.max(1, (int)(68.0F * var46)), var44 + 6, -1524152);
               }

               var2.drawString(var1.font, Component.translatable("hud.jadetransmutavel.energy"), var21 + 74, var44, -8757438, false);
               byte var34 = 70;
               int var35 = 82;
               var35 = stat(var2, var1, var35, var34, "★", -3893716, Component.literal("XP " + var12 + "%"));
               stat(var2, var1, var35, var34, "⬢", -8943734, Component.translatable("hud.jadetransmutavel.armor", new Object[]{var10}));
               int var36 = var3.getMaxAirSupply();
               if (var36 > 0 && var3.getAirSupply() < var36) {
                  float var37 = Math.max(0.0F, Math.min(1.0F, (float)var3.getAirSupply() / var36));

                  for (int var38 = 0; var38 < 10; var38++) {
                     int var39 = 90 + var38 * 9;
                     byte var40 = 84;
                     boolean var41 = var38 < Math.round(var37 * 10.0F);
                     diamond(var2, var39, var40, 3, -11913952);
                     diamond(var2, var39, var40, 2, var41 ? -10705715 : -2047342);
                  }
               }
            }
         }
      }
   }

   private static int stat(GuiGraphics var0, Minecraft var1, int var2, int var3, String var4, int var5, Component var6) {
      var0.drawString(var1.font, var4, var2, var3, var5, false);
      int var7 = var2 + var1.font.width(var4) + 2;
      var0.drawString(var1.font, var6, var7, var3, -11913952, false);
      return var7 + var1.font.width(var6) + 8;
   }
}
