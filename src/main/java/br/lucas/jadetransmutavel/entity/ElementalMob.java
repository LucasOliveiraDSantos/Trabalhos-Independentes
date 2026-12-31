package br.lucas.jadetransmutavel.entity;

import br.lucas.jadetransmutavel.sound.JadeSounds;
import java.util.Locale;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

public class ElementalMob extends Monster {
   private final ElementalMob.Variant variant;

   public ElementalMob(EntityType<? extends Monster> var1, Level var2, ElementalMob.Variant var3) {
      super(var1, var2);
      this.variant = var3;
      this.xpReward = 12;
   }

   public ElementalMob.Variant variant() {
      return this.variant;
   }

   private String soundId() {
      return this.variant.name().toLowerCase(Locale.ROOT);
   }

   protected SoundEvent getAmbientSound() {
      return JadeSounds.primary("entity." + this.soundId() + ".ambient");
   }

   protected SoundEvent getHurtSound(DamageSource var1) {
      return JadeSounds.primary("entity." + this.soundId() + ".hurt");
   }

   protected SoundEvent getDeathSound() {
      return JadeSounds.primary("entity." + this.soundId() + ".death");
   }

   public void playAmbientSound() {
      JadeSounds.playMob(this, this.soundId(), "ambient");
   }

   public static Builder createAttributes(ElementalMob.Variant var0) {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, var0.health)
         .add(Attributes.MOVEMENT_SPEED, var0.speed)
         .add(Attributes.ATTACK_DAMAGE, var0.damage)
         .add(Attributes.ARMOR, var0.armor)
         .add(Attributes.KNOCKBACK_RESISTANCE, var0.knockbackResist)
         .add(Attributes.FOLLOW_RANGE, 28.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }

   public boolean shouldDespawnInPeaceful() {
      return false;
   }

   public boolean doHurtTarget(Entity var1) {
      boolean var2 = super.doHurtTarget(var1);
      if (var2) {
         JadeSounds.playMob(this, this.soundId(), "attack");
      }

      if (var2 && var1 instanceof LivingEntity var3) {
         switch (this.variant) {
            case VOID_COLOSSUS:
               var3.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
               break;
            case ACID_DEVOURER:
               var3.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
               break;
            case GLACIAL_LAMENT:
               var3.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
               break;
            case MAGMA_HOUND:
            case MAGMA_PILLAR:
               var3.igniteForSeconds(4.0F);
         }
      }

      return var2;
   }

   public boolean hurt(DamageSource var1, float var2) {
      if (this.variant != ElementalMob.Variant.MAGMA_HOUND && this.variant != ElementalMob.Variant.MAGMA_PILLAR
         || !var1.is(DamageTypeTags.IS_FIRE) && var1 != this.damageSources().lava()) {
         boolean var3 = super.hurt(var1, var2);
         if (var3) {
            JadeSounds.playMobLayers(this, this.soundId(), "hurt");
         }

         return var3;
      } else {
         return false;
      }
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide && this.isAlive() && this.random.nextInt(6) == 0) {
         double var1 = this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth() * 1.2;
         double var3 = this.getY() + this.random.nextDouble() * this.getBbHeight();
         double var5 = this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth() * 1.2;
         switch (this.variant) {
            case VOID_COLOSSUS:
               this.level().addParticle(new DustParticleOptions(new Vector3f(0.72F, 0.05F, 1.0F), 1.1F), var1, var3, var5, 0.0, 0.03, 0.0);
               break;
            case ACID_DEVOURER:
               this.level().addParticle(new DustParticleOptions(new Vector3f(0.55F, 1.0F, 0.1F), 1.0F), var1, var3, var5, 0.0, -0.02, 0.0);
               break;
            case GLACIAL_LAMENT:
               this.level().addParticle(ParticleTypes.SNOWFLAKE, var1, var3, var5, 0.0, -0.03, 0.0);
               break;
            case MAGMA_HOUND:
            case MAGMA_PILLAR:
               this.level().addParticle(this.random.nextBoolean() ? ParticleTypes.FLAME : ParticleTypes.SMOKE, var1, var3, var5, 0.0, 0.04, 0.0);
         }
      }
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.75));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public static enum Variant {
      VOID_COLOSSUS(55.0, 8.0, 0.22, 6.0, 0.6),
      ACID_DEVOURER(48.0, 7.0, 0.24, 4.0, 0.5),
      GLACIAL_LAMENT(60.0, 8.0, 0.2, 5.0, 0.7),
      MAGMA_HOUND(40.0, 7.0, 0.34, 3.0, 0.3),
      MAGMA_PILLAR(58.0, 9.0, 0.21, 6.0, 0.8);

      public final double health;
      public final double damage;
      public final double speed;
      public final double armor;
      public final double knockbackResist;

      private Variant(double nullxx, double nullxxx, double nullxxxx, double nullxxxxx, double nullxxxxxx) {
         this.health = nullxx;
         this.damage = nullxxx;
         this.speed = nullxxxx;
         this.armor = nullxxxxx;
         this.knockbackResist = nullxxxxxx;
      }
   }
}
