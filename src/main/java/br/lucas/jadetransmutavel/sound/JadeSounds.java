package br.lucas.jadetransmutavel.sound;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class JadeSounds {
   public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "jadetransmutavel");
   private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> EVENTS = new HashMap<>();
   private static final Map<String, String[]> GROUPS = new HashMap<>();

   private JadeSounds() {
   }

   private static void reg(String var0) {
      EVENTS.put(var0, SOUNDS.register(var0, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", var0))));
   }

   public static SoundEvent primary(String var0) {
      String[] var1 = GROUPS.get(var0);
      return var1 == null ? null : (SoundEvent)EVENTS.get(var1[0]).get();
   }

   private static void playGroup(Level var0, double var1, double var3, double var5, String var7, SoundSource var8, float var9) {
      if (!var0.isClientSide) {
         String[] var10 = GROUPS.get(var7);
         if (var10 != null) {
            for (String var14 : var10) {
               float var15 = 0.95F + var0.random.nextFloat() * 0.1F;
               var0.playSound(null, var1, var3, var5, (SoundEvent)EVENTS.get(var14).get(), var8, var9, var15);
            }
         }
      }
   }

   public static void playMob(Entity var0, String var1, String var2) {
      playGroup(var0.level(), var0.getX(), var0.getY() + var0.getBbHeight() * 0.5, var0.getZ(), "entity." + var1 + "." + var2, SoundSource.HOSTILE, 1.0F);
   }

   public static void playMobLayers(Entity var0, String var1, String var2) {
      Level var3 = var0.level();
      if (!var3.isClientSide) {
         String[] var4 = GROUPS.get("entity." + var1 + "." + var2);
         if (var4 != null) {
            for (int var5 = 1; var5 < var4.length; var5++) {
               float var6 = 0.95F + var3.random.nextFloat() * 0.1F;
               var3.playSound(
                  null,
                  var0.getX(),
                  var0.getY() + var0.getBbHeight() * 0.5,
                  var0.getZ(),
                  (SoundEvent)EVENTS.get(var4[var5]).get(),
                  SoundSource.HOSTILE,
                  1.0F,
                  var6
               );
            }
         }
      }
   }

   public static void playForm(Player var0, String var1, String var2) {
      playGroup(var0.level(), var0.getX(), var0.getY() + 1.0, var0.getZ(), "item.form." + var1 + "." + var2, SoundSource.PLAYERS, 0.9F);
   }

   public static void playBlock(Level var0, BlockPos var1, BlockState var2, boolean var3) {
      String var4;
      if (var2.is(BlockTags.LEAVES)) {
         var4 = "leaves";
      } else if (var2.is(Blocks.GLASS) || var2.is(BlockTags.IMPERMEABLE)) {
         var4 = "glass";
      } else if (var2.is(BlockTags.SNOW)) {
         var4 = "snow";
      } else if (var2.is(BlockTags.MINEABLE_WITH_AXE)) {
         var4 = "wood";
      } else if (var2.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
         var4 = "dirt";
      } else {
         var4 = "stone";
      }

      playGroup(var0, var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5, "block.jade." + var4 + (var3 ? "_break" : "_hit"), SoundSource.BLOCKS, 0.9F);
   }

   static {
      reg("entity.void_colossus.ambient_1");
      reg("entity.void_colossus.ambient_2");
      reg("entity.void_colossus.hurt_1");
      reg("entity.void_colossus.hurt_2");
      reg("entity.void_colossus.hurt_3");
      reg("entity.void_colossus.attack_1");
      reg("entity.void_colossus.attack_2");
      reg("entity.void_colossus.death_1");
      reg("entity.void_colossus.death_2");
      reg("entity.void_colossus.death_3");
      reg("entity.acid_devourer.ambient_1");
      reg("entity.acid_devourer.ambient_2");
      reg("entity.acid_devourer.hurt_1");
      reg("entity.acid_devourer.hurt_2");
      reg("entity.acid_devourer.hurt_3");
      reg("entity.acid_devourer.attack_1");
      reg("entity.acid_devourer.attack_2");
      reg("entity.acid_devourer.death_1");
      reg("entity.acid_devourer.death_2");
      reg("entity.acid_devourer.death_3");
      reg("entity.glacial_lament.ambient_1");
      reg("entity.glacial_lament.ambient_2");
      reg("entity.glacial_lament.hurt_1");
      reg("entity.glacial_lament.hurt_2");
      reg("entity.glacial_lament.hurt_3");
      reg("entity.glacial_lament.attack_1");
      reg("entity.glacial_lament.attack_2");
      reg("entity.glacial_lament.attack_3");
      reg("entity.glacial_lament.death_1");
      reg("entity.glacial_lament.death_2");
      reg("entity.glacial_lament.death_3");
      reg("entity.magma_hound.ambient_1");
      reg("entity.magma_hound.ambient_2");
      reg("entity.magma_hound.hurt_1");
      reg("entity.magma_hound.hurt_2");
      reg("entity.magma_hound.hurt_3");
      reg("entity.magma_hound.attack_1");
      reg("entity.magma_hound.attack_2");
      reg("entity.magma_hound.death_1");
      reg("entity.magma_hound.death_2");
      reg("entity.magma_hound.death_3");
      reg("entity.magma_pillar.ambient_1");
      reg("entity.magma_pillar.ambient_2");
      reg("entity.magma_pillar.hurt_1");
      reg("entity.magma_pillar.hurt_2");
      reg("entity.magma_pillar.hurt_3");
      reg("entity.magma_pillar.attack_1");
      reg("entity.magma_pillar.attack_2");
      reg("entity.magma_pillar.death_1");
      reg("entity.magma_pillar.death_2");
      reg("entity.magma_pillar.death_3");
      reg("entity.forest_spirit.ambient_1");
      reg("entity.forest_spirit.ambient_2");
      reg("entity.forest_spirit.ambient_3");
      reg("entity.forest_spirit.hurt_1");
      reg("entity.forest_spirit.hurt_2");
      reg("entity.forest_spirit.hurt_3");
      reg("entity.forest_spirit.attack_1");
      reg("entity.forest_spirit.attack_2");
      reg("entity.forest_spirit.attack_3");
      reg("entity.forest_spirit.death_1");
      reg("entity.forest_spirit.death_2");
      reg("entity.forest_spirit.death_3");
      reg("entity.forest_spirit.emerge_1");
      reg("entity.forest_spirit.emerge_2");
      reg("entity.forest_spirit.emerge_3");
      reg("item.form.sword.hit_1");
      reg("item.form.sword.hit_2");
      reg("item.form.sword.transform_1");
      reg("item.form.sword.transform_2");
      reg("item.form.sword.transform_3");
      reg("item.form.scythe.hit_1");
      reg("item.form.scythe.hit_2");
      reg("item.form.scythe.transform_1");
      reg("item.form.scythe.transform_2");
      reg("item.form.scythe.transform_3");
      reg("item.form.pickaxe.hit_1");
      reg("item.form.pickaxe.hit_2");
      reg("item.form.pickaxe.transform_1");
      reg("item.form.pickaxe.transform_2");
      reg("item.form.pickaxe.transform_3");
      reg("item.form.axe.hit_1");
      reg("item.form.axe.hit_2");
      reg("item.form.axe.transform_1");
      reg("item.form.axe.transform_2");
      reg("item.form.axe.transform_3");
      reg("item.form.shovel.hit_1");
      reg("item.form.shovel.hit_2");
      reg("item.form.shovel.transform_1");
      reg("item.form.shovel.transform_2");
      reg("item.form.shovel.transform_3");
      reg("item.form.bow.hit_1");
      reg("item.form.bow.hit_2");
      reg("item.form.bow.transform_1");
      reg("item.form.bow.transform_2");
      reg("item.form.bow.transform_3");
      reg("item.form.trident.hit_1");
      reg("item.form.trident.hit_2");
      reg("item.form.trident.transform_1");
      reg("item.form.trident.transform_2");
      reg("item.form.trident.transform_3");
      reg("item.form.spear.hit_1");
      reg("item.form.spear.hit_2");
      reg("item.form.spear.transform_1");
      reg("item.form.spear.transform_2");
      reg("item.form.spear.transform_3");
      reg("item.form.shield.hit_1");
      reg("item.form.shield.hit_2");
      reg("item.form.shield.transform_1");
      reg("item.form.shield.transform_2");
      reg("item.form.shield.transform_3");
      reg("block.jade.stone_hit_1");
      reg("block.jade.stone_hit_2");
      reg("block.jade.stone_break_1");
      reg("block.jade.stone_break_2");
      reg("block.jade.wood_hit_1");
      reg("block.jade.wood_hit_2");
      reg("block.jade.wood_break_1");
      reg("block.jade.dirt_hit_1");
      reg("block.jade.dirt_hit_2");
      reg("block.jade.dirt_break_1");
      reg("block.jade.dirt_break_2");
      reg("block.jade.glass_hit_1");
      reg("block.jade.glass_break_1");
      reg("block.jade.leaves_hit_1");
      reg("block.jade.leaves_break_1");
      reg("block.jade.snow_hit_1");
      reg("block.jade.snow_break_1");
      GROUPS.put("entity.void_colossus.ambient", new String[]{"entity.void_colossus.ambient_1", "entity.void_colossus.ambient_2"});
      GROUPS.put("entity.void_colossus.hurt", new String[]{"entity.void_colossus.hurt_1", "entity.void_colossus.hurt_2", "entity.void_colossus.hurt_3"});
      GROUPS.put("entity.void_colossus.attack", new String[]{"entity.void_colossus.attack_1", "entity.void_colossus.attack_2"});
      GROUPS.put("entity.void_colossus.death", new String[]{"entity.void_colossus.death_1", "entity.void_colossus.death_2", "entity.void_colossus.death_3"});
      GROUPS.put("entity.acid_devourer.ambient", new String[]{"entity.acid_devourer.ambient_1", "entity.acid_devourer.ambient_2"});
      GROUPS.put("entity.acid_devourer.hurt", new String[]{"entity.acid_devourer.hurt_1", "entity.acid_devourer.hurt_2", "entity.acid_devourer.hurt_3"});
      GROUPS.put("entity.acid_devourer.attack", new String[]{"entity.acid_devourer.attack_1", "entity.acid_devourer.attack_2"});
      GROUPS.put("entity.acid_devourer.death", new String[]{"entity.acid_devourer.death_1", "entity.acid_devourer.death_2", "entity.acid_devourer.death_3"});
      GROUPS.put("entity.glacial_lament.ambient", new String[]{"entity.glacial_lament.ambient_1", "entity.glacial_lament.ambient_2"});
      GROUPS.put("entity.glacial_lament.hurt", new String[]{"entity.glacial_lament.hurt_1", "entity.glacial_lament.hurt_2", "entity.glacial_lament.hurt_3"});
      GROUPS.put(
         "entity.glacial_lament.attack", new String[]{"entity.glacial_lament.attack_1", "entity.glacial_lament.attack_2", "entity.glacial_lament.attack_3"}
      );
      GROUPS.put("entity.glacial_lament.death", new String[]{"entity.glacial_lament.death_1", "entity.glacial_lament.death_2", "entity.glacial_lament.death_3"});
      GROUPS.put("entity.magma_hound.ambient", new String[]{"entity.magma_hound.ambient_1", "entity.magma_hound.ambient_2"});
      GROUPS.put("entity.magma_hound.hurt", new String[]{"entity.magma_hound.hurt_1", "entity.magma_hound.hurt_2", "entity.magma_hound.hurt_3"});
      GROUPS.put("entity.magma_hound.attack", new String[]{"entity.magma_hound.attack_1", "entity.magma_hound.attack_2"});
      GROUPS.put("entity.magma_hound.death", new String[]{"entity.magma_hound.death_1", "entity.magma_hound.death_2", "entity.magma_hound.death_3"});
      GROUPS.put("entity.magma_pillar.ambient", new String[]{"entity.magma_pillar.ambient_1", "entity.magma_pillar.ambient_2"});
      GROUPS.put("entity.magma_pillar.hurt", new String[]{"entity.magma_pillar.hurt_1", "entity.magma_pillar.hurt_2", "entity.magma_pillar.hurt_3"});
      GROUPS.put("entity.magma_pillar.attack", new String[]{"entity.magma_pillar.attack_1", "entity.magma_pillar.attack_2"});
      GROUPS.put("entity.magma_pillar.death", new String[]{"entity.magma_pillar.death_1", "entity.magma_pillar.death_2", "entity.magma_pillar.death_3"});
      GROUPS.put(
         "entity.forest_spirit.ambient", new String[]{"entity.forest_spirit.ambient_1", "entity.forest_spirit.ambient_2", "entity.forest_spirit.ambient_3"}
      );
      GROUPS.put("entity.forest_spirit.hurt", new String[]{"entity.forest_spirit.hurt_1", "entity.forest_spirit.hurt_2", "entity.forest_spirit.hurt_3"});
      GROUPS.put("entity.forest_spirit.attack", new String[]{"entity.forest_spirit.attack_1", "entity.forest_spirit.attack_2", "entity.forest_spirit.attack_3"});
      GROUPS.put("entity.forest_spirit.death", new String[]{"entity.forest_spirit.death_1", "entity.forest_spirit.death_2", "entity.forest_spirit.death_3"});
      GROUPS.put("entity.forest_spirit.emerge", new String[]{"entity.forest_spirit.emerge_1", "entity.forest_spirit.emerge_2", "entity.forest_spirit.emerge_3"});
      GROUPS.put("item.form.sword.hit", new String[]{"item.form.sword.hit_1", "item.form.sword.hit_2"});
      GROUPS.put("item.form.sword.transform", new String[]{"item.form.sword.transform_1", "item.form.sword.transform_2", "item.form.sword.transform_3"});
      GROUPS.put("item.form.scythe.hit", new String[]{"item.form.scythe.hit_1", "item.form.scythe.hit_2"});
      GROUPS.put("item.form.scythe.transform", new String[]{"item.form.scythe.transform_1", "item.form.scythe.transform_2", "item.form.scythe.transform_3"});
      GROUPS.put("item.form.pickaxe.hit", new String[]{"item.form.pickaxe.hit_1", "item.form.pickaxe.hit_2"});
      GROUPS.put("item.form.pickaxe.transform", new String[]{"item.form.pickaxe.transform_1", "item.form.pickaxe.transform_2", "item.form.pickaxe.transform_3"});
      GROUPS.put("item.form.axe.hit", new String[]{"item.form.axe.hit_1", "item.form.axe.hit_2"});
      GROUPS.put("item.form.axe.transform", new String[]{"item.form.axe.transform_1", "item.form.axe.transform_2", "item.form.axe.transform_3"});
      GROUPS.put("item.form.shovel.hit", new String[]{"item.form.shovel.hit_1", "item.form.shovel.hit_2"});
      GROUPS.put("item.form.shovel.transform", new String[]{"item.form.shovel.transform_1", "item.form.shovel.transform_2", "item.form.shovel.transform_3"});
      GROUPS.put("item.form.bow.hit", new String[]{"item.form.bow.hit_1", "item.form.bow.hit_2"});
      GROUPS.put("item.form.bow.transform", new String[]{"item.form.bow.transform_1", "item.form.bow.transform_2", "item.form.bow.transform_3"});
      GROUPS.put("item.form.trident.hit", new String[]{"item.form.trident.hit_1", "item.form.trident.hit_2"});
      GROUPS.put("item.form.trident.transform", new String[]{"item.form.trident.transform_1", "item.form.trident.transform_2", "item.form.trident.transform_3"});
      GROUPS.put("item.form.spear.hit", new String[]{"item.form.spear.hit_1", "item.form.spear.hit_2"});
      GROUPS.put("item.form.spear.transform", new String[]{"item.form.spear.transform_1", "item.form.spear.transform_2", "item.form.spear.transform_3"});
      GROUPS.put("item.form.shield.hit", new String[]{"item.form.shield.hit_1", "item.form.shield.hit_2"});
      GROUPS.put("item.form.shield.transform", new String[]{"item.form.shield.transform_1", "item.form.shield.transform_2", "item.form.shield.transform_3"});
      GROUPS.put("block.jade.stone_hit", new String[]{"block.jade.stone_hit_1", "block.jade.stone_hit_2"});
      GROUPS.put("block.jade.stone_break", new String[]{"block.jade.stone_break_1", "block.jade.stone_break_2"});
      GROUPS.put("block.jade.wood_hit", new String[]{"block.jade.wood_hit_1", "block.jade.wood_hit_2"});
      GROUPS.put("block.jade.wood_break", new String[]{"block.jade.wood_break_1"});
      GROUPS.put("block.jade.dirt_hit", new String[]{"block.jade.dirt_hit_1", "block.jade.dirt_hit_2"});
      GROUPS.put("block.jade.dirt_break", new String[]{"block.jade.dirt_break_1", "block.jade.dirt_break_2"});
      GROUPS.put("block.jade.glass_hit", new String[]{"block.jade.glass_hit_1"});
      GROUPS.put("block.jade.glass_break", new String[]{"block.jade.glass_break_1"});
      GROUPS.put("block.jade.leaves_hit", new String[]{"block.jade.leaves_hit_1"});
      GROUPS.put("block.jade.leaves_break", new String[]{"block.jade.leaves_break_1"});
      GROUPS.put("block.jade.snow_hit", new String[]{"block.jade.snow_hit_1"});
      GROUPS.put("block.jade.snow_break", new String[]{"block.jade.snow_break_1"});
   }
}
