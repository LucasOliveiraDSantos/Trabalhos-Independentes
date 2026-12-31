package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.client.anim.AnimApi;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent.Post;
import net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov;

@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class TransformFx {
   private static final long DURATION_MS = 1500L;
   private static final Map<UUID, Long> START = new HashMap<>();
   private static final Map<UUID, String> LAST_SET = new HashMap<>();
   private static final Map<UUID, String> LAST_FORM = new HashMap<>();
   private static final Map<UUID, Long> FORM_START = new HashMap<>();

   private TransformFx() {
   }

   private static String setOf(Player var0) {
      if (var0.getItemBySlot(EquipmentSlot.CHEST).is((Item)JadeTransmutavel.DRAGON_CHEST.get())) {
         return "dragon";
      } else {
         return var0.getItemBySlot(EquipmentSlot.CHEST).is((Item)JadeTransmutavel.BASIC_CHEST.get()) ? "basic" : "none";
      }
   }

   @SubscribeEvent
   public static void onRenderPlayer(Pre var0) {
      Player var1 = var0.getEntity();
      String var2 = setOf(var1);
      String var3 = LAST_SET.put(var1.getUUID(), var2);
      if (var3 != null && !var3.equals(var2) && !"none".equals(var2)) {
         START.put(var1.getUUID(), System.currentTimeMillis());
         MembraneRenderer.INSTANCE.restart(var1.tickCount);
      }

      ItemStack var4 = var1.getMainHandItem();
      if (var4.is((Item)JadeTransmutavel.TRANSMUTABLE_HEART.get())) {
         String var5 = TransmutableItem.getForm(var4);
         String var6 = LAST_FORM.put(var1.getUUID(), var5);
         if (var6 != null && !var6.equals(var5)) {
            FORM_START.put(var1.getUUID(), System.currentTimeMillis());
            MembraneRenderer.INSTANCE.restart(var1.tickCount);
         }
      }

      Long var23 = FORM_START.get(var1.getUUID());
      if (var23 != null) {
         float var24 = (float)(System.currentTimeMillis() - var23) / 1600.0F;
         if (var24 >= 1.0F) {
            FORM_START.remove(var1.getUUID());
         } else {
            Level var7 = var1.level();
            double var8 = var1.getX() + var1.getLookAngle().x * 0.6;
            double var10 = var1.getZ() + var1.getLookAngle().z * 0.6;

            for (int var12 = 0; var12 < 16; var12++) {
               double var13 = var24 * Math.PI * 8.0 + var12 * Math.PI / 4.0;
               double var15 = 0.8 * (1.0 - var24 * 0.5);
               double var17 = var8 + Math.cos(var13) * var15;
               double var19 = var10 + Math.sin(var13) * var15;
               double var21 = var1.getY() + 0.9 + var24 * 1.3 + var12 * 0.04;
               var7.addParticle(ParticleTypes.CHERRY_LEAVES, var17, var21, var19, 0.0, 0.02, 0.0);
               var7.addParticle(ParticleTypes.CRIMSON_SPORE, var17, var21, var19, 0.0, 0.01, 0.0);
            }

            AnimApi.spiral(var1, ParticleTypes.END_ROD, var24, 0.9, 2.2, 3);
            if (var24 > 0.85F) {
               AnimApi.ring(var1, ParticleTypes.CHERRY_LEAVES, 1.2 + var24, 40);
            }
         }
      }

      float var25 = progress(var1);
      if (!(var25 >= 1.0F)) {
         Level var26 = var1.level();
         double var27 = var25 * Math.PI * 10.0;

         for (int var28 = 0; var28 < 6; var28++) {
            double var11 = var27 + var28 * Math.PI / 3.0;
            double var29 = 0.75 - var25 * 0.35;
            double var30 = var1.getX() + Math.cos(var11) * var29;
            double var31 = var1.getZ() + Math.sin(var11) * var29;
            double var32 = var1.getY() + var25 * 2.1 + var28 * 0.05;
            var26.addParticle(ParticleTypes.CHERRY_LEAVES, var30, var32, var31, 0.0, 0.03, 0.0);
            var26.addParticle("dragon".equals(var2) ? ParticleTypes.FLAME : ParticleTypes.END_ROD, var30, var32, var31, 0.0, 0.05, 0.0);
         }
      }
   }

   @SubscribeEvent
   public static void onRenderPlayerPost(Post var0) {
      Player var1 = var0.getEntity();
      if (!(progress(var1) >= 1.0F)) {
         MembraneRenderer.INSTANCE.render(var0.getPoseStack(), var0.getMultiBufferSource(), var0.getPartialTick(), var0.getPackedLight());
      }
   }

   public static float progress(Player var0) {
      Long var1 = START.get(var0.getUUID());
      if (var1 == null) {
         return 1.0F;
      } else {
         float var2 = (float)(System.currentTimeMillis() - var1) / 1500.0F;
         if (var2 >= 1.0F) {
            START.remove(var0.getUUID());
            return 1.0F;
         } else {
            return var2;
         }
      }
   }

   public static float slotScale(Player var0, EquipmentSlot var1) {
      float var2 = progress(var0);
      if (var2 >= 1.0F) {
         return 1.0F;
      } else {
         float var3 = switch (var1) {
            case FEET -> 0.0F;
            case LEGS -> 0.18F;
            case CHEST -> 0.36F;
            case HEAD -> 0.54F;
            default -> 0.0F;
         };
         float var4 = Math.max(0.0F, Math.min(1.0F, (var2 - var3) / 0.42F));
         float var5 = 1.0F - (1.0F - var4) * (1.0F - var4);
         return 0.15F + 0.85F * var5 + (float)Math.sin(var4 * Math.PI) * 0.1F;
      }
   }

   @SubscribeEvent
   public static void onFov(ComputeFov var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null) {
         float var2 = progress(var1);
         if (var2 < 1.0F) {
            var0.setFOV(var0.getFOV() + Math.sin(var2 * Math.PI) * 7.0);
         }
      }
   }
}
