package br.lucas.jadetransmutavel.entity;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class JadeLightBolt extends net.minecraft.world.entity.projectile.ThrowableItemProjectile {
    private final float impactDamage;
    private boolean hitDone;

    public JadeLightBolt(net.minecraft.world.entity.EntityType<? extends JadeLightBolt> type, Level level) {
        super(type, level);
        this.impactDamage = 6.0F;
        setNoGravity(true);
    }

    public JadeLightBolt(Level level, Player owner, float impactDamage) {
        super(JadeTransmutavel.LIGHT_BOLT_ENTITY.get(), owner, level);
        this.impactDamage = impactDamage;
        setNoGravity(true);
    }

    @Override
    protected Item getDefaultItem() {
        return JadeTransmutavel.JADE_LIGHT_BOLT.get();
    }

    @Override
    protected boolean canHitEntity(net.minecraft.world.entity.Entity entity) {
        return entity instanceof LivingEntity && entity != getOwner() && super.canHitEntity(entity);
    }

    /** Colisão varrida manual: o bolt é rápido e não pode atravessar mobs. */
    private void sweptHit() {
        net.minecraft.world.phys.Vec3 from = position();
        net.minecraft.world.phys.Vec3 to = from.add(getDeltaMovement());
        if (from.distanceToSqr(to) < 1.0E-6D) return;
        net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(from, to).inflate(1.2D);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && e != getOwner())) {
            java.util.Optional<net.minecraft.world.phys.Vec3> clip =
                    target.getBoundingBox().inflate(0.6D).clip(from, to);
            if (clip.isPresent() && from.distanceToSqr(clip.get()) < bestDist) {
                bestDist = from.distanceToSqr(clip.get());
                best = target;
            }
        }
        if (best != null) {
            hitDone = true;
            best.hurt(level().damageSources().indirectMagic(this, getOwner()), impactDamage);
            best.setRemainingFireTicks(Math.max(best.getRemainingFireTicks(), 100));
            best.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, false, true, true));
            discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        if (level().isClientSide || hitDone) return;
        hitDone = true;
        if (result instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity target) {
            target.hurt(level().damageSources().indirectMagic(this, getOwner()), impactDamage);
            target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 100));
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
        if (!level().isClientSide && !hitDone) sweptHit();
        if (isRemoved()) return;
        super.tick();
        if (level().isClientSide && tickCount % 2 == 0) {
            level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(),
                    0.0D, 0.008D, 0.0D);
            level().addParticle(new net.minecraft.core.particles.DustParticleOptions(
                    new org.joml.Vector3f(1.0F, 0.85F, 0.2F), 1.4F),
                    getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(),
                    0.0D, 0.0D, 0.0D);
        }
        if (!level().isClientSide && tickCount > 70) discard();
    }
}
