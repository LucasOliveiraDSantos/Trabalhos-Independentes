package br.lucas.jadetransmutavel;

import br.lucas.jadetransmutavel.block.MoonFlowerBlock;
import br.lucas.jadetransmutavel.block.MoonLeavesBlock;
import br.lucas.jadetransmutavel.block.MoonSaplingBlock;
import br.lucas.jadetransmutavel.entity.ElementalMob;
import br.lucas.jadetransmutavel.entity.JadeLightBolt;
import br.lucas.jadetransmutavel.entity.JadeThrownTrident;
import br.lucas.jadetransmutavel.entity.StoneJadeGuardian;
import br.lucas.jadetransmutavel.event.JadeEvents;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import br.lucas.jadetransmutavel.network.JadeNetwork;
import br.lucas.jadetransmutavel.sound.JadeSounds;
import br.lucas.jadetransmutavel.worldgen.MoonTreesRegion;
import br.lucas.jadetransmutavel.worldgen.NoMoonVillagePlacement;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.CreativeModeTab.Row;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
import net.neoforged.neoforge.registries.DeferredRegister.Items;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;
import terrablender.api.SurfaceRuleManager.RuleCategory;

@Mod("jadetransmutavel")
public final class JadeTransmutavel {
   public static final String MODID = "jadetransmutavel";
   public static final Blocks BLOCKS = DeferredRegister.createBlocks("jadetransmutavel");
   public static final Items ITEMS = DeferredRegister.createItems("jadetransmutavel");
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "jadetransmutavel");
   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "jadetransmutavel");
   public static final DeferredRegister<StructurePlacementType<?>> STRUCTURE_PLACEMENTS = DeferredRegister.create(
      Registries.STRUCTURE_PLACEMENT, "jadetransmutavel"
   );
   public static final DeferredHolder<EntityType<?>, EntityType<JadeThrownTrident>> THROWN_WEAPON = ENTITIES.register(
      "thrown_weapon",
      () -> Builder.of(JadeThrownTrident::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(10).build("thrown_weapon")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<JadeLightBolt>> LIGHT_BOLT_ENTITY = ENTITIES.register(
      "light_bolt", () -> Builder.of(JadeLightBolt::new, MobCategory.MISC).sized(0.35F, 0.35F).clientTrackingRange(8).updateInterval(10).build("light_bolt")
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StoneJadeGuardian>> STONE_JADE_GUARDIAN = ENTITIES.register(
      "stone_jade_guardian",
      () -> Builder.of(StoneJadeGuardian::new, MobCategory.MONSTER).sized(3.9F, 11.8F).clientTrackingRange(16).build("stone_jade_guardian")
   );
   public static final DeferredItem<DeferredSpawnEggItem> STONE_JADE_GUARDIAN_EGG = ITEMS.register(
      "stone_jade_guardian_spawn_egg", () -> new DeferredSpawnEggItem(STONE_JADE_GUARDIAN, 15266542, 6142794, new Properties())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ElementalMob>> VOID_COLOSSUS = ENTITIES.register(
      "void_colossus",
      () -> Builder.of((var0, var1) -> new ElementalMob(var0, var1, ElementalMob.Variant.VOID_COLOSSUS), MobCategory.MONSTER)
         .sized(0.95F, 2.05F)
         .clientTrackingRange(10)
         .build("void_colossus")
   );
   public static final DeferredItem<DeferredSpawnEggItem> VOID_COLOSSUS_EGG = ITEMS.register(
      "void_colossus_spawn_egg", () -> new DeferredSpawnEggItem(VOID_COLOSSUS, 2366000, 12845311, new Properties())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ElementalMob>> ACID_DEVOURER = ENTITIES.register(
      "acid_devourer",
      () -> Builder.of((var0, var1) -> new ElementalMob(var0, var1, ElementalMob.Variant.ACID_DEVOURER), MobCategory.MONSTER)
         .sized(0.95F, 2.05F)
         .clientTrackingRange(10)
         .build("acid_devourer")
   );
   public static final DeferredItem<DeferredSpawnEggItem> ACID_DEVOURER_EGG = ITEMS.register(
      "acid_devourer_spawn_egg", () -> new DeferredSpawnEggItem(ACID_DEVOURER, 3027737, 9240340, new Properties())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ElementalMob>> GLACIAL_LAMENT = ENTITIES.register(
      "glacial_lament",
      () -> Builder.of((var0, var1) -> new ElementalMob(var0, var1, ElementalMob.Variant.GLACIAL_LAMENT), MobCategory.MONSTER)
         .sized(0.95F, 2.1F)
         .clientTrackingRange(10)
         .build("glacial_lament")
   );
   public static final DeferredItem<DeferredSpawnEggItem> GLACIAL_LAMENT_EGG = ITEMS.register(
      "glacial_lament_spawn_egg", () -> new DeferredSpawnEggItem(GLACIAL_LAMENT, 10475754, 16722474, new Properties())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ElementalMob>> MAGMA_HOUND = ENTITIES.register(
      "magma_hound",
      () -> Builder.of((var0, var1) -> new ElementalMob(var0, var1, ElementalMob.Variant.MAGMA_HOUND), MobCategory.MONSTER)
         .sized(0.75F, 1.25F)
         .clientTrackingRange(10)
         .build("magma_hound")
   );
   public static final DeferredItem<DeferredSpawnEggItem> MAGMA_HOUND_EGG = ITEMS.register(
      "magma_hound_spawn_egg", () -> new DeferredSpawnEggItem(MAGMA_HOUND, 2759204, 16742912, new Properties())
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ElementalMob>> MAGMA_PILLAR = ENTITIES.register(
      "magma_pillar",
      () -> Builder.of((var0, var1) -> new ElementalMob(var0, var1, ElementalMob.Variant.MAGMA_PILLAR), MobCategory.MONSTER)
         .sized(0.9F, 2.2F)
         .clientTrackingRange(10)
         .build("magma_pillar")
   );
   public static final DeferredItem<DeferredSpawnEggItem> MAGMA_PILLAR_EGG = ITEMS.register(
      "magma_pillar_spawn_egg", () -> new DeferredSpawnEggItem(MAGMA_PILLAR, 3352110, 16761856, new Properties())
   );
   public static final DeferredBlock<RotatedPillarBlock> MOON_LOG = BLOCKS.register(
      "moon_log",
      () -> new RotatedPillarBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OAK_LOG)
            .strength(2.8F)
            .lightLevel(var0 -> 3)
      )
   );
   public static final DeferredBlock<MoonLeavesBlock> MOON_LEAVES = BLOCKS.register(
      "moon_leaves",
      () -> new MoonLeavesBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.AZALEA_LEAVES)
            .strength(0.25F)
            .randomTicks()
            .noOcclusion()
            .lightLevel(var0 -> 9)
      )
   );
   public static final DeferredBlock<Block> BOTTLED_MOON_FLOWER_BLOCK = BLOCKS.register(
      "bottled_moon_flower",
      () -> new Block(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.GLASS)
            .noOcclusion()
            .lightLevel(var0 -> 14)
      )
   );
   public static final DeferredItem<Item> BOTTLED_MOON_FLOWER = ITEMS.register(
      "bottled_moon_flower", () -> new BlockItem((Block)BOTTLED_MOON_FLOWER_BLOCK.get(), new Properties())
   );
   public static final DeferredBlock<MoonSaplingBlock> MOON_SAPLING = BLOCKS.register(
      "moon_sapling",
      () -> new MoonSaplingBlock(
         new TreeGrower(
            "jadetransmutavel:moon_tree",
            Optional.empty(),
            Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "moon_tree"))),
            Optional.empty()
         ),
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OAK_SAPLING)
            .noOcclusion()
            .lightLevel(var0 -> 6)
      )
   );
   public static final DeferredItem<Item> MOON_SAPLING_ITEM = ITEMS.register("moon_sapling", () -> new BlockItem((Block)MOON_SAPLING.get(), new Properties()));
   public static final DeferredItem<Item> BOTTLED_BLOOD_ROSE = ITEMS.registerSimpleItem("bottled_blood_rose");
   public static final DeferredBlock<MoonFlowerBlock> MOON_FLOWER = BLOCKS.register(
      "moon_flower",
      () -> new MoonFlowerBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.POPPY)
            .randomTicks()
            .noOcclusion()
            .sound(SoundType.GRASS)
            .lightLevel(var0 -> 10),
         BOTTLED_MOON_FLOWER::get,
         true
      )
   );
   public static final DeferredBlock<MoonFlowerBlock> BLOOD_FLOWER = BLOCKS.register(
      "blood_flower",
      () -> new MoonFlowerBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.WITHER_ROSE)
            .randomTicks()
            .noOcclusion()
            .sound(SoundType.GRASS)
            .lightLevel(var0 -> 6),
         BOTTLED_BLOOD_ROSE::get,
         false
      )
   );
   public static final DeferredBlock<Block> MOON_BLOCK = BLOCKS.register(
      "moon_block",
      () -> new Block(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.END_STONE)
            .strength(1.2F)
            .lightLevel(var0 -> 5)
      )
   );
   public static final DeferredItem<Item> MOON_BLOCK_ITEM = ITEMS.register("moon_block", () -> new BlockItem((Block)MOON_BLOCK.get(), new Properties()));
   public static final DeferredBlock<Block> BLACK_MOON_STONE = BLOCKS.register(
      "black_moon_stone",
      () -> new Block(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OBSIDIAN)
            .strength(3.0F)
            .lightLevel(var0 -> 3)
      )
   );
   public static final DeferredItem<Item> BLACK_MOON_STONE_ITEM = ITEMS.register(
      "black_moon_stone", () -> new BlockItem((Block)BLACK_MOON_STONE.get(), new Properties())
   );
   public static final DeferredItem<Item> GREEN_JADE = ITEMS.registerSimpleItem("green_jade");
   public static final DeferredItem<Item> MOON_SAP = ITEMS.registerSimpleItem("moon_sap");
   public static final DeferredItem<TransmutableItem> TRANSMUTABLE_HEART = ITEMS.register(
      "transmutable_heart", () -> new TransmutableItem(new Properties().stacksTo(1))
   );
   public static final DeferredItem<Item> MOON_LOG_ITEM = ITEMS.register("moon_log", () -> new BlockItem((Block)MOON_LOG.get(), new Properties()));
   public static final DeferredItem<Item> MOON_LEAVES_ITEM = ITEMS.register("moon_leaves", () -> new BlockItem((Block)MOON_LEAVES.get(), new Properties()));
   public static final DeferredItem<Item> JADE_TRIDENT_PROJECTILE = ITEMS.registerSimpleItem("jade_trident_projectile");
   public static final DeferredItem<Item> JADE_LIGHT_BOLT = ITEMS.registerSimpleItem("jade_light_bolt");
   public static final Holder<ArmorMaterial> BASIC_MATERIAL = Holder.direct(armorMaterial("basic_rose", 3, 6, 5, 3, 1.5F));
   public static final Holder<ArmorMaterial> DRAGON_MATERIAL = Holder.direct(armorMaterial("dragon_vine", 5, 8, 6, 4, 2.5F));
   public static final DeferredItem<ArmorItem> BASIC_HELMET = ITEMS.register(
      "basic_rose_helmet", () -> new ArmorItem(BASIC_MATERIAL, Type.HELMET, new Properties().durability(Type.HELMET.getDurability(28)))
   );
   public static final DeferredItem<ArmorItem> BASIC_CHEST = ITEMS.register(
      "basic_rose_chestplate", () -> new ArmorItem(BASIC_MATERIAL, Type.CHESTPLATE, new Properties().durability(Type.CHESTPLATE.getDurability(28)))
   );
   public static final DeferredItem<ArmorItem> BASIC_LEGS = ITEMS.register(
      "basic_rose_leggings", () -> new ArmorItem(BASIC_MATERIAL, Type.LEGGINGS, new Properties().durability(Type.LEGGINGS.getDurability(28)))
   );
   public static final DeferredItem<ArmorItem> BASIC_BOOTS = ITEMS.register(
      "basic_rose_boots", () -> new ArmorItem(BASIC_MATERIAL, Type.BOOTS, new Properties().durability(Type.BOOTS.getDurability(28)))
   );
   public static final DeferredItem<ArmorItem> DRAGON_HELMET = ITEMS.register(
      "dragon_wing_helmet", () -> new ArmorItem(DRAGON_MATERIAL, Type.HELMET, new Properties().durability(Type.HELMET.getDurability(38)))
   );
   public static final DeferredItem<ArmorItem> DRAGON_CHEST = ITEMS.register(
      "dragon_wing_chestplate", () -> new ArmorItem(DRAGON_MATERIAL, Type.CHESTPLATE, new Properties().durability(Type.CHESTPLATE.getDurability(38)))
   );
   public static final DeferredItem<ArmorItem> DRAGON_LEGS = ITEMS.register(
      "dragon_vine_leggings", () -> new ArmorItem(DRAGON_MATERIAL, Type.LEGGINGS, new Properties().durability(Type.LEGGINGS.getDurability(38)))
   );
   public static final DeferredItem<ArmorItem> DRAGON_BOOTS = ITEMS.register(
      "dragon_vine_boots", () -> new ArmorItem(DRAGON_MATERIAL, Type.BOOTS, new Properties().durability(Type.BOOTS.getDurability(38)))
   );

   private static ArmorMaterial armorMaterial(String var0, int var1, int var2, int var3, int var4, float var5) {
      EnumMap var6 = new EnumMap(Type.class);
      var6.put(Type.HELMET, var1);
      var6.put(Type.CHESTPLATE, var2);
      var6.put(Type.LEGGINGS, var3);
      var6.put(Type.BOOTS, var4);
      var6.put(Type.BODY, 0);
      return new ArmorMaterial(
         var6,
         20,
         SoundEvents.ARMOR_EQUIP_DIAMOND,
         () -> Ingredient.of(new ItemLike[]{net.minecraft.world.item.Items.DIAMOND}),
         List.of(new Layer(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", var0))),
         var5,
         0.08F
      );
   }

   public JadeTransmutavel(IEventBus var1) {
      STRUCTURE_PLACEMENTS.register("no_moon_village", () -> NoMoonVillagePlacement.TYPE);
      STRUCTURE_PLACEMENTS.register(var1);
      BLOCKS.register(var1);
      ITEMS.register(var1);
      ENTITIES.register(var1);
      TABS.register(var1);
      JadeSounds.SOUNDS.register(var1);
      TABS.register(
         "jade_tab",
         () -> CreativeModeTab.builder(Row.TOP, 0)
            .title(Component.translatable("itemGroup.jadetransmutavel"))
            .icon(() -> ((TransmutableItem)TRANSMUTABLE_HEART.get()).getDefaultInstance())
            .displayItems((var0, var1x) -> {
               var1x.accept((ItemLike)TRANSMUTABLE_HEART.get());
               var1x.accept((ItemLike)GREEN_JADE.get());
               var1x.accept((ItemLike)MOON_BLOCK_ITEM.get());
               var1x.accept((ItemLike)BLACK_MOON_STONE_ITEM.get());
               var1x.accept((ItemLike)MOON_LOG_ITEM.get());
               var1x.accept((ItemLike)MOON_LEAVES_ITEM.get());
               var1x.accept((ItemLike)BASIC_HELMET.get());
               var1x.accept((ItemLike)BASIC_CHEST.get());
               var1x.accept((ItemLike)BASIC_LEGS.get());
               var1x.accept((ItemLike)BASIC_BOOTS.get());
               var1x.accept((ItemLike)DRAGON_HELMET.get());
               var1x.accept((ItemLike)DRAGON_CHEST.get());
               var1x.accept((ItemLike)DRAGON_LEGS.get());
               var1x.accept((ItemLike)DRAGON_BOOTS.get());
               var1x.accept((ItemLike)BOTTLED_MOON_FLOWER.get());
               var1x.accept((ItemLike)BOTTLED_BLOOD_ROSE.get());
               var1x.accept((ItemLike)MOON_SAPLING_ITEM.get());
               var1x.accept((ItemLike)STONE_JADE_GUARDIAN_EGG.get());
               var1x.accept((ItemLike)VOID_COLOSSUS_EGG.get());
               var1x.accept((ItemLike)ACID_DEVOURER_EGG.get());
               var1x.accept((ItemLike)GLACIAL_LAMENT_EGG.get());
               var1x.accept((ItemLike)MAGMA_HOUND_EGG.get());
               var1x.accept((ItemLike)MAGMA_PILLAR_EGG.get());
            })
            .build()
      );
      Regions.register(new MoonTreesRegion());
      var1.addListener(
         FMLCommonSetupEvent.class,
         var0 -> var0.enqueueWork(
            () -> SurfaceRuleManager.addSurfaceRules(
               RuleCategory.OVERWORLD,
               "jadetransmutavel",
               SurfaceRules.ifTrue(
                  SurfaceRules.isBiome(new ResourceKey[]{MoonTreesRegion.MOON_TREES}),
                  SurfaceRules.sequence(
                     new RuleSource[]{
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.state(((Block)MOON_BLOCK.get()).defaultBlockState())),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.state(((Block)BLACK_MOON_STONE.get()).defaultBlockState())),
                        SurfaceRules.ifTrue(SurfaceRules.DEEP_UNDER_FLOOR, SurfaceRules.state(((Block)BLACK_MOON_STONE.get()).defaultBlockState()))
                     }
                  )
               )
            )
         )
      );
      var1.addListener(JadeNetwork::register);
      var1.addListener(EntityAttributeCreationEvent.class, var0 -> {
         var0.put((EntityType)STONE_JADE_GUARDIAN.get(), StoneJadeGuardian.createAttributes().build());
         var0.put((EntityType)VOID_COLOSSUS.get(), ElementalMob.createAttributes(ElementalMob.Variant.VOID_COLOSSUS).build());
         var0.put((EntityType)ACID_DEVOURER.get(), ElementalMob.createAttributes(ElementalMob.Variant.ACID_DEVOURER).build());
         var0.put((EntityType)GLACIAL_LAMENT.get(), ElementalMob.createAttributes(ElementalMob.Variant.GLACIAL_LAMENT).build());
         var0.put((EntityType)MAGMA_HOUND.get(), ElementalMob.createAttributes(ElementalMob.Variant.MAGMA_HOUND).build());
         var0.put((EntityType)MAGMA_PILLAR.get(), ElementalMob.createAttributes(ElementalMob.Variant.MAGMA_PILLAR).build());
      });
      NeoForge.EVENT_BUS.register(new JadeEvents());
   }
}
