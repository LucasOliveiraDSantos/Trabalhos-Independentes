package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent.Post;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class JadeArmorVisuals {
   private static final ResourceLocation DRAGON_WINGS = ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "textures/entity/dragon_wings.png");

   private JadeArmorVisuals() {
   }

   @SubscribeEvent
   public static void registerExtensions(RegisterClientExtensionsEvent var0) {
      IClientItemExtensions var1 = new IClientItemExtensions() {
         public Model getGenericArmorModel(LivingEntity var1, ItemStack var2, EquipmentSlot var3, HumanoidModel<?> var4) {
            RoseArmorModel var5 = RoseArmorModel.forSlot(var3);
            var4.copyPropertiesTo(var5);
            var5.animate(var1, var3);
            return var5;
         }
      };
      var0.registerItem(
         var1,
         new Item[]{
            (Item)JadeTransmutavel.BASIC_HELMET.get(),
            (Item)JadeTransmutavel.BASIC_CHEST.get(),
            (Item)JadeTransmutavel.BASIC_LEGS.get(),
            (Item)JadeTransmutavel.BASIC_BOOTS.get()
         }
      );
      IClientItemExtensions var2 = new IClientItemExtensions() {
         public Model getGenericArmorModel(LivingEntity var1, ItemStack var2, EquipmentSlot var3, HumanoidModel<?> var4) {
            DragonArmorModel var5 = DragonArmorModel.forSlot(var3);
            var4.copyPropertiesTo(var5);
            var5.animate(var1, var3);
            return var5;
         }
      };
      var0.registerItem(
         var2,
         new Item[]{
            (Item)JadeTransmutavel.DRAGON_HELMET.get(),
            (Item)JadeTransmutavel.DRAGON_CHEST.get(),
            (Item)JadeTransmutavel.DRAGON_LEGS.get(),
            (Item)JadeTransmutavel.DRAGON_BOOTS.get()
         }
      );
   }

   @SubscribeEvent
   public static void renderPlayer(Post var0) {
      Player var1 = var0.getEntity();
      boolean var2 = var1.getItemBySlot(EquipmentSlot.HEAD).is((Item)JadeTransmutavel.DRAGON_HELMET.get())
         && var1.getItemBySlot(EquipmentSlot.CHEST).is((Item)JadeTransmutavel.DRAGON_CHEST.get())
         && var1.getItemBySlot(EquipmentSlot.LEGS).is((Item)JadeTransmutavel.DRAGON_LEGS.get())
         && var1.getItemBySlot(EquipmentSlot.FEET).is((Item)JadeTransmutavel.DRAGON_BOOTS.get());
      if (var2) {
         PoseStack var3 = var0.getPoseStack();
      }
   }

   private static void renderWings(RenderPlayerEvent var0, Player var1) {
      float var2 = var1.tickCount + var0.getPartialTick();
      float var3 = (float)Math.sin(var2 * 0.32F) * 17.0F;
      PoseStack var4 = var0.getPoseStack();
      VertexConsumer var5 = var0.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(DRAGON_WINGS));

      for (int var9 : new int[]{-1, 1}) {
         var4.pushPose();
         var4.translate(var9 * 0.12, 1.23, 0.17);
         var4.mulPose(Axis.YP.rotationDegrees(var9 * 12.0F));
         var4.mulPose(Axis.ZP.rotationDegrees(var9 * (27.0F + var3)));
         var4.scale(0.0625F, 0.0625F, 0.0625F);
         float[][] var10 = new float[][]{
            {0.0F, 0.0F, 0.0F},
            {var9 * 3, 2.0F, 0.0F},
            {var9 * 7, 7.0F, 0.0F},
            {var9 * 12, 11.0F, 0.0F},
            {var9 * 17, 12.0F, 0.0F},
            {var9 * 15, 8.0F, 0.0F},
            {var9 * 11, 4.0F, 0.0F},
            {var9 * 7, 1.0F, 0.0F},
            {var9 * 3, -2.0F, 0.0F}
         };
         float[][] var11 = new float[][]{
            {0.5F, 0.88F}, {0.42F, 0.73F}, {0.29F, 0.59F}, {0.12F, 0.42F}, {0.02F, 0.16F}, {0.19F, 0.22F}, {0.31F, 0.37F}, {0.41F, 0.57F}, {0.48F, 0.77F}
         };

         for (int var12 = 1; var12 < var10.length - 1; var12++) {
            vertex(var5, var4.last(), var10[0], var11[0], var0.getPackedLight());
            vertex(var5, var4.last(), var10[var12], var11[var12], var0.getPackedLight());
            vertex(var5, var4.last(), var10[var12 + 1], var11[var12 + 1], var0.getPackedLight());
         }

         var4.popPose();
      }
   }

   private static void vertex(VertexConsumer var0, Pose var1, float[] var2, float[] var3, int var4) {
      var0.addVertex(var1, var2[0], var2[1], var2[2])
         .setColor(255, 255, 255, 255)
         .setUv(var3[0], var3[1])
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(var4)
         .setNormal(var1, 0.0F, 0.0F, 1.0F);
   }

   private static void quad(VertexConsumer var0, Pose var1, float[][] var2, float[][] var3, int var4, float var5, float var6, float var7) {
      int[] var8 = new int[]{0, 1, 2, 0, 2, 3};

      for (int var12 : var8) {
         var0.addVertex(var1, var2[var12][0], var2[var12][1], var2[var12][2])
            .setColor(255, 255, 255, 255)
            .setUv(var3[var12][0], var3[var12][1])
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(var4)
            .setNormal(var1, var5, var6, var7);
      }
   }
}
