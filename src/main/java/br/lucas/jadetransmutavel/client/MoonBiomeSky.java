package br.lucas.jadetransmutavel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class MoonBiomeSky {
   private MoonBiomeSky() {
   }

   @SubscribeEvent
   public static void onClientTick(Post var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null && var1.player != null) {
         Holder var2 = var1.level.getBiome(var1.player.blockPosition());
         if (var2.is(ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "moon_trees")))
            && var1.level.getDayTime() != 18000L) {
            var1.level.setDayTime(18000L);
         }
      }
   }
}
