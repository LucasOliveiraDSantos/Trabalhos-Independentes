package br.lucas.jadetransmutavel.client.anim;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import br.lucas.jadetransmutavel.JadeTransmutavel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Animações de movimento estilo Action Stuff + slide estilo CoD.
 * Poses com blending suave entre estados e membros conectados
 * (mangas/calças/jaqueta acompanham o corpo).
 */
@EventBusSubscriber(modid = JadeTransmutavel.MODID, value = Dist.CLIENT)
public final class MovementFx {
    private static final Map<UUID, float[]> BLEND = new HashMap<>();
    private static long slideUntil = 0L;
    private static long slideCooldown = 0L;
    private static long landUntil = 0L;
    private static double lastFallSpeed = 0.0D;

    private MovementFx() {}

    public static float slideProgress() {
        long e = System.currentTimeMillis() - (slideUntil - 950L);
        return Math.min(1.0F, e / 950.0F);
    }

    public static boolean isSliding() {
        return System.currentTimeMillis() < slideUntil;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;
        long now = System.currentTimeMillis();
        // SpearAura: purple animated aura covering the spear, DMZ-style rising flames
        try {
            net.minecraft.world.item.ItemStack held = player.getMainHandItem();
            if (held.getItem() instanceof br.lucas.jadetransmutavel.item.TransmutableItem
                    && "spear".equals(br.lucas.jadetransmutavel.item.TransmutableItem.getForm(held))) {
                net.minecraft.util.RandomSource r = player.level().random;
                for (int i = 0; i < 6; i++) {
                    double a = r.nextDouble() * Math.PI * 2;
                    double rad = 0.25 + r.nextDouble() * 0.35;
                    double x = player.getX() + Math.cos(a) * rad;
                    double z = player.getZ() + Math.sin(a) * rad;
                    double y = player.getY() + r.nextDouble() * 2.2;
                    player.level().addParticle(
                        new net.minecraft.core.particles.DustParticleOptions(
                            new org.joml.Vector3f(0.62F, 0.15F, 0.95F), 1.6F),
                        x, y, z, 0.0D, 0.12D + r.nextDouble() * 0.1D, 0.0D);
                }
            }
        } catch (Throwable ignored) {}
        double vy = player.getDeltaMovement().y;
        if (player.onGround() && lastFallSpeed < -0.55D) landUntil = now + 420L;
        lastFallSpeed = vy;
        // slide: correndo + agachar = desliza com impulso
        if (player.isSprinting() && player.isCrouching() && player.onGround()
                && now > slideCooldown && !isSliding()) {
            slideUntil = now + 950L;
            slideCooldown = now + 1400L;
            var look = player.getLookAngle();
            player.setDeltaMovement(look.x * 1.65D, player.getDeltaMovement().y, look.z * 1.65D);
        }
        if (isSliding()) {

            var motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x * 0.985D, motion.y, motion.z * 0.985D);
            if (player.tickCount % 2 == 0) {
                AnimApi.trail(player, ParticleTypes.CHERRY_LEAVES, 3);
                AnimApi.ring(player, ParticleTypes.CLOUD, 0.7D, 10);
            }
        }
    }

    public static void applyPose(PlayerModel<?> model, Player player, float ageInTicks) {
        double speed = player.getDeltaMovement().length();
        float time = ageInTicks;
        boolean flying = player.getAbilities().flying;
        boolean swimming = player.isSwimming() || player.isInWater();
        boolean climbing = player.onClimbable();
        boolean falling = !player.onGround() && player.getDeltaMovement().y < -0.55D && !flying;
        boolean sliding = isSliding() && player == Minecraft.getInstance().player;

        // alvo: bodyX, headX, armRX, armLX, armRZ, armLZ, legRX, legLX
        float[] target = new float[8];
        if (System.currentTimeMillis() < landUntil && player.onGround()) {
            target = new float[]{0.55F, -0.35F, 0.9F, 0.9F, 0.5F, -0.5F, -0.8F, 0.6F};
        } else if (sliding) {
            float sp = slideProgress();
            float[] k0 = {0.35F, -0.2F, 0.4F, -0.4F, 0.2F, -0.2F, -0.7F, 0.5F};
            float[] k1 = {-0.7F, 0.45F, 1.55F, -1.6F, 0.7F, -0.65F, -0.9F, -0.25F};
            float[] k2 = {0.15F, -0.1F, -0.3F, 0.3F, 0.15F, -0.15F, 0.4F, -0.4F};
            target = new float[8];
            for (int i = 0; i < 8; i++) {
                target[i] = sp < 0.25F ? k0[i] + (k1[i] - k0[i]) * (sp / 0.25F)
                        : sp > 0.8F ? k1[i] + (k2[i] - k1[i]) * ((sp - 0.8F) / 0.2F) : k1[i];
            }
        } else if (flying) {
            // voo ESTÁTICO (pedido do Luc): sem balanço. Rápido: tronco um
            // pouco pra trás, braços parados pra trás ~10 graus (0.17 rad),
            // pernas ~15 graus (0.26 rad); só gira com o movimento.
            target = speed > 0.04D
                    ? new float[]{-0.10F, 0.06F, 0.17F, 0.17F,
                            0.10F, -0.10F, 0.26F, 0.26F}
                    : new float[]{0.06F, -0.04F, 0.05F, 0.05F,
                            0.12F, -0.12F, 0.03F, 0.03F};
            if (player.tickCount % 2 == 0 && ageInTicks % 1.0F < 0.2F) {
                AnimApi.trail(player, ParticleTypes.CHERRY_LEAVES, 4);
                AnimApi.trail(player, ParticleTypes.END_ROD, 2);
            }
        } else if (swimming) {
            float stroke = (float) Math.sin(time * 0.30F);
            target = new float[]{1.15F, -0.85F, -1.6F + stroke * 1.5F,
                    -1.6F - stroke * 1.5F, 0.0F, 0.0F, stroke * 0.45F, -stroke * 0.45F};
            if (player.tickCount % 3 == 0 && ageInTicks % 1.0F < 0.2F) {
                AnimApi.trail(player, ParticleTypes.BUBBLE, 3);
            }
        } else if (climbing) {
            float step = (float) Math.sin(time * 0.48F);
            target = new float[]{0.14F, -0.1F, -2.35F + step * 0.55F,
                    -2.35F - step * 0.55F, 0.18F, -0.18F, step * 0.75F, -step * 0.75F};
        } else if (falling) {
            float spin = (float) Math.sin(time * 0.55F) * 0.45F;
            target = new float[]{-0.12F, 0.18F, -0.4F, -0.4F,
                    1.55F + spin, -1.55F - spin, 0.45F, -0.35F};
            AnimApi.spiral(player, ParticleTypes.CHERRY_LEAVES,
                    (player.tickCount % 20) / 20.0F, 0.7D, 1.6D, 2);
        } else if (player.isSprinting() && speed > 0.12D) {
            float run = (float) Math.sin(time * 0.85F);
            target = new float[]{-0.08F, 0.05F,
                    -0.55F + run * 0.5F, -0.55F - run * 0.5F,
                    0.22F, -0.22F, -run * 0.2F, run * 0.2F};
            if (player.tickCount % 2 == 0 && ageInTicks % 1.0F < 0.2F) {
                AnimApi.trail(player, ParticleTypes.CHERRY_LEAVES, 3);
            }
        } else if (player.isCrouching()) {
            target = new float[]{0.34F, -0.2F, -0.35F, -0.35F, 0.15F, -0.15F, 0.1F, -0.1F};
        }

        // blending suave entre estados
        float[] current = BLEND.computeIfAbsent(player.getUUID(), k -> new float[8]);
        for (int i = 0; i < 8; i++) {
            current[i] += (target[i] - current[i]) * 0.45F;
        }
        // aplicação única e conectada: todas as peças juntas, sem somar duas vezes
        if (sliding || (flying && speed > 0.04D)) {
            // pose absoluta: anula o balanço vanilla dos membros (voo parado
            // e estático, sem wobble de braços/tronco)
            model.body.xRot = -current[0];
            model.head.xRot = -current[1];
            model.rightArm.xRot = current[2];
            model.leftArm.xRot = current[3];
            model.rightArm.zRot = current[4];
            model.leftArm.zRot = current[5];
            model.rightLeg.xRot = current[6];
            model.leftLeg.xRot = current[7];
        } else {
            model.body.xRot -= current[0];
            model.head.xRot -= current[1];
            model.rightArm.xRot += current[2];
            model.leftArm.xRot += current[3];
            model.rightArm.zRot += current[4];
            model.leftArm.zRot += current[5];
            model.rightLeg.xRot += current[6];
            model.leftLeg.xRot += current[7];
            if (player.isSprinting() && speed > 0.12D && !flying) {
                float shoulder = (float) Math.sin(time * 0.85F) * 0.38F;
                model.body.yRot += shoulder;
                model.rightArm.yRot += shoulder;
                model.leftArm.yRot += shoulder;
            }
        }
        if (System.currentTimeMillis() < landUntil && player.onGround()) {
            target = new float[]{0.55F, -0.35F, 0.9F, 0.9F, 0.5F, -0.5F, -0.8F, 0.6F};
        } else if (sliding) {
            model.body.y += 2.2F; model.head.y += 2.2F;
            model.rightArm.y += 2.2F; model.leftArm.y += 2.2F;
            model.rightLeg.y += 2.2F; model.leftLeg.y += 2.2F;
        }
        model.jacket.copyFrom(model.body);
        model.rightSleeve.copyFrom(model.rightArm);
        model.leftSleeve.copyFrom(model.leftArm);
        model.rightPants.copyFrom(model.rightLeg);
        model.leftPants.copyFrom(model.leftLeg);
        model.hat.copyFrom(model.head);

        float attackAnim = player.getAttackAnim(0.0F);
        if (attackAnim > 0.01F && attackAnim < 0.99F) {
            float punch = (float) Math.sin(attackAnim * Math.PI);
            var held = player.getMainHandItem();
            boolean weapon = held.is(JadeTransmutavel.TRANSMUTABLE_HEART.get());
            String form = weapon ? br.lucas.jadetransmutavel.item.TransmutableItem.getForm(held) : "";
            float spin = form.equals("scythe") ? 1.4F : form.equals("axe") ? 0.9F : 0.65F;
            if (weapon) {
                model.body.yRot += punch * spin;
                model.head.yRot += punch * spin;
                model.rightArm.yRot += punch * spin;
                model.leftArm.yRot += punch * spin;
                model.rightLeg.yRot += punch * 0.4F;
                model.leftLeg.yRot += punch * 0.4F;
                model.rightArm.xRot -= punch * 2.8F;
                model.rightArm.zRot += punch * 0.6F;
                model.leftArm.xRot += punch * 0.7F;
            } else {
                boolean right = (player.tickCount / 10) % 2 == 0;
                if (right) {
                    model.rightArm.xRot -= punch * 2.6F;
                    model.body.yRot += punch * 0.45F;
                    model.head.yRot += punch * 0.45F;
                    model.rightArm.yRot += punch * 0.45F;
                    model.leftArm.yRot += punch * 0.45F;
                    model.leftArm.xRot -= 0.5F;
                } else {
                    model.leftArm.xRot -= punch * 2.6F;
                    model.body.yRot -= punch * 0.45F;
                    model.head.yRot -= punch * 0.45F;
                    model.rightArm.yRot -= punch * 0.45F;
                    model.leftArm.yRot -= punch * 0.45F;
                    model.rightArm.xRot -= 0.5F;
                }
            }
            model.rightSleeve.copyFrom(model.rightArm);
            model.leftSleeve.copyFrom(model.leftArm);
            model.jacket.copyFrom(model.body);
            model.hat.copyFrom(model.head);
        }
        if (!player.onGround() && player.getDeltaMovement().y > 0.25D
                && player.tickCount % 2 == 0 && ageInTicks % 1.0F < 0.2F) {
            AnimApi.trail(player, ParticleTypes.SPLASH, 3);
        }
    }
}
