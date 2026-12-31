package br.lucas.jadetransmutavel.client.anim;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre;

@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class CombatFx {
   private static final Map<UUID, Integer> LAST_SWING = new HashMap<>();
   private static final Map<UUID, Integer> COMBO = new HashMap<>();

   private CombatFx() {
   }

   @SubscribeEvent
   public static void onRenderPlayer(Pre var0) {
      Player var1 = var0.getEntity();
      ItemStack var2 = var1.getMainHandItem();
      if (var2.is((Item)JadeTransmutavel.TRANSMUTABLE_HEART.get())) {
         int var3 = var1.swingTime;
         int var4 = LAST_SWING.getOrDefault(var1.getUUID(), 0);
         LAST_SWING.put(var1.getUUID(), var3);
         if (var3 > 0 && var3 >= var4) {
            String var5 = TransmutableItem.getForm(var2);
            boolean var6 = "scythe".equals(var5);
            if (var6 || "sword".equals(var5)) {
               if (var3 == 1) {
                  COMBO.merge(var1.getUUID(), 1, Integer::sum);
               }

               int var7 = COMBO.getOrDefault(var1.getUUID(), 1);
               float var8 = var3 / 6.0F;
               double var9 = Math.toRadians(var1.getYRot());
               double var11 = var6 ? 2.6 : 1.7;
               double var13 = var6 ? 1.35 : 1.25;
               boolean var15 = var7 % 2 == 0;
               double var16 = -var9 + (var15 ? 2.2 : -2.2) * (1.0 - var8);
               AnimApi.arc(
                  var1,
                  var6 ? ParticleTypes.CHERRY_LEAVES : ParticleTypes.CRIMSON_SPORE,
                  var11,
                  var13 + Math.sin(var8 * Math.PI) * 0.35,
                  var16,
                  (var15 ? -1.0 : 1.0) * 1.5,
                  var6 ? 34 : 22
               );
               AnimApi.arc(var1, ParticleTypes.END_ROD, var11 * 0.92, var13, var16, (var15 ? -1.0 : 1.0) * 1.2, 14);
               AnimApi.arc(var1, ParticleTypes.CHERRY_LEAVES, var11 * 1.08, var13 - 0.25, var16, (var15 ? -1.0 : 1.0) * 1.7, 18);
               if (var7 % 4 == 0 && var3 <= 3) {
                  AnimApi.ring(var1, ParticleTypes.CHERRY_LEAVES, var11 + var3 * 0.35, 36);
                  AnimApi.arc(var1, ParticleTypes.CRIMSON_SPORE, var11, var13, -var9, Math.PI * 2, 40);
               }
            }
         }
      }
   }
}
