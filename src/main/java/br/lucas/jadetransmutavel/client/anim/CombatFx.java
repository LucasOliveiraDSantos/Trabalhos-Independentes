package br.lucas.jadetransmutavel.client.anim;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.item.TransmutableItem;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Combate próprio inspirado nos giros amplos da Antitheus (Weapons of
 * Miracles), sem mod externo: cada golpe alterna arco, cada 4º golpe é
 * giro completo com anel de pétalas; espada corta em arco carmesim.
 */
@EventBusSubscriber(modid = JadeTransmutavel.MODID, value = Dist.CLIENT)
public final class CombatFx {
    private static final Map<UUID, Integer> LAST_SWING = new HashMap<>();
    private static final Map<UUID, Integer> COMBO = new HashMap<>();

    private CombatFx() {}

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        var held = player.getMainHandItem();
        if (!held.is(JadeTransmutavel.TRANSMUTABLE_HEART.get())) return;
        int swing = player.swingTime;
        int last = LAST_SWING.getOrDefault(player.getUUID(), 0);
        LAST_SWING.put(player.getUUID(), swing);
        if (swing <= 0 || swing < last) return;
        String form = TransmutableItem.getForm(held);
        boolean scythe = "scythe".equals(form);
        if (!scythe && !"sword".equals(form)) return;
        if (swing == 1) {
            COMBO.merge(player.getUUID(), 1, Integer::sum);
        }
        int combo = COMBO.getOrDefault(player.getUUID(), 1);
        float p = swing / 6.0F;
        double yaw = Math.toRadians(player.getYRot());
        double radius = scythe ? 2.6D : 1.7D;
        double height = scythe ? 1.35D : 1.25D;
        boolean flip = combo % 2 == 0;
        double start = -yaw + (flip ? 2.2D : -2.2D) * (1.0D - p);
        AnimApi.arc(player, scythe ? ParticleTypes.CHERRY_LEAVES : ParticleTypes.CRIMSON_SPORE,
                radius, height + Math.sin(p * Math.PI) * 0.35D, start,
                (flip ? -1.0D : 1.0D) * 1.5D, scythe ? 34 : 22);
        AnimApi.arc(player, ParticleTypes.END_ROD, radius * 0.92D, height,
                start, (flip ? -1.0D : 1.0D) * 1.2D, 14);
        AnimApi.arc(player, ParticleTypes.CHERRY_LEAVES, radius * 1.08D,
                height - 0.25D, start, (flip ? -1.0D : 1.0D) * 1.7D, 18);
        if (combo % 4 == 0 && swing <= 3) {
            AnimApi.ring(player, ParticleTypes.CHERRY_LEAVES, radius + swing * 0.35D, 36);
            AnimApi.arc(player, ParticleTypes.CRIMSON_SPORE, radius, height,
                    -yaw, Math.PI * 2.0D, 40);
        }
    }
}
