package br.lucas.jadetransmutavel.client.anim;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;

@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class SwordCombo {
   private static final float READY = 0.9F;
   private static final int RESET_TICKS = 24;
   private static int step = 0;
   private static int stepStartTick = -100;
   private static int lastSwingTick = -1000;
   private static boolean buffered = false;

   private static boolean ready(LocalPlayer var0) {
      return var0.tickCount - lastSwingTick >= 13 && var0.getAttackStrengthScale(0.0F) >= 0.9F;
   }

   private SwordCombo() {
   }

   public static int step() {
      return step;
   }

   public static boolean buffered() {
      return buffered;
   }

   public static float progress(LocalPlayer var0) {
      return var0.getAttackStrengthScale(0.0F);
   }

   private static boolean swordInHand(LocalPlayer var0) {
      ItemStack var1 = var0.getMainHandItem();
      return var1.is((Item)JadeTransmutavel.TRANSMUTABLE_HEART.get()) && "sword".equals(TransmutableItem.getForm(var1));
   }

   private static boolean aimingAtBlock(Minecraft var0) {
      return var0.hitResult != null && var0.hitResult.getType() == Type.BLOCK;
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onAttackInput(InteractionKeyMappingTriggered var0) {
      if (var0.isAttack() && var0.getHand() == InteractionHand.MAIN_HAND) {
         Minecraft var1 = Minecraft.getInstance();
         LocalPlayer var2 = var1.player;
         if (var2 != null && var1.screen == null) {
            if (!CinematicFx.isPlaying()) {
               if (swordInHand(var2)) {
                  if (!aimingAtBlock(var1)) {
                     if (!ready(var2)) {
                        buffered = true;
                        var0.setCanceled(true);
                        var0.setSwingHand(false);
                     } else {
                        advance(var2);
                     }
                  }
               }
            }
         }
      }
   }

   private static void advance(LocalPlayer var0) {
      if (var0.tickCount - stepStartTick > 24) {
         step = 0;
      }

      step = step % 3 + 1;
      stepStartTick = var0.tickCount;
      lastSwingTick = var0.tickCount;
      buffered = false;
   }

   @SubscribeEvent
   public static void onClientTick(Post var0) {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 == null) {
         buffered = false;
         step = 0;
         lastSwingTick = -1000;
      } else {
         if (step != 0 && var2.tickCount - stepStartTick > 24 && !buffered) {
            step = 0;
         }

         if (buffered) {
            if (!swordInHand(var2) || aimingAtBlock(var1) || CinematicFx.isPlaying()) {
               buffered = false;
            } else if (ready(var2)) {
               advance(var2);
               if (var1.hitResult instanceof EntityHitResult var3 && var1.gameMode != null) {
                  var1.gameMode.attack(var2, var3.getEntity());
               }

               var2.swing(InteractionHand.MAIN_HAND);
               var2.resetAttackStrengthTicker();
            }
         }
      }
   }
}
