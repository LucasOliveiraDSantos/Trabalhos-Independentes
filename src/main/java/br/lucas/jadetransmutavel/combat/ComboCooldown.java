package br.lucas.jadetransmutavel.combat;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.player.Player;

public final class ComboCooldown {
   public static final int COOLDOWN_TICKS = 13;
   public static final int SERVER_MIN_INTERVAL = 11;
   private static final Map<UUID, Long> LAST_HIT = new ConcurrentHashMap<>();

   private ComboCooldown() {
   }

   public static boolean tryAcquire(Player var0) {
      long var1 = var0.level().getGameTime();
      Long var3 = LAST_HIT.get(var0.getUUID());
      if (var3 != null && var1 - var3 < 11L && var1 != var3) {
         return false;
      } else {
         if (var3 == null || var1 != var3) {
            LAST_HIT.put(var0.getUUID(), var1);
         }

         return true;
      }
   }

   public static void forget(Player var0) {
      LAST_HIT.remove(var0.getUUID());
   }
}
