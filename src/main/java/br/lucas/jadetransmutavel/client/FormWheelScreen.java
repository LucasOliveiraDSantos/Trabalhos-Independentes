package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.client.anim.CinematicFx;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import br.lucas.jadetransmutavel.network.JadeNetwork;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public final class FormWheelScreen extends Screen {
   private static final ResourceLocation ROSE_ANIM = ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "textures/gui/rose_anim.png");
   private static final String[] TIERS = new String[]{"moonwood", "stone", "copper", "iron", "gold", "diamond", "netherite"};
   private int hovered = -1;
   private static final int TOTAL = TransmutableItem.FORMS.length + 2;
   private static final String[] ARMORS = new String[]{"basic", "dragon"};
   private static final int ROSE_ACCENT = -45683;
   private static final int DRAGON_ACCENT = -20422;
   private static final int TEAL = -13246264;

   public FormWheelScreen() {
      super(Component.translatable("screen.jadetransmutavel.form_wheel"));
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
   }

   private float scale() {
      return Math.max(0.62F, Math.min(1.12F, Math.min(this.width, this.height) / 470.0F));
   }

   private int radius() {
      return (int)(142.0F * this.scale());
   }

   private boolean isArmor(int var1) {
      return var1 >= TransmutableItem.FORMS.length;
   }

   private int cardW() {
      return (int)(168.0F * this.scale());
   }

   private int cardH() {
      return (int)(112.0F * this.scale());
   }

   private int cardX(int var1) {
      return var1 == TransmutableItem.FORMS.length ? (int)(26.0F * this.scale()) : this.width - this.cardW() - (int)(26.0F * this.scale());
   }

   private int cardY(int var1) {
      return var1 == TransmutableItem.FORMS.length ? (int)(26.0F * this.scale()) : this.height - this.cardH() - (int)(26.0F * this.scale());
   }

   private int slotX(int var1) {
      if (this.isArmor(var1)) {
         return this.cardX(var1) + this.cardW() / 2;
      } else {
         double var2 = (-Math.PI / 2) + (Math.PI * 2) * var1 / TransmutableItem.FORMS.length;
         return this.width / 2 + (int)(this.radius() * Math.cos(var2));
      }
   }

   private int slotY(int var1) {
      if (this.isArmor(var1)) {
         return this.cardY(var1) + this.cardH() / 2;
      } else {
         double var2 = (-Math.PI / 2) + (Math.PI * 2) * var1 / TransmutableItem.FORMS.length;
         return this.height / 2 + (int)(this.radius() * Math.sin(var2));
      }
   }

   private int findHovered(double var1, double var3) {
      for (int var5 = 0; var5 < TOTAL; var5++) {
         if (this.isArmor(var5)) {
            if (var1 >= this.cardX(var5) && var1 <= this.cardX(var5) + this.cardW() && var3 >= this.cardY(var5) && var3 <= this.cardY(var5) + this.cardH()) {
               return var5;
            }
         } else {
            int var6 = (int)(34.0F * this.scale());
            double var7 = var1 - this.slotX(var5);
            double var9 = var3 - this.slotY(var5);
            if (var7 * var7 + var9 * var9 <= (double)var6 * var6) {
               return var5;
            }
         }
      }

      return -1;
   }

   private void disc(GuiGraphics var1, int var2, int var3, int var4, int var5) {
      for (int var6 = -var4; var6 <= var4; var6++) {
         int var7 = (int)Math.sqrt(Math.max(0, var4 * var4 - var6 * var6));
         var1.fill(var2 - var7, var3 + var6, var2 + var7 + 1, var3 + var6 + 1, var5);
      }
   }

   private void ring(GuiGraphics var1, int var2, int var3, int var4, int var5, int var6) {
      for (int var7 = -var4; var7 <= var4; var7++) {
         int var8 = (int)Math.sqrt(Math.max(0, var4 * var4 - var7 * var7));
         int var9 = var4 - var5;
         int var10 = Math.abs(var7) < var9 ? (int)Math.sqrt(Math.max(0, var9 * var9 - var7 * var7)) : 0;
         var1.fill(var2 - var8, var3 + var7, var2 - var10, var3 + var7 + 1, var6);
         var1.fill(var2 + var10, var3 + var7, var2 + var8 + 1, var3 + var7 + 1, var6);
      }
   }

   private void panel(GuiGraphics var1, int var2, int var3, int var4, int var5, int var6, boolean var7) {
      int var8 = (int)(12.0F * this.scale());
      var1.fill(var2 + var8, var3, var2 + var4 - var8, var3 + var5, -434434266);
      var1.fill(var2, var3 + var8, var2 + var4, var3 + var5 - var8, -434434266);

      for (int var9 = 0; var9 < var8; var9++) {
         int var10 = var8 - var9;
         var1.fill(var2 + var10, var3 + var9, var2 + var4 - var10, var3 + var9 + 1, -434434266);
         var1.fill(var2 + var10, var3 + var5 - var9 - 1, var2 + var4 - var10, var3 + var5 - var9, -434434266);
      }

      int var11 = var7 ? 3 : 2;
      var1.fill(var2 + var8, var3, var2 + var4 - var8, var3 + var11, var6);
      var1.fill(var2 + var8, var3 + var5 - var11, var2 + var4 - var8, var3 + var5, var6);
      var1.fill(var2, var3 + var8, var2 + var11, var3 + var5 - var8, var6);
      var1.fill(var2 + var4 - var11, var3 + var8, var2 + var4, var3 + var5 - var8, var6);
      if (var7) {
         var1.fill(var2 + var11, var3 + var11, var2 + var4 - var11, var3 + var5 - var11, 587202559);
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      var1.fill(0, 0, this.width, this.height, 1075054623);
      float var5 = this.scale();
      int var6 = this.width / 2;
      int var7 = this.height / 2;
      this.hovered = this.findHovered(var2, var3);

      for (byte var8 = 0; var8 < this.width; var8 += 6) {
         int var9 = (int)(this.height - (double)var8 / this.width * this.height);
         var1.fill(var8, var9, var8 + 3, var9 + 2, 870899698);
      }

      int var28 = (int)(190.0F * var5);
      int var29 = (int)(System.currentTimeMillis() / 140L % 8L);
      var1.pose().pushPose();
      var1.pose().translate(var6, var7, 0.0F);
      var1.pose().mulPose(Axis.ZP.rotationDegrees((float)(System.currentTimeMillis() % 24000L) / 24000.0F * 360.0F));
      var1.blit(ROSE_ANIM, -var28 / 2, -var28 / 2, var28, var28, 0.0F, var29 * 128.0F, 128, 128, 128, 1024);
      var1.pose().popPose();
      this.ring(var1, var6, var7, this.radius() + (int)(36.0F * var5), 2, -1998004238);
      this.ring(var1, var6, var7, this.radius() - (int)(36.0F * var5), 2, 1714806984);
      double var10 = System.currentTimeMillis() / 4000.0;
      this.disc(
         var1,
         var6 + (int)((this.radius() + 36.0F * var5) * Math.cos(var10)),
         var7 + (int)((this.radius() + 36.0F * var5) * Math.sin(var10)),
         Math.max(2, (int)(4.0F * var5)),
         -13246264
      );
      ItemStack var12 = Minecraft.getInstance().player == null ? ItemStack.EMPTY : Minecraft.getInstance().player.getMainHandItem();
      boolean var13 = var12.getItem() instanceof TransmutableItem;
      int var14 = var13 ? TransmutableItem.getLevel(var12) : 0;
      String var15 = var13 ? TransmutableItem.getForm(var12) : "sword";

      for (int var16 = 0; var16 < TransmutableItem.FORMS.length; var16++) {
         String var17 = TransmutableItem.FORMS[var16];
         int var18 = this.slotX(var16);
         int var19 = this.slotY(var16);
         boolean var20 = var17.equals(var15);
         boolean var21 = var16 == this.hovered;
         int var22 = (int)((var21 ? 34 : 30) * var5);
         this.disc(var1, var18, var19, var22, var21 ? -230024371 : -433450445);
         this.ring(var1, var18, var19, var22, var21 ? 3 : 2, var21 ? -45683 : (var20 ? -13246264 : -1075257358));
         ResourceLocation var23 = ResourceLocation.fromNamespaceAndPath(
            "jadetransmutavel", "textures/item/variants/" + TIERS[var14] + "_" + var17 + "_active.png"
         );
         int var24 = (int)(46.0F * var5);
         var1.blit(var23, var18 - var24 / 2, var19 - var24 / 2, var24, var24, 0.0F, 0.0F, 128, 128, 128, 512);
         MutableComponent var25 = Component.translatable("form.jadetransmutavel." + var17);
         int var26 = var21 ? -10264 : (var20 ? -6490652 : -791813);
         var1.drawCenteredString(this.font, var25, var18 + 1, var19 + var22 + 4, -15070430);
         var1.drawCenteredString(this.font, var25, var18, var19 + var22 + 3, var26);
         if (var20) {
            this.disc(var1, var18, var19 - var22 - (int)(7.0F * var5), Math.max(2, (int)(3.0F * var5)), -13246264);
         }
      }

      for (int var30 = TransmutableItem.FORMS.length; var30 < TOTAL; var30++) {
         String var32 = ARMORS[var30 - TransmutableItem.FORMS.length];
         boolean var34 = "dragon".equals(var32);
         int var36 = var34 ? -20422 : -45683;
         int var38 = this.cardX(var30);
         int var39 = this.cardY(var30);
         boolean var40 = var30 == this.hovered;
         boolean var41 = Minecraft.getInstance().player != null && TransmutableItem.isModeEquipped(Minecraft.getInstance().player, var32);
         this.panel(var1, var38, var39, this.cardW(), this.cardH(), var41 ? -13246264 : var36, var40);
         if (var34) {
            var1.fill(
               var38 + this.cardW() - (int)(8.0F * var5),
               var39 + (int)(14.0F * var5),
               var38 + this.cardW() - (int)(5.0F * var5),
               var39 + this.cardH() - (int)(14.0F * var5),
               var36
            );
         } else {
            var1.fill(var38 + (int)(5.0F * var5), var39 + (int)(14.0F * var5), var38 + (int)(8.0F * var5), var39 + this.cardH() - (int)(14.0F * var5), var36);
         }

         ResourceLocation var42 = ResourceLocation.fromNamespaceAndPath(
            "jadetransmutavel", "textures/item/" + (var34 ? "dragon_wing_chestplate.png" : "basic_rose_chestplate.png")
         );
         int var43 = (int)(64.0F * var5);
         int var44 = var34 ? var38 + this.cardW() - var43 - (int)(18.0F * var5) : var38 + (int)(18.0F * var5);
         var1.blit(var42, var44, var39 + (this.cardH() - var43) / 2 - (int)(6.0F * var5), var43, var43, 0.0F, 0.0F, 128, 128, 128, 128);
         int var27 = var34 ? var38 + this.cardW() / 2 - (int)(34.0F * var5) : var38 + this.cardW() / 2 + (int)(34.0F * var5);
         var1.drawCenteredString(
            this.font, Component.translatable("form.jadetransmutavel.armor_" + var32), var27, var39 + (int)(26.0F * var5), var40 ? -1 : -791813
         );
         var1.drawCenteredString(
            this.font,
            Component.translatable(var41 ? "screen.jadetransmutavel.armor_equipped" : "screen.jadetransmutavel.armor_equip"),
            var27,
            var39 + (int)(44.0F * var5),
            var41 ? -6490652 : -3557159
         );
         if (var41) {
            this.disc(var1, var27, var39 + (int)(66.0F * var5), Math.max(2, (int)(4.0F * var5)), -13246264);
         }
      }

      int var31 = (int)(200.0F * var5);
      int var33 = (int)(88.0F * var5);
      this.panel(var1, var6 - var31 / 2, var7 - var33 / 2, var31, var33, -28744, false);
      var1.drawCenteredString(this.font, Component.translatable("screen.jadetransmutavel.form_wheel"), var6, var7 - var33 / 2 + 10, -28744);
      var1.drawCenteredString(
         this.font,
         Component.translatable("tooltip.jadetransmutavel.level", new Object[]{var14 + 1, 7, Component.translatable("tier.jadetransmutavel." + var14)}),
         var6,
         var7 - 8,
         -1
      );
      boolean var35 = this.hovered >= TransmutableItem.FORMS.length;
      String var37 = this.hovered >= 0 ? (var35 ? ARMORS[this.hovered - TransmutableItem.FORMS.length] : TransmutableItem.FORMS[this.hovered]) : var15;
      var1.drawCenteredString(this.font, Component.translatable("form.jadetransmutavel." + (var35 ? "armor_" + var37 : var37)), var6, var7 + 6, -8588580);
      var1.drawCenteredString(this.font, Component.translatable("screen.jadetransmutavel.select"), var6, var7 + var33 / 2 - 18, -1515534);
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 == 0 && this.hovered >= 0 && this.hovered < TOTAL) {
         if (this.hovered >= TransmutableItem.FORMS.length) {
            String var6 = ARMORS[this.hovered - TransmutableItem.FORMS.length];
            LocalPlayer var7 = Minecraft.getInstance().player;
            boolean var8 = var7 != null && TransmutableItem.isModeEquipped(var7, var6);
            PacketDistributor.sendToServer(new JadeNetwork.SelectArmor(var8 ? "none" : var6), new CustomPacketPayload[0]);
            this.onClose();
            if (!var8 && var7 != null) {
               CinematicFx.playArmorTransform(var7, var6);
            }
         } else {
            PacketDistributor.sendToServer(new JadeNetwork.SelectForm(TransmutableItem.FORMS[this.hovered]), new CustomPacketPayload[0]);
            this.onClose();
         }

         return true;
      } else if (var5 == 0) {
         this.onClose();
         return true;
      } else {
         return super.mouseClicked(var1, var3, var5);
      }
   }

   public void onClose() {
      Minecraft.getInstance().setScreen(null);
   }
}
