package br.lucas.jadetransmutavel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import br.lucas.jadetransmutavel.JadeTransmutavel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Cinematic modular de troca de armadura: as peças "nascem" em sequência
 * (membrana Venom/Mark 50), com espiral de partículas e pulso de FOV.
 */
@EventBusSubscriber(modid = JadeTransmutavel.MODID, value = Dist.CLIENT)
public final class TransformFx {
    private static final long DURATION_MS = 1500;
    private static final Map<UUID, Long> START = new HashMap<>();
    private static final Map<UUID, String> LAST_SET = new HashMap<>();
    private static final Map<UUID, String> LAST_FORM = new HashMap<>();
    private static final Map<UUID, Long> FORM_START = new HashMap<>();

    private TransformFx() {}

    private static String setOf(Player player) {
        if (player.getItemBySlot(EquipmentSlot.CHEST).is(JadeTransmutavel.DRAGON_CHEST.get())) return "dragon";
        if (player.getItemBySlot(EquipmentSlot.CHEST).is(JadeTransmutavel.BASIC_CHEST.get())) return "basic";
        return "none";
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        String set = setOf(player);
        String last = LAST_SET.put(player.getUUID(), set);
        if (last != null && !last.equals(set) && !"none".equals(set)) {
            START.put(player.getUUID(), System.currentTimeMillis());
            MembraneRenderer.INSTANCE.restart(player.tickCount);
        }
        // troca de forma da ferramenta: lâmina construída com rosas e sangue
        var held = player.getMainHandItem();
        if (held.is(JadeTransmutavel.TRANSMUTABLE_HEART.get())) {
            String form = br.lucas.jadetransmutavel.item.TransmutableItem.getForm(held);
            String lastForm = LAST_FORM.put(player.getUUID(), form);
            if (lastForm != null && !lastForm.equals(form)) {
                FORM_START.put(player.getUUID(), System.currentTimeMillis());
                MembraneRenderer.INSTANCE.restart(player.tickCount);
            }
        }
        Long formStart = FORM_START.get(player.getUUID());
        if (formStart != null) {
            float fp = (System.currentTimeMillis() - formStart) / 1600.0F;
            if (fp >= 1.0F) {
                FORM_START.remove(player.getUUID());
            } else {
                var level2 = player.level();
                double hx = player.getX() + player.getLookAngle().x * 0.6D;
                double hz = player.getZ() + player.getLookAngle().z * 0.6D;
                for (int i = 0; i < 16; i++) {
                    double a = fp * Math.PI * 8.0D + i * Math.PI / 4.0D;
                    double r = 0.8D * (1.0D - fp * 0.5D);
                    double px = hx + Math.cos(a) * r;
                    double pz = hz + Math.sin(a) * r;
                    double py = player.getY() + 0.9D + fp * 1.3D + i * 0.04D;
                    level2.addParticle(ParticleTypes.CHERRY_LEAVES, px, py, pz, 0, 0.02, 0);
                    level2.addParticle(ParticleTypes.CRIMSON_SPORE, px, py, pz, 0, 0.01, 0);
                }
                br.lucas.jadetransmutavel.client.anim.AnimApi.spiral(player,
                        ParticleTypes.END_ROD, fp, 0.9D, 2.2D, 3);
                if (fp > 0.85F) {
                    br.lucas.jadetransmutavel.client.anim.AnimApi.ring(player,
                            ParticleTypes.CHERRY_LEAVES, 1.2D + fp, 40);
                }
            }
        }
        float p = progress(player);
        if (p >= 1.0F) return;
        // espiral de membrana subindo pelo corpo
        var level = player.level();
        double angle = p * Math.PI * 10.0D;
        for (int i = 0; i < 6; i++) {
            double a = angle + i * Math.PI / 3.0D;
            double r = 0.75D - p * 0.35D;
            double px = player.getX() + Math.cos(a) * r;
            double pz = player.getZ() + Math.sin(a) * r;
            double py = player.getY() + p * 2.1D + i * 0.05D;
            level.addParticle(ParticleTypes.CHERRY_LEAVES, px, py, pz, 0, 0.03, 0);
            level.addParticle("dragon".equals(set) ? ParticleTypes.FLAME : ParticleTypes.END_ROD,
                    px, py, pz, 0, 0.05, 0);
        }
    }

    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        if (progress(player) >= 1.0F) return;
        MembraneRenderer.INSTANCE.render(event.getPoseStack(),
                event.getMultiBufferSource(), event.getPartialTick(), event.getPackedLight());
    }

    public static float progress(Player player) {
        Long start = START.get(player.getUUID());
        if (start == null) return 1.0F;
        float p = (System.currentTimeMillis() - start) / (float) DURATION_MS;
        if (p >= 1.0F) {
            START.remove(player.getUUID());
            return 1.0F;
        }
        return p;
    }

    /** Escala de surgimento da peça: cada slot nasce num momento da sequência. */
    public static float slotScale(Player player, EquipmentSlot slot) {
        float p = progress(player);
        if (p >= 1.0F) return 1.0F;
        float offset = switch (slot) {
            case FEET -> 0.0F;
            case LEGS -> 0.18F;
            case CHEST -> 0.36F;
            case HEAD -> 0.54F;
            default -> 0.0F;
        };
        float local = Math.max(0.0F, Math.min(1.0F, (p - offset) / 0.42F));
        float ease = 1.0F - (1.0F - local) * (1.0F - local);
        return 0.15F + 0.85F * ease + (float) Math.sin(local * Math.PI) * 0.10F;
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        float p = progress(player);
        if (p < 1.0F) {
            event.setFOV(event.getFOV() + Math.sin(p * Math.PI) * 7.0D);
        }
    }
}
