package br.lucas.jadetransmutavel.entity;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class JadeLightBolt extends Snowball {
    private final float impactDamage;

    public JadeLightBolt(Level level, Player owner, float impactDamage) {
        super(level, owner);
        this.impactDamage = impactDamage;
        setNoGravity(true);
    }

    @Override
    protected Item getDefaultItem() {
        return JadeTransmutavel.JADE_LIGHT_BOLT.get();
    }

    @Override
    protected void onHit(HitResult result) {
        if (level().isClientSide) return;
        if (result instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity target) {
            target.hurt(level().damageSources().indirectMagic(this, getOwner()), impactDamage);
            target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 40));
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, false, true, true));
        }
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(),
                    18, 0.22D, 0.22D, 0.22D, 0.045D);
            server.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(),
                    7, 0.12D, 0.12D, 0.12D, 0.025D);
        }
        discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && tickCount % 2 == 0) {
            level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(),
                    0.0D, 0.008D, 0.0D);
            level().addParticle(ParticleTypes.WITCH, getX(), getY(), getZ(),
                    0.0D, 0.0D, 0.0D);
        }
        if (!level().isClientSide && tickCount > 70) discard();
    }
}
