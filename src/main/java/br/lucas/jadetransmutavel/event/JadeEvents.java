package br.lucas.jadetransmutavel.event;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.block.MoonFlowerBlock;
import br.lucas.jadetransmutavel.combat.ComboCooldown;
import br.lucas.jadetransmutavel.entity.JadeLightBolt;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import br.lucas.jadetransmutavel.sound.JadeSounds;
import java.util.ArrayDeque;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

public final class JadeEvents {
   private static final String VEIN_ACTIVE = "JadeVeinActive";
   private static final String TRIDENT_LOCK = "JadeTridentLock";
   private static final String TRIDENT_SLOT = "JadeTridentSlot";
   private static final String DRAGON_FLIGHT = "JadeDragonFlight";

   @SubscribeEvent
   public void onLeftClickBlock(LeftClickBlock var1) {
      if (!var1.getLevel().isClientSide && var1.getAction() == Action.START) {
         Player var2 = var1.getEntity();
         ItemStack var3 = var2.getMainHandItem();
         if (var3.getItem() instanceof TransmutableItem) {
            BlockState var4 = var1.getLevel().getBlockState(var1.getPos());
            JadeSounds.playBlock(var1.getLevel(), var1.getPos(), var4, false);
            TransmutableItem.markActive(var3, var2.level());
         }
      }
   }

   @SubscribeEvent
   public void onBreak(BreakEvent var1) {
      Player var2 = var1.getPlayer();
      ItemStack var3 = var2.getMainHandItem();
      if (var3.getItem() instanceof TransmutableItem) {
         if (TransmutableItem.isTransforming(var3, var2.level())) {
            var1.setCanceled(true);
            var2.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
         } else {
            String var4 = TransmutableItem.getForm(var3);
            boolean var5 = var4.equals("pickaxe") && var1.getState().is(BlockTags.MINEABLE_WITH_PICKAXE)
               || var4.equals("axe") && var1.getState().is(BlockTags.MINEABLE_WITH_AXE)
               || var4.equals("shovel") && var1.getState().is(BlockTags.MINEABLE_WITH_SHOVEL);
            if (var5 && !TransmutableItem.hasCorrectTier(var3, var1.getState())) {
               var1.setCanceled(true);
               var2.displayClientMessage(Component.translatable("message.jadetransmutavel.tier_too_low"), true);
            } else {
               JadeSounds.playBlock(var2.level(), var1.getPos(), var1.getState(), true);
               if (var1.getLevel() instanceof ServerLevel var6
                  && pd(var2).getBoolean("JadeVeinMiner")
                  && !pd(var2).getBoolean("JadeVeinActive")
                  && var4.equals("pickaxe")
                  && TransmutableItem.getLevel(var3) >= 3
                  && var1.getState().is(BlockTags.MINEABLE_WITH_PICKAXE)) {
                  BlockPos var11 = var1.getPos().immutable();
                  Block var8 = var1.getState().getBlock();
                  ItemStack var9 = var3.copy();
                  int var10 = Math.min(48, 12 + TransmutableItem.getLevel(var3) * 6);
                  pd(var2).putBoolean("JadeVeinActive", true);
                  var6.getServer().execute(() -> this.veinMine(var6, var2, var11, var8, var9, var10));
               }
            }
         }
      }
   }

   private void veinMine(ServerLevel var1, Player var2, BlockPos var3, Block var4, ItemStack var5, int var6) {
      try {
         ArrayDeque var7 = new ArrayDeque();
         HashSet var8 = new HashSet();

         for (Direction var12 : Direction.values()) {
            var7.add(var3.relative(var12));
         }

         int var19 = 0;

         while (!var7.isEmpty() && var19 < var6 && var2.isAlive()) {
            BlockPos var20 = (BlockPos)var7.remove();
            if (var8.add(var20)) {
               BlockState var21 = var1.getBlockState(var20);
               if (!var21.isAir()
                  && var21.getBlock() == var4
                  && var21.is(BlockTags.MINEABLE_WITH_PICKAXE)
                  && TransmutableItem.hasCorrectTier(var5, var21)
                  && var1.destroyBlock(var20, true, var2)) {
                  var19++;

                  for (Direction var15 : Direction.values()) {
                     var7.add(var20.relative(var15));
                  }
               }
            }
         }
      } finally {
         pd(var2).putBoolean("JadeVeinActive", false);
      }
   }

