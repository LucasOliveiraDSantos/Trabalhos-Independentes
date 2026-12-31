package br.lucas.jadetransmutavel.entity;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import java.util.Optional;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class JadeThrownTrident extends ThrowableItemProjectile {
   public static final byte FLYING = 0;
   public static final byte STUCK_GROUND = 1;
   public static final byte STUCK_MOB = 2;
   private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(JadeThrownTrident.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Float> STUCK_YAW = SynchedEntityData.defineId(JadeThrownTrident.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> STUCK_PITCH = SynchedEntityData.defineId(JadeThrownTrident.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> TARGET_ID = SynchedEntityData.defineId(JadeThrownTrident.class, EntityDataSerializers.INT);
   private final ItemStack returnStack;
   private final int returnSlot;
   private LivingEntity stuckTarget;
   private Vec3 stuckOffset = Vec3.ZERO;
   private int stuckSince = -1;
   private boolean returned;

   public JadeThrownTrident(EntityType<? extends JadeThrownTrident> var1, Level var2) {
      super(var1, var2);
      this.returnStack = ItemStack.EMPTY;
      this.returnSlot = -1;
   }

   public JadeThrownTrident(Level var1, Player var2, ItemStack var3, int var4) {
      super((EntityType)JadeTransmutavel.THROWN_WEAPON.get(), var2, var1);
      this.returnStack = var3.copy();
      this.returnSlot = var4;
      this.setItem(var3.copy());
   }

   protected void defineSynchedData(Builder var1) {
      super.defineSynchedData(var1);
      var1.define(STATE, (byte)0).define(STUCK_YAW, 0.0F).define(STUCK_PITCH, 0.0F).define(TARGET_ID, -1);
   }

   public byte getState() {
      return (Byte)this.entityData.get(STATE);
   }

   public float getStuckYaw() {
      return (Float)this.entityData.get(STUCK_YAW);
   }

   public float getStuckPitch() {
      return (Float)this.entityData.get(STUCK_PITCH);
   }

   public int getTargetId() {
      return (Integer)this.entityData.get(TARGET_ID);
   }

   private boolean isSpear() {
      return "spear".equals(TransmutableItem.getForm(this.returnStack));
   }

   private int lvl() {
      return TransmutableItem.getLevel(this.returnStack);
   }

   protected Item getDefaultItem() {
      return (Item)JadeTransmutavel.JADE_TRIDENT_PROJECTILE.get();
   }

   protected boolean canHitEntity(Entity var1) {
      return this.getState() == 0 && var1 instanceof LivingEntity && var1 != this.getOwner() && super.canHitEntity(var1);
   }

   private void stick(byte var1) {
      Vec3 var2 = this.getDeltaMovement();
      if (var2.lengthSqr() > 1.0E-6) {
         this.entityData.set(STUCK_YAW, (float)(Mth.atan2(var2.x, var2.z) * 180.0F / (float)Math.PI));
         this.entityData.set(STUCK_PITCH, (float)(Mth.atan2(var2.horizontalDistance(), var2.y) * 180.0F / (float)Math.PI));
      }

      this.entityData.set(STATE, var1);
      this.stuckSince = this.tickCount;
      this.setDeltaMovement(Vec3.ZERO);
      this.setNoGravity(true);
   }

   private void stickInMob(LivingEntity var1, Vec3 var2) {
      var1.hurt(this.level().damageSources().thrown(this, this.getOwner()), 9.0F + this.lvl() * 1.8F);
      this.stuckTarget = var1;
      this.entityData.set(TARGET_ID, var1.getId());
      double var3 = Mth.clamp(var2.y - var1.getY(), 0.2, Math.max(0.3, var1.getBbHeight() * 0.85));
      this.stuckOffset = new Vec3(Mth.clamp(var2.x - var1.getX(), -0.4, 0.4), var3, Mth.clamp(var2.z - var1.getZ(), -0.4, 0.4));
      this.setPos(var1.getX() + this.stuckOffset.x, var1.getY() + this.stuckOffset.y, var1.getZ() + this.stuckOffset.z);
      this.stick((byte)2);
   }

   private void sweptHit() {
      Vec3 var1 = this.position();
      Vec3 var2 = var1.add(this.getDeltaMovement());
      if (!(var1.distanceToSqr(var2) < 1.0E-6)) {
         AABB var3 = new AABB(var1, var2).inflate(1.2);
         LivingEntity var4 = null;
         Vec3 var5 = null;
         double var6 = Double.MAX_VALUE;

         for (LivingEntity var9 : this.level().getEntitiesOfClass(LivingEntity.class, var3, var1x -> var1x.isAlive() && var1x != this.getOwner())) {
            Optional var10 = var9.getBoundingBox().inflate(0.6).clip(var1, var2);
            if (var10.isPresent() && var1.distanceToSqr((Vec3)var10.get()) < var6) {
               var6 = var1.distanceToSqr((Vec3)var10.get());
               var4 = var9;
               var5 = (Vec3)var10.get();
            }
         }

         if (var4 != null) {
            this.stickInMob(var4, var5);
         }
      }
   }

   protected void onHit(HitResult var1) {
      if (!this.level().isClientSide && this.getState() == 0) {
         if (var1 instanceof EntityHitResult var2 && var2.getEntity() instanceof LivingEntity var3 && var3 != this.getOwner()) {
            this.stickInMob(var3, var2.getLocation());
         } else if (var1 instanceof BlockHitResult var4) {
            Vec3 var8 = this.getDeltaMovement();
            Vec3 var6 = var8.lengthSqr() > 1.0E-6 ? var8.normalize() : Vec3.ZERO;
            Vec3 var7 = var4.getLocation().add(var6.scale(0.25));
            this.setPos(var7.x, var7.y, var7.z);
            this.stick((byte)1);
            if (!this.isSpear()) {
               this.vineBurst(28);
            }
         }
      }
   }

   private void vineSpiral(Vec3 var1, double var2, double var4, int var6) {
      if (this.level() instanceof ServerLevel var7) {
         double var15 = this.tickCount * 0.35;

         for (int var10 = 0; var10 < var6; var10++) {
            double var11 = (double)var10 / var6;
            double var13 = var15 + var11 * Math.PI * 4.0;
            var7.sendParticles(
               new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState()),
               var1.x + Math.cos(var13) * var2,
               var1.y + var11 * var4,
               var1.z + Math.sin(var13) * var2,
               1,
               0.02,
               0.02,
               0.02,
               0.0
            );
         }

         var7.sendParticles(ParticleTypes.GLOW, var1.x, var1.y + var4 * 0.5, var1.z, 2, var2 * 0.6, var4 * 0.3, var2 * 0.6, 0.01);
      }
   }

   private void vineBurst(int var1) {
      if (this.level() instanceof ServerLevel var2) {
         var2.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState()),
            this.getX(),
            this.getY(),
            this.getZ(),
            var1,
            1.4,
            0.5,
            1.4,
            0.1
         );
         var2.sendParticles(ParticleTypes.GLOW, this.getX(), this.getY() + 0.2, this.getZ(), 10, 1.0, 0.4, 1.0, 0.03);
      }
   }

   private void returnWeapon() {
      if (!this.returned) {
         this.returned = true;
         if (this.getOwner() instanceof ServerPlayer var1 && var1.isAlive() && !this.returnStack.isEmpty()) {
            if (this.returnSlot >= 0 && this.returnSlot < var1.getInventory().getContainerSize() && var1.getInventory().getItem(this.returnSlot).isEmpty()) {
               var1.getInventory().setItem(this.returnSlot, this.returnStack.copy());
            } else if (!var1.getInventory().add(this.returnStack.copy())) {
               var1.drop(this.returnStack.copy(), false);
            }

            try {
               ((CompoundTag)var1.getClass().getMethod("getPersistentData").invoke(var1)).putBoolean("JadeTridentLock", false);
            } catch (Exception var3) {
            }

            var1.displayClientMessage(Component.translatable("message.jadetransmutavel.trident_returned"), true);
         } else if (!this.returnStack.isEmpty()) {
            this.level().addFreshEntity(new ItemEntity(this.level(), this.getX(), this.getY() + 0.3, this.getZ(), this.returnStack.copy()));
         }

         this.discard();
      }
   }

   public void tick() {
      if (!this.level().isClientSide && this.getState() == 0) {
         this.sweptHit();
      }

      super.tick();
      if (!this.level().isClientSide && !this.returned) {
         switch (this.getState()) {
            case 0:
               if (this.tickCount > 240) {
                  this.returnWeapon();
               }
               break;
            case 1:
               int var4 = this.tickCount - this.stuckSince;
               if (this.isSpear()) {
                  if (var4 >= 100) {
                     this.returnWeapon();
                  }
               } else {
                  if (var4 % 4 == 0) {
                     this.vineSpiral(this.position(), 2.6, 1.2, 6);
                  }

                  if (var4 > 0 && var4 % 20 == 0) {
                     double var5 = 4.0;
                     this.level()
                        .getEntitiesOfClass(
                           LivingEntity.class,
                           new AABB(this.getX() - var5, this.getY() - 2.0, this.getZ() - var5, this.getX() + var5, this.getY() + 2.0, this.getZ() + var5),
                           var1x -> var1x.isAlive() && var1x != this.getOwner()
                        )
                        .forEach(var1x -> {
                           var1x.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 1, false, true, true));
                           var1x.hurt(this.level().damageSources().thrown(this, this.getOwner()), 2.0F + this.lvl() * 0.5F);
                        });
                  }

                  if (var4 >= 160) {
                     this.returnWeapon();
                  }
               }
               break;
            case 2:
               int var1 = this.tickCount - this.stuckSince;
               if (this.stuckTarget == null || !this.stuckTarget.isAlive() || this.stuckTarget.isRemoved()) {
                  this.returnWeapon();
                  return;
               }

               this.setPos(
                  this.stuckTarget.getX() + this.stuckOffset.x, this.stuckTarget.getY() + this.stuckOffset.y, this.stuckTarget.getZ() + this.stuckOffset.z
               );
               this.setDeltaMovement(Vec3.ZERO);
               if (var1 % 4 == 0) {
                  this.vineSpiral(this.stuckTarget.position(), Math.max(0.35, this.stuckTarget.getBbWidth() * 0.65), this.stuckTarget.getBbHeight() * 0.9, 5);
               }

               if (var1 > 0 && var1 % 20 == 0) {
                  float var2 = this.isSpear() ? 2.5F + this.lvl() * 0.6F : 2.0F + this.lvl() * 0.5F;
                  this.stuckTarget.hurt(this.level().damageSources().thrown(this, this.getOwner()), var2);
                  if (!this.isSpear()) {
                     this.stuckTarget.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 0, false, true, true));
                  }
               }

               if (var1 >= 1200) {
                  this.returnWeapon();
               }
         }
      }
   }

   public void addAdditionalSaveData(CompoundTag var1) {
      super.addAdditionalSaveData(var1);
      var1.putByte("JadeState", this.getState());
   }

   public void readAdditionalSaveData(CompoundTag var1) {
      super.readAdditionalSaveData(var1);
      if (var1.getByte("JadeState") != 0) {
         this.entityData.set(STATE, (byte)1);
         this.stuckSince = 0;
      }
   }
}
