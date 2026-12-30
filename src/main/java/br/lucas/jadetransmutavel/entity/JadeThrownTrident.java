package br.lucas.jadetransmutavel.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import br.lucas.jadetransmutavel.JadeTransmutavel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

public final class JadeThrownTrident extends net.minecraft.world.entity.projectile.ThrowableItemProjectile {
    private final ItemStack returnStack;
    private final int returnSlot;
    private boolean fragmented;
    private boolean hitDone;

    public JadeThrownTrident(net.minecraft.world.entity.EntityType<? extends JadeThrownTrident> type, Level level) {
        super(type, level);
        this.returnStack = ItemStack.EMPTY;
        this.returnSlot = -1;
    }

    public JadeThrownTrident(Level level, Player owner, ItemStack returnStack, int returnSlot) {
        super(JadeTransmutavel.THROWN_WEAPON.get(), owner, level);
        this.returnStack = returnStack.copy();
        this.returnSlot = returnSlot;
        // o projétil renderiza a própria arma (lança/tridente), nunca bolinha de neve
        setItem(returnStack.copy());
    }

    @Override
    protected Item getDefaultItem() {
        return JadeTransmutavel.JADE_TRIDENT_PROJECTILE.get();
    }

    @Override
    protected boolean canHitEntity(net.minecraft.world.entity.Entity entity) {
        return entity instanceof LivingEntity && entity != getOwner() && super.canHitEntity(entity);
    }

    /** Colisão varrida manual: a lança anda ~2.8 blocos/tick e atravessava mobs. */
    private void sweptHit() {
        Vec3 from = position();
        Vec3 to = from.add(getDeltaMovement());
        if (from.distanceToSqr(to) < 1.0E-6D) return;
        AABB area = new AABB(from, to).inflate(1.2D);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && e != getOwner())) {
            java.util.Optional<Vec3> clip = target.getBoundingBox().inflate(0.6D).clip(from, to);
            if (clip.isPresent() && from.distanceToSqr(clip.get()) < bestDist) {
                bestDist = from.distanceToSqr(clip.get());
                best = target;
            }
        }
        if (best != null) {
            hitDone = true;
            int lvl = br.lucas.jadetransmutavel.item.TransmutableItem.getLevel(returnStack);
            best.hurt(level().damageSources().thrown(this, getOwner()), 9.0F + lvl * 1.8F);
            setDeltaMovement(Vec3.ZERO);
            setNoGravity(true);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        if (level().isClientSide || hitDone) return;
        if (result instanceof net.minecraft.world.phys.EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity target
                && target != getOwner()) {
            int level = br.lucas.jadetransmutavel.item.TransmutableItem.getLevel(returnStack);
            hitDone = true;
            target.hurt(level().damageSources().thrown(this, getOwner()),
                    9.0F + level * 1.8F);
        }
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
    }

    @Override
    public void tick() {
        if (!level().isClientSide && !hitDone) sweptHit();
        super.tick();
        if (level().isClientSide || fragmented || tickCount < 50) return;
        fragmented = true;
        if (!(level() instanceof ServerLevel server)) {
            discard();
            return;
        }

        double radius = 4.25D;
        server.getEntitiesOfClass(LivingEntity.class,
                new AABB(getX() - radius, getY() - radius, getZ() - radius,
                        getX() + radius, getY() + radius, getZ() + radius),
                target -> target.isAlive() && target != getOwner())
                .forEach(target -> target.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SLOWDOWN, 100, 1, false, true, true)));

        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState()),
                getX(), getY(), getZ(), 36, 1.5D, 0.8D, 1.5D, 0.12D);
        server.sendParticles(ParticleTypes.GLOW, getX(), getY() + 0.25D, getZ(),
                18, 1.2D, 0.7D, 1.2D, 0.04D);

        if (getOwner() instanceof ServerPlayer player && !returnStack.isEmpty()) {
            if (returnSlot >= 0 && returnSlot < player.getInventory().getContainerSize()
                    && player.getInventory().getItem(returnSlot).isEmpty()) {
                player.getInventory().setItem(returnSlot, returnStack.copy());
            } else if (!player.getInventory().add(returnStack.copy())) {
                player.drop(returnStack.copy(), false);
            }
            player.getPersistentData().putBoolean("JadeTridentLock", false);
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.jadetransmutavel.trident_returned"), true);
        }
        discard();
    }
}
