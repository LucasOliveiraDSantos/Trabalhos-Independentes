package br.lucas.jadetransmutavel.entity;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import java.util.Optional;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class JadeLightBolt extends ThrowableItemProjectile {
   private final float impactDamage;
   private boolean hitDone;

   public JadeLightBolt(EntityType<? extends JadeLightBolt> var1, Level var2) {
      super(var1, var2);
      this.impactDamage = 6.0F;
      this.setNoGravity(true);
   }

   public JadeLightBolt(Level var1, Player var2, float var3) {
      super((EntityType)JadeTransmutavel.LIGHT_BOLT_ENTITY.get(), var2, var1);
      this.impactDamage = var3;
      this.setNoGravity(true);
   }

   protected Item getDefaultItem() {
      return (Item)JadeTransmutavel.JADE_LIGHT_BOLT.get();
   }

   protected boolean canHitEntity(Entity var1) {
      return var1 instanceof LivingEntity && var1 != this.getOwner() && super.canHitEntity(var1);
   }

   private void sweptHit() {
      Vec3 var1 = this.position();
      Vec3 var2 = var1.add(this.getDeltaMovement());
      if (!(var1.distanceToSqr(var2) < 1.0E-6)) {
         AABB var3 = new AABB(var1, var2).inflate(1.2);
         LivingEntity var4 = null;
         double var5 = Double.MAX_VALUE;

         for (LivingEntity var8 : this.level().getEntitiesOfClass(LivingEntity.class, var3, var1x -> var1x.isAlive() && var1x != this.getOwner())) {
            Optional var9 = var8.getBoundingBox().inflate(0.6).clip(var1, var2);
            if (var9.isPresent() && var1.distanceToSqr((Vec3)var9.get()) < var5) {
               var5 = var1.distanceToSqr((Vec3)var9.get());
               var4 = var8;
            }
         }

         if (var4 != null) {
            this.hitDone = true;
            var4.hurt(this.level().damageSources().indirectMagic(this, this.getOwner()), this.impactDamage);
            var4.setRemainingFireTicks(Math.max(var4.getRemainingFireTicks(), 100));
            var4.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, false, true, true));
            this.discard();
         }
      }
   }

   protected void onHit(HitResult var1) {
      if (!this.level().isClientSide && !this.hitDone) {
         this.hitDone = true;
         if (var1 instanceof EntityHitResult var2 && var2.getEntity() instanceof LivingEntity var3) {
            var3.hurt(this.level().damageSources().indirectMagic(this, this.getOwner()), this.impactDamage);
            var3.setRemainingFireTicks(Math.max(var3.getRemainingFireTicks(), 100));
            var3.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, false, true, true));
         }

         if (this.level() instanceof ServerLevel var5) {
            var5.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 18, 0.22, 0.22, 0.22, 0.045);
            var5.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 7, 0.12, 0.12, 0.12, 0.025);
         }

         this.discard();
      }
   }

   public void tick() {
      if (!this.level().isClientSide && !this.hitDone) {
         this.sweptHit();
      }

      if (!this.isRemoved()) {
         super.tick();
         if (this.level().isClientSide && this.tickCount % 2 == 0) {
            this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0.0, 0.008, 0.0);
            this.level().addParticle(new DustParticleOptions(new Vector3f(1.0F, 0.85F, 0.2F), 1.4F), this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
         }

         if (!this.level().isClientSide && this.tickCount > 70) {
            this.discard();
         }
      }
   }
}