   @SubscribeEvent
   public void onAttackEntity(AttackEntityEvent var1) {
      Player var2 = var1.getEntity();
      if (!var2.level().isClientSide) {
         ItemStack var3 = var2.getMainHandItem();
         if (var3.getItem() instanceof TransmutableItem) {
            if ("sword".equals(TransmutableItem.getForm(var3))) {
               if (!ComboCooldown.tryAcquire(var2)) {
                  var1.setCanceled(true);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onIncomingDamage(LivingIncomingDamageEvent var1) {
      if (var1.getSource().getDirectEntity() instanceof JadeLightBolt) {
         var1.getEntity().setRemainingFireTicks(Math.max(var1.getEntity().getRemainingFireTicks(), 100));
         var1.getEntity()
            .level()
            .addParticle(ParticleTypes.FLAME, var1.getEntity().getX(), var1.getEntity().getY() + 0.8, var1.getEntity().getZ(), 0.0, 0.025, 0.0);
      }

      if (var1.getEntity() instanceof Player var2 && var2.isUsingItem()) {
         ItemStack var8 = var2.getUseItem();
         if (var8.getItem() instanceof TransmutableItem
            && TransmutableItem.getForm(var8).equals("shield")
            && !var1.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
            && !var1.getSource().is(DamageTypeTags.BYPASSES_SHIELD)) {
            Vec3 var4 = var1.getSource().getSourcePosition();
            boolean var5 = true;
            if (var4 != null) {
               Vec3 var6 = var4.subtract(var2.position()).normalize();
               var5 = var2.getLookAngle().dot(var6) > 0.25;
            }

            if (var5) {
               var1.setCanceled(true);
               var2.level().playSound(null, var2.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.65F, 1.15F);
               return;
            }
         }
      }

      if (var1.getSource().getEntity() instanceof Player var9) {
         ItemStack var10 = var9.getMainHandItem();
         if (var10.getItem() instanceof TransmutableItem) {
            if (TransmutableItem.isTransforming(var10, var9.level())) {
               var1.setCanceled(true);
               return;
            }

            TransmutableItem.markActive(var10, var9.level());
         }
      }
   }

   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent var1) {
      LivingEntity var2 = var1.getEntity();
      if (!(var2 instanceof Player) && !var2.level().isClientSide) {
         BlockPos var3 = var2.blockPosition();

         label48:
         for (int var4 = -3; var4 <= 3; var4++) {
            for (int var5 = -2; var5 <= 1; var5++) {
               for (int var6 = -3; var6 <= 3; var6++) {
                  BlockPos var7 = var3.offset(var4, var5, var6);
                  if (var2.level().getBlockState(var7).is((Block)JadeTransmutavel.MOON_FLOWER.get())) {
                     var2.level().setBlock(var7, ((MoonFlowerBlock)JadeTransmutavel.BLOOD_FLOWER.get()).defaultBlockState(), 3);
                     if (var2.level() instanceof ServerLevel var8) {
                        var8.sendParticles(ParticleTypes.CRIMSON_SPORE, var7.getX() + 0.5, var7.getY() + 0.6, var7.getZ() + 0.5, 40, 0.4, 0.4, 0.4, 0.02);
                     }
                     break label48;
                  }
               }
            }
         }
      }

      if (var1.getSource().getEntity() instanceof Player var11) {
         ItemStack var12 = var11.getMainHandItem();
         if (var12.getItem() instanceof TransmutableItem && !var11.level().isClientSide) {
            TransmutableItem.markActive(var12, var11.level());
            if (TransmutableItem.getLevel(var12) >= 6) {
               TransmutableItem.recordKill(var12, var11);
               var11.displayClientMessage(Component.translatable("message.jadetransmutavel.kill_bonus", new Object[]{TransmutableItem.getKills(var12)}), true);
            }
         }
      }
   }

   @SubscribeEvent
   public void onCrafted(ItemCraftedEvent var1) {
      ItemStack var2 = var1.getCrafting();
      if (var2.is((Item)JadeTransmutavel.TRANSMUTABLE_HEART.get())) {
         Container var3 = var1.getInventory();
         if (var3.getContainerSize() >= 9) {
            Player var4 = var1.getEntity();
            ItemStack var5 = var3.getItem(4);
            if (var5.is((Item)JadeTransmutavel.GREEN_JADE.get())) {
               TransmutableItem.setLevel(var2, 0, var4);
               TransmutableItem.setForm(var2, "sword", var4);
               var4.displayClientMessage(Component.translatable("message.jadetransmutavel.created"), true);
            } else if (var5.is((Item)JadeTransmutavel.TRANSMUTABLE_HEART.get())) {
               int var6 = TransmutableItem.getLevel(var5);
               byte var7 = -1;

               for (int var11 : new int[]{0, 2, 6, 8}) {
                  ItemStack var12 = var3.getItem(var11);
                  if (var12.is(Items.COBBLESTONE)) {
                     var7 = 1;
                  } else if (var12.is(Items.COPPER_INGOT)) {
                     var7 = 2;
                  } else if (var12.is(Items.IRON_INGOT)) {
                     var7 = 3;
                  } else if (var12.is(Items.GOLD_INGOT)) {
                     var7 = 4;
                  } else if (var12.is(Items.DIAMOND)) {
                     var7 = 5;
                  } else if (var12.is(Items.NETHERITE_INGOT)) {
                     var7 = 6;
                  }
               }

               if (var7 != var6 + 1) {
                  var4.displayClientMessage(Component.translatable("message.jadetransmutavel.upgrade_invalid"), true);
               } else {
                  TransmutableItem.copyProgress(var5, var2, var4);
                  TransmutableItem.setLevel(var2, var7, var4);
                  var4.displayClientMessage(Component.translatable("message.jadetransmutavel.upgraded", new Object[]{var7 + 1}), true);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onPlayerTick(Post var1) {
      Player var2 = var1.getEntity();
      if (!var2.level().isClientSide) {
         if (pd(var2).getBoolean("JadeTridentLock")) {
            int var3 = pd(var2).getInt("JadeTridentSlot");
            if (var3 >= 0 && var3 < 9 && var2.getInventory().selected != var3) {
               var2.getInventory().selected = var3;
               long var4 = pd(var2).getLong("JadeTridentMessage");
               if (var2.level().getGameTime() - var4 >= 20L) {
                  pd(var2).putLong("JadeTridentMessage", var2.level().getGameTime());
                  var2.displayClientMessage(Component.translatable("message.jadetransmutavel.material_missing"), true);
               }
            }
         }

         boolean var6 = var2.getItemBySlot(EquipmentSlot.HEAD).is((Item)JadeTransmutavel.DRAGON_HELMET.get())
            && var2.getItemBySlot(EquipmentSlot.CHEST).is((Item)JadeTransmutavel.DRAGON_CHEST.get())
            && var2.getItemBySlot(EquipmentSlot.LEGS).is((Item)JadeTransmutavel.DRAGON_LEGS.get())
            && var2.getItemBySlot(EquipmentSlot.FEET).is((Item)JadeTransmutavel.DRAGON_BOOTS.get());
         if (var6 && !var2.getAbilities().mayfly) {
            var2.getAbilities().mayfly = true;
            pd(var2).putBoolean("JadeDragonFlight", true);
            var2.onUpdateAbilities();
         } else if (!var6 && pd(var2).getBoolean("JadeDragonFlight")) {
            var2.getAbilities().flying = false;
            var2.getAbilities().mayfly = false;
            pd(var2).putBoolean("JadeDragonFlight", false);
            var2.onUpdateAbilities();
         }

         this.moonTreePollen(var2);
         if (var6 && var2.isFallFlying() && var2.tickCount % 4 == 0) {
            var2.level()
               .addParticle(
                  ParticleTypes.END_ROD,
                  var2.getX(),
                  var2.getY() + 1.1,
                  var2.getZ(),
                  (var2.getRandom().nextDouble() - 0.5) * 0.08,
                  0.01,
                  (var2.getRandom().nextDouble() - 0.5) * 0.08
               );
         }
      }
   }

   private void moonTreePollen(Player var1) {
      if (var1.level() instanceof ServerLevel var2) {
         if (!var2.isDay() && var2.getMoonPhase() == 0) {
            if (var1.tickCount % 10 == 0) {
               BlockPos var10 = var1.blockPosition();

               for (int var4 = 0; var4 < 40; var4++) {
                  BlockPos var5 = var10.offset(var1.getRandom().nextInt(33) - 16, var1.getRandom().nextInt(17) - 8, var1.getRandom().nextInt(33) - 16);
                  if (var2.getBlockState(var5).is((Block)JadeTransmutavel.MOON_LEAVES.get())) {
                     var2.sendParticles(ParticleTypes.END_ROD, var5.getX() + 0.5, var5.getY() - 0.5, var5.getZ() + 0.5, 8, 1.6, 1.0, 1.6, 0.01);

                     for (int var6 = 0; var6 < 12; var6++) {
                        BlockPos var7 = var2.getHeightmapPos(
                           Types.MOTION_BLOCKING_NO_LEAVES, var5.offset(var1.getRandom().nextInt(15) - 7, 0, var1.getRandom().nextInt(15) - 7)
                        );
                        BlockState var8 = var2.getBlockState(var7);
                        if (!var8.is((Block)JadeTransmutavel.MOON_FLOWER.get()) && !var8.is((Block)JadeTransmutavel.BLOOD_FLOWER.get())) {
                           boolean var9 = var8.is(BlockTags.FLOWERS) || var8.is(Blocks.SHORT_GRASS) || var8.is(Blocks.TALL_GRASS) || var8.isAir();
                           if (var9) {
                              if (((MoonFlowerBlock)JadeTransmutavel.MOON_FLOWER.get()).defaultBlockState().canSurvive(var2, var7)) {
                                 var2.setBlock(var7, ((MoonFlowerBlock)JadeTransmutavel.MOON_FLOWER.get()).defaultBlockState(), 3);
                                 var2.sendParticles(ParticleTypes.END_ROD, var7.getX() + 0.5, var7.getY() + 0.7, var7.getZ() + 0.5, 16, 0.4, 0.5, 0.4, 0.02);
                              }

                              return;
                           }
                        }
                     }
                     break;
                  }
               }
            }
         }
      }
   }

   private int netheriteKills(Player var1) {
      int var2 = -1;

      for (ItemStack var4 : var1.getInventory().items) {
         if (var4.getItem() instanceof TransmutableItem && TransmutableItem.getLevel(var4) >= 6) {
            var2 = Math.max(var2, TransmutableItem.getKills(var4));
         }
      }

      ItemStack var5 = var1.getOffhandItem();
      if (var5.getItem() instanceof TransmutableItem && TransmutableItem.getLevel(var5) >= 6) {
         var2 = Math.max(var2, TransmutableItem.getKills(var5));
      }

      return var2;
   }

   @SubscribeEvent
   public void onLoginCleanup(PlayerLoggedInEvent var1) {
      if (var1.getEntity() instanceof ServerPlayer var2) {
         clearLegacyModifiers(var2);
      }
   }

   @SubscribeEvent
   public void onRespawnCleanup(PlayerRespawnEvent var1) {
      if (var1.getEntity() instanceof ServerPlayer var2) {
         clearLegacyModifiers(var2);
      }
   }

   private static void clearLegacyModifiers(ServerPlayer var0) {
      removeLegacy(var0, Attributes.MAX_HEALTH, "onyx_attr_vitality", "onyx_race_health");
      removeLegacy(var0, Attributes.ATTACK_DAMAGE, "onyx_attr_strength", "onyx_race_damage");
      removeLegacy(var0, Attributes.MOVEMENT_SPEED, "onyx_attr_agility", "onyx_race_speed", "onyx_race_goblin_night");
      removeLegacy(var0, Attributes.ATTACK_SPEED, "onyx_attr_flow", "onyx_race_attack_speed");
      removeLegacy(var0, Attributes.ARMOR, "onyx_race_armor");
      removeLegacy(var0, Attributes.SCALE, "onyx_race_scale");
      removeLegacy(var0, Attributes.LUCK, "onyx_race_luck");
      removeLegacy(var0, Attributes.MINING_EFFICIENCY, "onyx_race_mining");
      removeLegacy(var0, Attributes.KNOCKBACK_RESISTANCE, "onyx_race_knockback");
      removeLegacy(var0, Attributes.JUMP_STRENGTH, "onyx_race_jump");
      removeLegacy(var0, Attributes.STEP_HEIGHT, "onyx_race_step");
      removeLegacy(var0, Attributes.FALL_DAMAGE_MULTIPLIER, "onyx_race_fall");
      removeLegacy(var0, Attributes.ENTITY_INTERACTION_RANGE, "onyx_race_reach");
      CompoundTag var1 = pd(var0);

      for (String var5 : new String[]{
         "OnyxAttrInit",
         "OnyxAttrPoints",
         "OnyxAttrMaxLevel",
         "OnyxAttr_vitality",
         "OnyxAttr_strength",
         "OnyxAttr_agility",
         "OnyxAttr_flow",
         "OnyxRace",
         "OnyxRaceCosmetic",
         "OnyxRaceChosen"
      }) {
         var1.remove(var5);
      }

      var0.refreshDimensions();
      if (var0.getHealth() > var0.getMaxHealth()) {
         var0.setHealth(var0.getMaxHealth());
      }
   }

   private static void removeLegacy(ServerPlayer var0, Holder<Attribute> var1, String... var2) {
      AttributeInstance var3 = var0.getAttribute(var1);
      if (var3 != null) {
         for (String var7 : var2) {
            var3.removeModifier(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", var7));
         }
      }
   }

   private static CompoundTag pd(Player var0) {
      try {
         return (CompoundTag)var0.getClass().getMethod("getPersistentData").invoke(var0);
      } catch (ReflectiveOperationException var2) {
         throw new IllegalStateException("getPersistentData indisponível", var2);
      }
   }
}
