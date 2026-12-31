package br.lucas.jadetransmutavel.entity;

import br.lucas.jadetransmutavel.network.JadeNetwork;
import br.lucas.jadetransmutavel.sound.JadeSounds;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

public class StoneJadeGuardian extends Monster {
   public static final int EMERGE_TICKS = 110;
   public static final int CUTSCENE_TICKS = 190;
   public static final double ACTIVATION_RADIUS = 15.0;
   private static final EntityDataAccessor<Integer> DATA_EMERGE = SynchedEntityData.defineId(StoneJadeGuardian.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> DATA_SURFACE_Y = SynchedEntityData.defineId(StoneJadeGuardian.class, EntityDataSerializers.FLOAT);
   public static final int ACTION_NONE = 0;
   public static final int ACTION_SLAM = 1;
   public static final int ACTION_VINE = 2;
   public static final int SLAM_TICKS = 38;
   public static final int VINE_TICKS = 64;
   private static final EntityDataAccessor<Integer> DATA_ACTION = SynchedEntityData.defineId(StoneJadeGuardian.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_ACTION_TICKS = SynchedEntityData.defineId(StoneJadeGuardian.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> DATA_VINE_YAW = SynchedEntityData.defineId(StoneJadeGuardian.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DATA_VINE_TARGET = SynchedEntityData.defineId(StoneJadeGuardian.class, EntityDataSerializers.INT);
   private double emergeFromY;
   private int cutsceneTicks;
   private int slamCooldown;
   private int vineCooldown;
   private int actionTicks;
   private boolean slamDone;
   private boolean vineLaunched;
   private Vec3 vineDir = new Vec3(0.0, 0.0, 1.0);
   private double vineTravel;
   private final Map<UUID, Integer> entangled = new HashMap<>();
   private final Map<UUID, StoneJadeGuardian.LockedPlayer> lockedPlayers = new HashMap<>();

   public StoneJadeGuardian(EntityType<? extends Monster> var1, Level var2) {
      super(var1, var2);
      this.setPersistenceRequired();
      this.xpReward = 40;
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 120.0)
         .add(Attributes.MOVEMENT_SPEED, 0.19)
         .add(Attributes.ATTACK_DAMAGE, 12.0)
         .add(Attributes.ARMOR, 8.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.85)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.STEP_HEIGHT, 2.2);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder var1) {
      super.defineSynchedData(var1);
      var1.define(DATA_EMERGE, 0);
      var1.define(DATA_SURFACE_Y, 0.0F);
      var1.define(DATA_ACTION, 0);
      var1.define(DATA_ACTION_TICKS, 0);
      var1.define(DATA_VINE_YAW, 0.0F);
      var1.define(DATA_VINE_TARGET, -1);
   }

   public int getEmergeTicks() {
      return (Integer)this.entityData.get(DATA_EMERGE);
   }

   public float getSurfaceY() {
      return (Float)this.entityData.get(DATA_SURFACE_Y);
   }

   public boolean isEmerging() {
      return this.getEmergeTicks() > 0;
   }

   public int getAction() {
      return (Integer)this.entityData.get(DATA_ACTION);
   }

   public int getActionTicks() {
      return (Integer)this.entityData.get(DATA_ACTION_TICKS);
   }

   public float getVineYaw() {
      return (Float)this.entityData.get(DATA_VINE_YAW);
   }

   public int getVineTargetId() {
      return (Integer)this.entityData.get(DATA_VINE_TARGET);
   }

   public boolean isActing() {
      return this.getAction() != 0;
   }

   protected SoundEvent getAmbientSound() {
      return JadeSounds.primary("entity.forest_spirit.ambient");
   }

   protected SoundEvent getHurtSound(DamageSource var1) {
      return JadeSounds.primary("entity.forest_spirit.hurt");
   }

   protected SoundEvent getDeathSound() {
      return JadeSounds.primary("entity.forest_spirit.death");
   }

   public void playAmbientSound() {
      JadeSounds.playMob(this, "forest_spirit", "ambient");
   }

   public boolean hurt(DamageSource var1, float var2) {
      boolean var3 = super.hurt(var1, var2);
      if (var3) {
         JadeSounds.playMobLayers(this, "forest_spirit", "hurt");
      }

      return var3;
   }

   public boolean doHurtTarget(Entity var1) {
      boolean var2 = super.doHurtTarget(var1);
      if (var2) {
         JadeSounds.playMob(this, "forest_spirit", "attack");
      }

      return var2;
   }

   public boolean shouldDespawnInPeaceful() {
      return false;
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor var1, DifficultyInstance var2, MobSpawnType var3, SpawnGroupData var4) {
      SpawnGroupData var5 = super.finalizeSpawn(var1, var2, var3, var4);
      if (var3 == MobSpawnType.SPAWN_EGG && var1 instanceof ServerLevel var6) {
         this.startEmerge(var6);
      }

      return var5;
   }

   private void startEmerge(ServerLevel var1) {
      double var2 = this.getY();
      this.emergeFromY = var2 - 12.2;
      this.entityData.set(DATA_SURFACE_Y, (float)var2);
      this.entityData.set(DATA_EMERGE, 110);
      this.setNoGravity(true);
      this.setNoAi(true);
      this.setInvulnerable(true);
      this.setDeltaMovement(0.0, 0.0, 0.0);
      this.setPos(this.getX(), this.emergeFromY, this.getZ());
      Vec3 var4 = new Vec3(this.getX(), var2, this.getZ());

      for (ServerPlayer var6 : var1.getEntitiesOfClass(ServerPlayer.class, new AABB(var4, var4).inflate(15.0))) {
         if (!(var6.position().distanceTo(var4) > 15.0) && var6.isAlive()) {
            this.lockedPlayers
               .put(
                  var6.getUUID(),
                  new StoneJadeGuardian.LockedPlayer(var6.position(), var6.getYRot(), var6.getXRot(), var6.isInvulnerable(), var6.isNoGravity())
               );
            var6.setInvulnerable(true);
            var6.setNoGravity(true);
            var6.setDeltaMovement(0.0, 0.0, 0.0);
            var6.fallDistance = 0.0F;
            PacketDistributor.sendToPlayer(
               var6, new JadeNetwork.GuardianSpawnCinematic(this.getX(), var2, this.getZ(), this.getId()), new CustomPacketPayload[0]
            );
         }
      }

      this.cutsceneTicks = this.lockedPlayers.isEmpty() ? 0 : 190;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         ServerLevel var1 = (ServerLevel)this.level();
         this.tickLockedPlayers(var1);
         int var2 = this.getEmergeTicks();
         if (var2 > 0) {
            double var3 = this.getSurfaceY();
            float var5 = 1.0F - var2 / 110.0F;
            float var6 = var5 * var5 * (3.0F - 2.0F * var5);
            double var7 = this.emergeFromY + (var3 - this.emergeFromY) * var6;
            double var9 = (1.0F - var5) * 0.05;
            this.setPos(this.getX() + (this.random.nextDouble() - 0.5) * var9, var7, this.getZ() + (this.random.nextDouble() - 0.5) * var9);
            this.setDeltaMovement(0.0, 0.0, 0.0);
            this.emergeParticles(var1, var3, var5);
            if (var2 % 18 == 0) {
               JadeSounds.playMob(this, "forest_spirit", "emerge");
            }

            this.entityData.set(DATA_EMERGE, var2 - 1);
            if (var2 - 1 <= 0) {
               this.setPos(this.getX(), var3, this.getZ());
               this.burstParticles(var1, var3);
               if (this.cutsceneTicks <= 0) {
                  this.finishEmerge();
               }
            }
         }

         if (this.cutsceneTicks > 0 && --this.cutsceneTicks <= 0) {
            this.endCutscene(var1);
         }

         this.tickActions(var1);
      }
   }

   private void startAction(int var1, int var2) {
      this.entityData.set(DATA_ACTION, var1);
      this.actionTicks = var2;
      this.entityData.set(DATA_ACTION_TICKS, var2);
      this.slamDone = false;
      this.vineLaunched = false;
      this.getNavigation().stop();
      this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
   }

   private void tickActions(ServerLevel var1) {
      if (this.slamCooldown > 0) {
         this.slamCooldown--;
      }

      if (this.vineCooldown > 0) {
         this.vineCooldown--;
      }

      this.entangled.entrySet().removeIf(var2x -> {
         ServerPlayer var3x = var1.getServer().getPlayerList().getPlayer(var2x.getKey());
         if (var3x != null && var3x.isAlive() && var2x.getValue() > 0) {
            var3x.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 3, false, true));
            if (var2x.getValue() % 20 == 0) {
               var3x.hurt(this.damageSources().mobAttack(this), 3.0F);
               var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var3x.getX(), var3x.getY() + 1.0, var3x.getZ(), 14, 0.5, 0.8, 0.5, 0.05);
            }

            var2x.setValue(var2x.getValue() - 1);
            return false;
         } else {
            if (this.getVineTargetId() == (var3x == null ? -2 : var3x.getId())) {
               this.entityData.set(DATA_VINE_TARGET, -1);
            }

            return true;
         }
      });
      int var2 = this.getAction();
      if (var2 != 0 && !this.isEmerging() && this.cutsceneTicks <= 0) {
         this.getNavigation().stop();
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
         if (this.getTarget() != null) {
            this.getLookControl().setLookAt(this.getTarget(), 30.0F, 30.0F);
         }

         int var3 = (var2 == 1 ? 38 : 64) - this.actionTicks;
         if (var2 == 1 && !this.slamDone && var3 >= 20) {
            this.slamDone = true;
            Vec3 var4 = this.position().add(this.getLookAngle().multiply(1.0, 0.0, 1.0).normalize().scale(4.2));
            BlockPos var5 = BlockPos.containing(var4.x, this.getY() - 0.5, var4.z);
            BlockState var6 = var1.getBlockState(var5);
            if (!var6.isAir()) {
               var1.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, var6), var4.x, this.getY() + 0.3, var4.z, 160, 2.8, 0.7, 2.8, 0.5);
            }

            var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var4.x, this.getY() + 0.6, var4.z, 50, 2.6, 0.6, 2.6, 0.15);
            JadeSounds.playMob(this, "forest_spirit", "attack");

            for (Player var8 : var1.getEntitiesOfClass(Player.class, new AABB(var4, var4).inflate(6.0, 3.0, 6.0))) {
               if (var8.isAlive() && !var8.isSpectator()) {
                  double var9 = var8.position().distanceTo(var4);
                  if (!(var9 > 6.5) && !(var8.getY() > this.getY() + 2.6)) {
                     var8.hurt(this.damageSources().mobAttack(this), var9 < 3.5 ? 17.0F : 11.0F);
                     Vec3 var11 = var8.position().subtract(var4).multiply(1.0, 0.0, 1.0);
                     if (var11.lengthSqr() < 0.01) {
                        var11 = this.getLookAngle().multiply(1.0, 0.0, 1.0);
                     }

                     var11 = var11.normalize().scale(1.15);
                     var8.push(var11.x, 0.55, var11.z);
                     var8.hurtMarked = true;
                  }
               }
            }
         }

         if (var2 == 2) {
            if (!this.vineLaunched && var3 >= 16) {
               this.vineLaunched = true;
               this.vineTravel = 0.0;
               JadeSounds.playMob(this, "forest_spirit", "attack");
            }

            if (this.vineLaunched) {
               this.vineTravel += 0.72;
               Vec3 var12 = this.position().add(this.vineDir.scale(2.0 + this.vineTravel));
               var1.sendParticles(new DustParticleOptions(new Vector3f(0.75F, 1.0F, 0.35F), 2.2F), var12.x, this.getY() + 0.8, var12.z, 16, 1.4, 0.7, 1.4, 0.04);
               var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var12.x, this.getY() + 0.5, var12.z, 10, 1.6, 0.5, 1.6, 0.06);

               for (Player var14 : var1.getEntitiesOfClass(Player.class, new AABB(var12, var12).inflate(2.4, 2.6, 2.4))) {
                  if (var14.isAlive() && !var14.isSpectator() && !this.entangled.containsKey(var14.getUUID()) && !(var14.getY() > this.getY() + 2.8)) {
                     this.entangled.put(var14.getUUID(), 110);
                     this.entityData.set(DATA_VINE_TARGET, var14.getId());
                     var14.hurt(this.damageSources().mobAttack(this), 5.0F);
                  }
               }
            }
         }

         if (--this.actionTicks <= 0) {
            this.entityData.set(DATA_ACTION, 0);
            this.entityData.set(DATA_ACTION_TICKS, 0);
         } else {
            this.entityData.set(DATA_ACTION_TICKS, this.actionTicks);
         }
      }
   }

   private void finishEmerge() {
      this.setNoGravity(false);
      this.setNoAi(false);
      this.setInvulnerable(false);
   }

   private void tickLockedPlayers(ServerLevel var1) {
      if (!this.lockedPlayers.isEmpty()) {
         this.lockedPlayers.entrySet().removeIf(var1x -> {
            ServerPlayer var2 = var1.getServer().getPlayerList().getPlayer(var1x.getKey());
            if (var2 != null && var2.isAlive() && var2.level() == var1) {
               StoneJadeGuardian.LockedPlayer var3 = var1x.getValue();
               var2.teleportTo(var1, var3.pos().x, var3.pos().y, var3.pos().z, var3.yaw(), var3.pitch());
               var2.setDeltaMovement(0.0, 0.0, 0.0);
               var2.fallDistance = 0.0F;
               var2.setInvulnerable(true);
               var2.setNoGravity(true);
               return false;
            } else {
               if (var2 != null) {
                  var2.setInvulnerable(var1x.getValue().wasInvulnerable());
                  var2.setNoGravity(var1x.getValue().wasNoGravity());
               }

               return true;
            }
         });
         if (this.lockedPlayers.isEmpty() && this.cutsceneTicks > 0) {
            this.endCutscene(var1);
         }
      }
   }

   public void releasePlayer(ServerPlayer var1) {
      StoneJadeGuardian.LockedPlayer var2 = this.lockedPlayers.remove(var1.getUUID());
      if (var2 != null) {
         var1.setInvulnerable(var2.wasInvulnerable());
         var1.setNoGravity(var2.wasNoGravity());
      }

      if (this.lockedPlayers.isEmpty() && this.cutsceneTicks > 0 && this.level() instanceof ServerLevel var3) {
         this.endCutscene(var3);
      }
   }

   public void holdCutscene(ServerPlayer var1) {
      if (this.lockedPlayers.containsKey(var1.getUUID())) {
         this.cutsceneTicks = Math.max(this.cutsceneTicks, 45);
      }
   }

   private void endCutscene(ServerLevel var1) {
      this.cutsceneTicks = 0;

      for (Entry var3 : this.lockedPlayers.entrySet()) {
         ServerPlayer var4 = var1.getServer().getPlayerList().getPlayer((UUID)var3.getKey());
         if (var4 != null) {
            var4.setInvulnerable(((StoneJadeGuardian.LockedPlayer)var3.getValue()).wasInvulnerable());
            var4.setNoGravity(((StoneJadeGuardian.LockedPlayer)var3.getValue()).wasNoGravity());
         }
      }

      this.lockedPlayers.clear();
      if (this.isEmerging()) {
         this.entityData.set(DATA_EMERGE, 0);
         this.setPos(this.getX(), this.getSurfaceY(), this.getZ());
         this.burstParticles(var1, this.getSurfaceY());
      }

      this.finishEmerge();
   }

   public void remove(RemovalReason var1) {
      if (this.level() instanceof ServerLevel var2 && !this.lockedPlayers.isEmpty()) {
         this.endCutscene(var2);
      }

      super.remove(var1);
   }

   private void emergeParticles(ServerLevel var1, double var2, float var4) {
      BlockPos var5 = BlockPos.containing(this.getX(), var2 - 0.5, this.getZ());
      BlockState var6 = var1.getBlockState(var5);
      RandomSource var7 = this.random;
      int var8 = 8 + (int)(var4 * 18.0F);

      for (int var9 = 0; var9 < var8; var9++) {
         double var10 = var7.nextDouble() * Math.PI * 2.0;
         double var12 = 1.0 + var7.nextDouble() * 3.4;
         double var14 = this.getX() + Math.cos(var10) * var12;
         double var16 = this.getZ() + Math.sin(var10) * var12;
         if (!var6.isAir()) {
            var1.sendParticles(
               new BlockParticleOption(ParticleTypes.BLOCK, var6),
               var14,
               var2 + 0.1,
               var16,
               1,
               Math.cos(var10) * 0.12,
               0.25 + var7.nextDouble() * 0.45,
               Math.sin(var10) * 0.12,
               0.6
            );
         }

         if (var9 % 3 == 0) {
            var1.sendParticles(
               new DustParticleOptions(new Vector3f(0.25F, 1.0F, 0.45F), 1.8F), var14, var2 + var7.nextDouble() * 1.2, var16, 1, 0.0, 0.06, 0.0, 0.02
            );
         }
      }
   }

   private void burstParticles(ServerLevel var1, double var2) {
      BlockPos var4 = BlockPos.containing(this.getX(), var2 - 0.5, this.getZ());
      BlockState var5 = var1.getBlockState(var4);
      if (!var5.isAir()) {
         var1.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, var5), this.getX(), var2 + 0.3, this.getZ(), 130, 2.6, 0.6, 2.6, 0.4);
      }

      var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), var2 + 5.2, this.getZ(), 70, 2.2, 3.2, 2.2, 0.2);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new StoneJadeGuardian.SlamGoal());
      this.goalSelector.addGoal(1, new StoneJadeGuardian.VineGoal());
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05, true));
      this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   private record LockedPlayer(Vec3 pos, float yaw, float pitch, boolean wasInvulnerable, boolean wasNoGravity) {
   }

   private class SlamGoal extends Goal {
      SlamGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         return !StoneJadeGuardian.this.isEmerging()
            && StoneJadeGuardian.this.cutsceneTicks <= 0
            && !StoneJadeGuardian.this.isActing()
            && StoneJadeGuardian.this.slamCooldown <= 0
            && StoneJadeGuardian.this.getTarget() != null
            && StoneJadeGuardian.this.getTarget().isAlive()
            && StoneJadeGuardian.this.distanceToSqr(StoneJadeGuardian.this.getTarget()) < 64.0;
      }

      public boolean canContinueToUse() {
         return StoneJadeGuardian.this.isActing() && StoneJadeGuardian.this.getAction() == 1;
      }

      public void start() {
         StoneJadeGuardian.this.slamCooldown = 95;
         StoneJadeGuardian.this.startAction(1, 38);
      }
   }

   private class VineGoal extends Goal {
      VineGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         if (!StoneJadeGuardian.this.isEmerging()
            && StoneJadeGuardian.this.cutsceneTicks <= 0
            && !StoneJadeGuardian.this.isActing()
            && StoneJadeGuardian.this.vineCooldown <= 0
            && StoneJadeGuardian.this.getTarget() != null
            && StoneJadeGuardian.this.getTarget().isAlive()) {
            double var1 = StoneJadeGuardian.this.distanceToSqr(StoneJadeGuardian.this.getTarget());
            return var1 >= 64.0 && var1 < 625.0;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         return StoneJadeGuardian.this.isActing() && StoneJadeGuardian.this.getAction() == 2;
      }

      public void start() {
         StoneJadeGuardian.this.vineCooldown = 190;
         Vec3 var1 = StoneJadeGuardian.this.getTarget().position().subtract(StoneJadeGuardian.this.position()).multiply(1.0, 0.0, 1.0);
         StoneJadeGuardian.this.vineDir = var1.lengthSqr() < 0.01
            ? StoneJadeGuardian.this.getLookAngle().multiply(1.0, 0.0, 1.0).normalize()
            : var1.normalize();
         StoneJadeGuardian.this.entityData
            .set(StoneJadeGuardian.DATA_VINE_YAW, (float)Math.toDegrees(Math.atan2(-StoneJadeGuardian.this.vineDir.x, StoneJadeGuardian.this.vineDir.z)));
         StoneJadeGuardian.this.startAction(2, 64);
      }
   }
}
