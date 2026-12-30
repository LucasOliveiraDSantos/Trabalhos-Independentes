package br.lucas.jadetransmutavel.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * No Fragmento Lunar é sempre noite de lua cheia — tempo visual separado:
 * só o céu do cliente muda; fora do bioma o tempo real volta.
 */
@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class MoonBiomeSky {
    private MoonBiomeSky() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        var biome = mc.level.getBiome(mc.player.blockPosition());
        if (biome.is(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.BIOME,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                        "jadetransmutavel", "moon_trees")))) {
            // dia 0, meia-noite: lua cheia travada no céu
            if (mc.level.getDayTime() != 18000L) mc.level.setDayTime(18000L);
        }
    }
}
