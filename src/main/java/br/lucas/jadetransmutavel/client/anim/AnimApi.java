package br.lucas.jadetransmutavel.client.anim;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.player.Player;

/**
 * API interna de animação do Soul Heart: easing, arcos e trilhas de
 * partículas reutilizáveis para combate, transformações e cinematics.
 */
public final class AnimApi {
    private AnimApi() {}

    public static float easeOutCubic(float t) {
        float u = 1.0F - t;
        return 1.0F - u * u * u;
    }

    public static float easeInOut(float t) {
        return t < 0.5F ? 2.0F * t * t : 1.0F - (float) Math.pow(-2.0F * t + 2.0F, 2.0F) / 2.0F;
    }

    public static float overshoot(float t) {
        float u = t - 1.0F;
        return 1.0F + 2.2F * u * u * u + 1.2F * u * u;
    }

    /** Arco de partículas ao redor do jogador (giro de foice/espada). */
    public static void arc(Player player, ParticleOptions particle, double radius,
                           double height, double startAngle, double sweep, int points) {
        var level = player.level();
        for (int i = 0; i < points; i++) {
            double a = startAngle + sweep * i / Math.max(1, points - 1);
            double px = player.getX() + Math.cos(a) * radius;
            double pz = player.getZ() + Math.sin(a) * radius;
            level.addParticle(particle, px, player.getY() + height, pz, 0, 0.01, 0);
        }
    }

    /** Espiral subindo ao redor do jogador (transformação). */
    public static void spiral(Player player, ParticleOptions particle, float progress,
                              double radius, double totalHeight, int arms) {
        var level = player.level();
        for (int i = 0; i < arms; i++) {
            double a = progress * Math.PI * 10.0D + i * Math.PI * 2.0D / arms;
            double px = player.getX() + Math.cos(a) * radius;
            double pz = player.getZ() + Math.sin(a) * radius;
            double py = player.getY() + progress * totalHeight + i * 0.06D;
            level.addParticle(particle, px, py, pz, 0, 0.03, 0);
        }
    }

    /** Trilha atrás do jogador em movimento rápido. */
    public static void trail(Player player, ParticleOptions particle, int points) {
        var level = player.level();
        var motion = player.getDeltaMovement();
        for (int i = 0; i < points; i++) {
            double back = i * 0.22D;
            level.addParticle(particle,
                    player.getX() - motion.x * back * 4.0D,
                    player.getY() + 0.4D + i * 0.18D,
                    player.getZ() - motion.z * back * 4.0D,
                    -motion.x * 0.05D, 0.01D, -motion.z * 0.05D);
        }
    }

    /** Anel expandindo no chão (impacto / fim de transformação). */
    public static void ring(Player player, ParticleOptions particle, double radius, int points) {
        var level = player.level();
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2.0D / points;
            level.addParticle(particle,
                    player.getX() + Math.cos(a) * radius,
                    player.getY() + 0.15D,
                    player.getZ() + Math.sin(a) * radius, 0, 0.02, 0);
        }
    }
}
