package br.lucas.jadetransmutavel;

import br.lucas.jadetransmutavel.item.MoonshroomSoupItem;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import br.lucas.jadetransmutavel.network.JadeNetwork;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mod(JadeTransmutavel.MODID)
public final class JadeTransmutavel {
    public static final String MODID = "jadetransmutavel";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredBlock<RotatedPillarBlock> MOON_LOG = BLOCKS.register("moon_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .strength(2.8F).lightLevel(state -> 3)));
    public static final DeferredBlock<LeavesBlock> MOON_LEAVES = BLOCKS.register("moon_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AZALEA_LEAVES)
                    .strength(0.25F).randomTicks().noOcclusion().lightLevel(state -> 9)));
    public static final DeferredBlock<Block> MOONSHROOM = BLOCKS.register("moonshroom",
            () -> new MushroomBlock(
                    net.minecraft.resources.ResourceKey.create(Registries.CONFIGURED_FEATURE,
                            ResourceLocation.fromNamespaceAndPath("minecraft", "huge_brown_mushroom")),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_MUSHROOM).lightLevel(state -> 11)));
    public static final DeferredBlock<Block> GREEN_JADE_ORE = BLOCKS.register("green_jade_ore",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_EMERALD_ORE)
                    .strength(4.5F).requiresCorrectToolForDrops().lightLevel(state -> 4)));

    public static final DeferredItem<Item> GREEN_JADE = ITEMS.registerSimpleItem("green_jade");
    public static final DeferredItem<Item> MOON_SAP = ITEMS.registerSimpleItem("moon_sap");
    public static final DeferredItem<TransmutableItem> TRANSMUTABLE_HEART = ITEMS.register("transmutable_heart",
            () -> new TransmutableItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> MOON_LOG_ITEM = ITEMS.register("moon_log",
            () -> new BlockItem(MOON_LOG.get(), new Item.Properties()));
    public static final DeferredItem<Item> MOON_LEAVES_ITEM = ITEMS.register("moon_leaves",
            () -> new BlockItem(MOON_LEAVES.get(), new Item.Properties()));
    public static final DeferredItem<Item> MOONSHROOM_ITEM = ITEMS.register("moonshroom",
            () -> new BlockItem(MOONSHROOM.get(), new Item.Properties()));
    public static final DeferredItem<Item> GREEN_JADE_ORE_ITEM = ITEMS.register("green_jade_ore",
            () -> new BlockItem(GREEN_JADE_ORE.get(), new Item.Properties()));
    public static final DeferredItem<Item> MOONSHROOM_SOUP = ITEMS.register("moonshroom_soup",
            () -> new MoonshroomSoupItem(new Item.Properties().stacksTo(1)
                    .food(new net.minecraft.world.food.FoodProperties.Builder()
                            .nutrition(6).saturationModifier(0.75F)
                            .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                    net.minecraft.world.effect.MobEffects.NIGHT_VISION, 3600), 1.0F)
                            .build())));

    public static final DeferredItem<Item> JADE_TRIDENT_PROJECTILE = ITEMS.registerSimpleItem("jade_trident_projectile");
    public static final DeferredItem<Item> JADE_LIGHT_BOLT = ITEMS.registerSimpleItem("jade_light_bolt");
    public static final DeferredItem<Item> HOVERBOARD_DISPLAY = ITEMS.registerSimpleItem("hoverboard");

    public static final Map<String, DeferredItem<Item>> TEXTURE_PREVIEWS = new LinkedHashMap<>();
    private static final String[] PREVIEW_TIERS = {"moonwood", "stone", "copper", "iron", "gold", "diamond", "netherite"};
    private static final String[] PREVIEW_FORMS = {"sword", "scythe", "pickaxe", "axe", "shovel", "bow", "trident", "spear", "shield"};
    private static final String[] PREVIEW_STATES = {"active", "idle"};

    static {
        for (String tier : PREVIEW_TIERS) {
            for (String form : PREVIEW_FORMS) {
                for (String state : PREVIEW_STATES) {
                    String textureId = tier + "_" + form + "_" + state;
                    TEXTURE_PREVIEWS.put(textureId, ITEMS.register("texture_test_" + textureId,
                            () -> new Item(new Item.Properties())));
                }
            }
        }
        for (String textureId : List.of(
                "green_jade", "moon_sap", "moon_log", "moon_leaves", "moonshroom",
                "green_jade_ore", "moonshroom_soup", "dragon_wing_chestplate",
                "dragon_vine_leggings", "dragon_vine_boots", "dragon_wing_helmet",
                "hoverboard_chestplate", "hoverboard_leggings", "hoverboard_boots", "hoverboard_helmet",
                "basic_rose_helmet", "basic_rose_chestplate", "basic_rose_leggings", "basic_rose_boots",
                "hoverboard", "dragon_wings", "moon_log_top",
                "bow_charge_1", "bow_charge_2", "bow_charge_3",
                "basic_rose_layer_1", "basic_rose_layer_2",
                "dragon_vine_layer_1", "dragon_vine_layer_2",
                "hoverboard_vine_layer_1", "hoverboard_vine_layer_2",
                "jade_light_bolt", "jade_trident", "heart_transform")) {
            TEXTURE_PREVIEWS.put(textureId, ITEMS.register("texture_test_" + textureId,
                    () -> new Item(new Item.Properties())));
        }
    }

    private static ArmorMaterial armorMaterial(String texture, int helmet, int chest, int legs, int boots, float toughness) {
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.HELMET, helmet);
        defense.put(ArmorItem.Type.CHESTPLATE, chest);
        defense.put(ArmorItem.Type.LEGGINGS, legs);
        defense.put(ArmorItem.Type.BOOTS, boots);
        defense.put(ArmorItem.Type.BODY, 0);
        return new ArmorMaterial(defense, 20, SoundEvents.ARMOR_EQUIP_DIAMOND,
                () -> Ingredient.of(Items.DIAMOND),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(MODID, texture))),
                toughness, 0.08F);
    }

    public static final Holder<ArmorMaterial> BASIC_MATERIAL =
            Holder.direct(armorMaterial("basic_rose", 3, 6, 5, 3, 1.5F));
    public static final Holder<ArmorMaterial> DRAGON_MATERIAL =
            Holder.direct(armorMaterial("dragon_vine", 5, 8, 6, 4, 2.5F));
    public static final Holder<ArmorMaterial> HOVERBOARD_MATERIAL =
            Holder.direct(armorMaterial("hoverboard_vine", 3, 6, 5, 3, 2.0F));

    public static final DeferredItem<ArmorItem> BASIC_HELMET = ITEMS.register("basic_rose_helmet",
            () -> new ArmorItem(BASIC_MATERIAL, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(28))));
    public static final DeferredItem<ArmorItem> BASIC_CHEST = ITEMS.register("basic_rose_chestplate",
            () -> new ArmorItem(BASIC_MATERIAL, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(28))));
    public static final DeferredItem<ArmorItem> BASIC_LEGS = ITEMS.register("basic_rose_leggings",
            () -> new ArmorItem(BASIC_MATERIAL, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(28))));
    public static final DeferredItem<ArmorItem> BASIC_BOOTS = ITEMS.register("basic_rose_boots",
            () -> new ArmorItem(BASIC_MATERIAL, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(28))));

    public static final DeferredItem<ArmorItem> DRAGON_HELMET = ITEMS.register("dragon_wing_helmet",
            () -> new ArmorItem(DRAGON_MATERIAL, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(38))));
    public static final DeferredItem<ArmorItem> DRAGON_CHEST = ITEMS.register("dragon_wing_chestplate",
            () -> new ArmorItem(DRAGON_MATERIAL, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(38))));
    public static final DeferredItem<ArmorItem> DRAGON_LEGS = ITEMS.register("dragon_vine_leggings",
            () -> new ArmorItem(DRAGON_MATERIAL, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(38))));
    public static final DeferredItem<ArmorItem> DRAGON_BOOTS = ITEMS.register("dragon_vine_boots",
            () -> new ArmorItem(DRAGON_MATERIAL, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(38))));
    public static final DeferredItem<ArmorItem> BOARD_HELMET = ITEMS.register("hoverboard_helmet",
            () -> new ArmorItem(HOVERBOARD_MATERIAL, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(34))));
    public static final DeferredItem<ArmorItem> BOARD_CHEST = ITEMS.register("hoverboard_chestplate",
            () -> new ArmorItem(HOVERBOARD_MATERIAL, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(34))));
    public static final DeferredItem<ArmorItem> BOARD_LEGS = ITEMS.register("hoverboard_leggings",
            () -> new ArmorItem(HOVERBOARD_MATERIAL, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(34))));
    public static final DeferredItem<ArmorItem> BOARD_BOOTS = ITEMS.register("hoverboard_boots",
            () -> new ArmorItem(HOVERBOARD_MATERIAL, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(34))));

    public JadeTransmutavel(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
        TABS.register("jade_tab", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.jadetransmutavel"))
                .withTabsBefore(CreativeModeTabs.COMBAT)
                .icon(() -> TRANSMUTABLE_HEART.get().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    output.accept(TRANSMUTABLE_HEART.get());
                    output.accept(GREEN_JADE.get());
                    output.accept(MOON_SAP.get());
                    output.accept(MOON_LOG_ITEM.get());
                    output.accept(MOON_LEAVES_ITEM.get());
                    output.accept(MOONSHROOM_ITEM.get());
                    output.accept(GREEN_JADE_ORE_ITEM.get());
                    output.accept(MOONSHROOM_SOUP.get());
                    output.accept(JADE_LIGHT_BOLT.get());
                    output.accept(HOVERBOARD_DISPLAY.get());
                    output.accept(BASIC_HELMET.get());
                    output.accept(BASIC_CHEST.get());
                    output.accept(BASIC_LEGS.get());
                    output.accept(BASIC_BOOTS.get());
                    output.accept(DRAGON_HELMET.get());
                    output.accept(DRAGON_CHEST.get());
                    output.accept(DRAGON_LEGS.get());
                    output.accept(DRAGON_BOOTS.get());
                    output.accept(BOARD_HELMET.get());
                    output.accept(BOARD_CHEST.get());
                    output.accept(BOARD_LEGS.get());
                    output.accept(BOARD_BOOTS.get());
                }).build());
        TABS.register("jade_texture_tests", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.jadetransmutavel_texture_tests"))
                .withTabsBefore(CreativeModeTabs.COMBAT)
                .icon(() -> TEXTURE_PREVIEWS.values().iterator().next().get().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    TEXTURE_PREVIEWS.values().forEach(preview -> output.accept(preview.get()));
                    output.accept(JADE_TRIDENT_PROJECTILE.get());
                }).build());
        modBus.addListener(JadeNetwork::register);
        NeoForge.EVENT_BUS.register(new br.lucas.jadetransmutavel.event.JadeEvents());
    }
}
