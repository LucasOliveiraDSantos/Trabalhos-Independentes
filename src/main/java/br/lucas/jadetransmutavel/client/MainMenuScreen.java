package br.lucas.jadetransmutavel.client;

import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class MainMenuScreen extends Screen {
   private static final ResourceLocation BG = ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "textures/gui/main_menu_bg.png");
   private static final ResourceLocation MENU_FONT = ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "main_menu");
   private static final int BG_W = 1600;
   private static final int BG_H = 900;
   private static final String[] OPTIONS = new String[]{
      "menu.jadetransmutavel.missions",
      "menu.jadetransmutavel.shop",
      "menu.jadetransmutavel.gacha",
      "menu.jadetransmutavel.config",
      "menu.jadetransmutavel.exit"
   };
   private static final int EXIT = OPTIONS.length - 1;
   private static final int PETALS = 42;
   private int selected = 1;
   private final float[] anim = new float[OPTIONS.length];
   private final float[] velocity = new float[OPTIONS.length];
   private long openedAt;
   private long soonAt;
   private long lastFrame;

   public MainMenuScreen() {
      super(Component.translatable("screen.jadetransmutavel.main_menu"));
   }

   protected void init() {
      this.openedAt = System.currentTimeMillis();
      this.lastFrame = this.openedAt;

      for (int var1 = 0; var1 < this.anim.length; var1++) {
         this.anim[var1] = 0.0F;
         this.velocity[var1] = 0.0F;
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
   }

   private Component label(int var1) {
      return Component.translatable(OPTIONS[var1]).withStyle(var0 -> var0.withFont(MENU_FONT));
   }

   private float baseScale() {
      return Mth.clamp(this.height / 225.0F, 1.15F, 2.35F);
   }

   private int optionCenterX(int var1) {
      float[] var2 = new float[]{0.625F, 0.595F, 0.61F, 0.625F, 0.585F};
      return (int)(this.width * var2[var1]);
   }

   private int optionCenterY(int var1) {
      return (int)(this.height * (0.2F + var1 * 0.15F));
   }

   private int optionHalfWidth(int var1) {
      return (int)(this.font.width(this.label(var1)) * this.baseScale() * 0.64F) + 30;
   }

   private int hoveredOption(double var1, double var3) {
      for (int var5 = 0; var5 < OPTIONS.length; var5++) {
         int var6 = this.optionCenterX(var5);
         int var7 = this.optionCenterY(var5);
         int var8 = this.optionHalfWidth(var5);
         int var9 = (int)(this.height * 0.064F);
         if (var1 >= var6 - var8 && var1 <= var6 + var8 && var3 >= var7 - var9 && var3 <= var7 + var9) {
            return var5;
         }
      }

      return -1;
   }

   private void activate(int var1) {
      if (var1 == EXIT) {
         this.onClose();
      } else {
         this.soonAt = System.currentTimeMillis();
      }
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      int var6 = this.hoveredOption(var1, var3);
      if (var5 == 0 && var6 >= 0) {
         this.selected = var6;
         this.activate(var6);
         return true;
      } else {
         return super.mouseClicked(var1, var3, var5);
      }
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (var7 != 0.0) {
         this.selected = Mth.clamp(this.selected + (var7 < 0.0 ? 1 : -1), 0, EXIT);
         return true;
      } else {
         return super.mouseScrolled(var1, var3, var5, var7);
      }
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      switch (var1) {
         case 32:
         case 257:
         case 335:
            this.activate(this.selected);
            return true;
         case 83:
         case 264:
            this.selected = Mth.clamp(this.selected + 1, 0, EXIT);
            return true;
         case 87:
         case 265:
            this.selected = Mth.clamp(this.selected - 1, 0, EXIT);
            return true;
         default:
            return super.keyPressed(var1, var2, var3);
      }
   }

   private static float easeOutCubic(float var0) {
      var0 = Mth.clamp(var0, 0.0F, 1.0F);
      return 1.0F - (1.0F - var0) * (1.0F - var0) * (1.0F - var0);
   }

   private static float easeOutBack(float var0) {
      var0 = Mth.clamp(var0, 0.0F, 1.0F);
      float var1 = 1.70158F;
      float var2 = var0 - 1.0F;
      return 1.0F + (var1 + 1.0F) * var2 * var2 * var2 + var1 * var2 * var2;
   }

   private static int lerpColor(int var0, int var1, float var2) {
      var2 = Mth.clamp(var2, 0.0F, 1.0F);
      int var3 = (int)Mth.lerp(var2, var0 >>> 24 & 0xFF, var1 >>> 24 & 0xFF);
      int var4 = (int)Mth.lerp(var2, var0 >> 16 & 0xFF, var1 >> 16 & 0xFF);
      int var5 = (int)Mth.lerp(var2, var0 >> 8 & 0xFF, var1 >> 8 & 0xFF);
      int var6 = (int)Mth.lerp(var2, var0 & 0xFF, var1 & 0xFF);
      return var3 << 24 | var4 << 16 | var5 << 8 | var6;
   }

   private static int withAlpha(int var0, float var1) {
      return (int)(Mth.clamp(var1, 0.0F, 1.0F) * 255.0F) << 24 | var0 & 16777215;
   }

   private void band(GuiGraphics var1, int var2, int var3, int var4, int var5, int var6) {
      if (var4 > 0 && var5 > 0) {
         int var7 = (int)(var5 * 0.9F);

         for (int var8 = -var5; var8 <= var5; var8++) {
            int var9 = (int)(-var7 * ((float)var8 / var5));
            var1.fill(var2 - var4 + var9, var3 + var8, var2 + var4 + var9, var3 + var8 + 1, var6);
         }
      }
   }

   private void petals(GuiGraphics var1, float var2, float var3) {
      for (int var4 = 0; var4 < 42; var4++) {
         float var5 = var4 * 37.719F;
         float var6 = 0.018F + var4 % 7 * 0.004F;
         float var7 = (var2 * var6 + var4 * 0.173F % 1.0F) % 1.0F;
         float var8 = var5 * 0.618F % 1.0F * this.width + Mth.sin(var2 * (0.7F + var4 % 5 * 0.13F) + var5) * this.width * 0.012F - var7 * this.width * 0.05F;
         float var9 = var7 * (this.height + 30) - 15.0F;
         float var10 = 2.0F + var4 % 4 * 1.1F;
         float var11 = var3 * (0.25F + var4 % 5 * 0.11F);
         int var12 = withAlpha(var4 % 3 == 0 ? -42374 : -1568467, var11);
         var1.pose().pushPose();
         var1.pose().translate(var8, var9, 0.0F);
         var1.pose().mulPose(Axis.ZP.rotationDegrees(Mth.sin(var2 * 1.7F + var5) * 55.0F - 25.0F));
         var1.fill((int)(-var10), (int)(-var10 * 0.45F), (int)var10, (int)(var10 * 0.45F), var12);
         var1.pose().popPose();
      }
   }

   private void lightFx(GuiGraphics var1, float var2, float var3) {
      for (int var4 = 0; var4 < 3; var4++) {
         float var5 = (var2 * 0.045F + var4 * 0.37F) % 1.0F;
         int var6 = (int)(this.width * (0.25F + var5 * 1.05F));
         int var7 = (int)(this.height * 0.62F);
         this.band(var1, var6, this.height / 2, 3 + var4 * 2, var7, withAlpha(var4 == 1 ? -15087384 : -1, var3 * 0.055F));
      }

      float var8 = 0.5F + 0.5F * Mth.sin(var2 * 2.4F);
      int var9 = (int)(this.width * 0.315F);
      int var10 = (int)(this.height * 0.455F);

      for (byte var11 = 46; var11 >= 14; var11 -= 8) {
         this.band(var1, var9, var10, var11, var11 / 2, withAlpha(-57288, var3 * (0.028F + 0.03F * var8)));
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      long var5 = System.currentTimeMillis();
      float var7 = Math.min(0.05F, (float)(var5 - this.lastFrame) / 1000.0F);
      this.lastFrame = var5;
      float var8 = (float)(var5 - this.openedAt) / 1000.0F;
      int var9 = this.hoveredOption(var2, var3);
      if (var9 >= 0) {
         this.selected = var9;
      }

      if (this.minecraft != null) {
         this.minecraft.getTextureManager().getTexture(BG).setFilter(true, false);
      }

      float var10 = 1.7777778F;
      byte var11 = 14;
      int var12 = this.width + var11 * 2;
      int var13 = (int)(var12 / var10);
      if (var13 < this.height + var11 * 2) {
         var13 = this.height + var11 * 2;
         var12 = (int)(var13 * var10);
      }

      float var14 = this.width == 0 ? 0.0F : (float)var2 / this.width - 0.5F;
      float var15 = this.height == 0 ? 0.0F : (float)var3 / this.height - 0.5F;
      int var16 = (this.width - var12) / 2 - (int)(var14 * 10.0F);
      int var17 = (this.height - var13) / 2 - (int)(var15 * 7.0F);
      var1.blit(BG, var16, var17, var12, var13, 0.0F, 0.0F, 1600, 900, 1600, 900);
      float var18 = easeOutCubic(var8 / 0.45F);
      var1.fillGradient((int)(this.width * 0.42F), 0, this.width, this.height, withAlpha(-16121816, 0.0F), withAlpha(-16121816, 0.2F * var18));
      this.lightFx(var1, var8, var18);
      this.petals(var1, var8, var18);

      for (int var19 = 0; var19 < OPTIONS.length; var19++) {
         float var20 = var19 == this.selected ? 1.0F : 0.0F;
         float var21 = var20 > this.anim[var19] ? 150.0F : 120.0F;
         float var22 = 15.0F;
         this.velocity[var19] = this.velocity[var19] + ((var20 - this.anim[var19]) * var21 - this.velocity[var19] * var22) * var7;
         this.anim[var19] = this.anim[var19] + this.velocity[var19] * var7;
         if (Math.abs(var20 - this.anim[var19]) < 0.002F && Math.abs(this.velocity[var19]) < 0.02F) {
            this.anim[var19] = var20;
            this.velocity[var19] = 0.0F;
         }

         float var23 = this.anim[var19];
         float var24 = Mth.clamp(var23, 0.0F, 1.0F);
         float var25 = easeOutBack((var8 - 0.07F * var19) / 0.5F);
         int var26 = (int)((1.0F - var25) * this.width * 0.18F);
         int var27 = Math.abs(var19 - this.selected);
         int var28 = var27 == 1 ? (int)(this.width * 0.006F) : 0;
         int var29 = this.optionCenterX(var19) + var26 + var28 + (int)(var23 * this.width * 0.016F);
         int var30 = this.optionCenterY(var19) + (int)((1.0F - var25) * this.height * 0.02F);
         int var31 = (int)(this.height * (0.047F + 0.017F * var24));
         int var32 = this.optionHalfWidth(var19);
         if (var24 > 0.02F) {
            float var33 = easeOutBack(var24);
            int var34 = Math.max(4, (int)(var32 * (0.25F + 0.75F * var33)));
            int var35 = var29 - var32 + var34;
            this.band(var1, var35 + 5, var30 + 6, var34, var31, withAlpha(-15597522, 0.45F * var24));
            this.band(var1, var35 - var34 + 8, var30, 8, var31, withAlpha(-15087384, var24));
            this.band(var1, var35, var30, var34, var31, withAlpha(-1, 0.97F * var24));
            this.band(var1, var35, var30 - var31 / 3, var34, Math.max(2, var31 / 3), withAlpha(-1378561, 0.35F * var24));
            this.band(var1, var35 + var34 - 8, var30, 8, var31, withAlpha(-1568467, var24));
            float var36 = var8 * 0.55F % 1.4F / 1.4F;
            int var37 = var35 - var34 + (int)(var36 * var34 * 2.0F);
            if (var37 > var35 - var34 + 10 && var37 < var35 + var34 - 10) {
               this.band(var1, var37, var30, 7, var31, withAlpha(-4197377, 0.35F * var24));
            }
         }

         Component var49 = this.label(var19);
         float var50 = this.baseScale() * (0.94F + 0.24F * var23) * (var27 == 1 ? 0.985F : 1.0F);
         int var51 = lerpColor(-1378561, -1568467, var24);
         float var53 = Mth.clamp(var25, 0.0F, 1.0F);
         var51 = withAlpha(var51, var53);
         var1.pose().pushPose();
         var1.pose().translate(var29, var30, 0.0F);
         var1.pose().mulPose(Axis.ZP.rotationDegrees(-7.0F - 1.5F * var24));
         var1.pose().scale(var50, var50, 1.0F);
         int var54 = this.font.width(var49);
         int var38 = -var54 / 2;
         byte var39 = -7;
         int var40 = withAlpha(-15722440, var53 * (1.0F - 0.55F * var24));

         for (int var41 = -1; var41 <= 1; var41++) {
            for (int var42 = -1; var42 <= 1; var42++) {
               if (var41 != 0 || var42 != 0) {
                  var1.drawString(this.font, var49, var38 + var41, var39 + var42, var40, false);
               }
            }
         }

         if (var24 > 0.05F) {
            var1.drawString(this.font, var49, var38 + 2, var39 + 1, withAlpha(-15087384, var53 * 0.45F * var24), false);
         }

         var1.drawString(this.font, var49, var38, var39, var51, false);
         var1.pose().popPose();
      }

      this.petals(var1, var8 + 7.3F, var18 * 0.55F);
      if (this.soonAt > 0L) {
         float var43 = (float)(var5 - this.soonAt) / 1000.0F;
         if (var43 < 1.6F) {
            float var44 = var43 < 0.15F ? var43 / 0.15F : (var43 > 1.2F ? (1.6F - var43) / 0.4F : 1.0F);
            MutableComponent var45 = Component.translatable("menu.jadetransmutavel.soon").withStyle(var0 -> var0.withFont(MENU_FONT));
            int var46 = this.font.width(var45);
            int var47 = this.width / 2;
            int var48 = this.height - (int)(this.height * 0.09F);
            var1.fill(var47 - var46 / 2 - 16, var48 - 7, var47 + var46 / 2 + 16, var48 + 17, withAlpha(-15726560, 0.78F * var44));
            var1.fill(var47 - var46 / 2 - 16, var48 + 15, var47 + var46 / 2 + 16, var48 + 17, withAlpha(-1568467, var44));
            var1.drawString(this.font, var45, var47 - var46 / 2, var48, withAlpha(-1, var44), false);
         } else {
            this.soonAt = 0L;
         }
      }

      super.render(var1, var2, var3, var4);
   }
}
