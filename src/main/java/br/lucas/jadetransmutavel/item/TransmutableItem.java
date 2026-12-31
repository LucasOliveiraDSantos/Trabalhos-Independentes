package br.lucas.jadetransmutavel.item;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.entity.JadeLightBolt;
import br.lucas.jadetransmutavel.entity.JadeThrownTrident;
import br.lucas.jadetransmutavel.sound.JadeSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Tool.Rule;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class TransmutableItem extends Item {
   public static final String LEVEL = "JadeLevel";
   public static final String FORM = "JadeForm";
   public static final String KILLS = "JadeKills";
   public static final String LAST_ACTION = "JadeLastAction";
   public static final String TRANSFORM_UNTIL = "JadeTransformUntil";
   public static final String VISUAL_MODEL = "JadeVisualModel";
   public static final String ARMOR_MODE = "JadeArmorMode";
   private static final String[] ARMOR_MODES = new String[]{"basic", "dragon"};
   public static final String[] FORMS = new String[]{"sword", "scythe", "pickaxe", "axe", "shovel", "bow", "trident", "spear", "shield"};
   private static final String[] LEVEL_NAMES = new String[]{"Madeira Lunar", "Pedra", "Cobre", "Ferro", "Ouro", "Diamante", "Netherite"};
   public static final int TRANSFORM_MODEL = 9000;

   public TransmutableItem(Properties var1) {
      super(var1);
   }

   private static CompoundTag tag(ItemStack var0) {
      return ((CustomData)var0.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
   }

   private static void save(ItemStack var0, CompoundTag var1) {
      var0.set(DataComponents.CUSTOM_DATA, CustomData.of(var1));
   }

   public static int getLevel(ItemStack var0) {
      return Math.max(0, Math.min(6, tag(var0).getInt("JadeLevel")));
   }

   public static int getKills(ItemStack var0) {
      return Math.max(0, tag(var0).getInt("JadeKills"));
   }

   public static String getForm(ItemStack var0) {
      String var1 = tag(var0).getString("JadeForm");

      for (String var5 : FORMS) {
         if (var5.equals(var1)) {
            return var1;
         }
      }

      return "sword";
   }

   public static String getArmorMode(ItemStack var0) {
      int var1 = Math.max(0, Math.min(ARMOR_MODES.length - 1, tag(var0).getInt("JadeArmorMode")));
      return ARMOR_MODES[var1];
   }

   public static void cycleArmorMode(ItemStack var0, Player var1) {
      if (isTransforming(var0, var1.level())) {
         var1.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
      } else {
         CompoundTag var2 = tag(var0);
         int var3 = Math.floorMod(var2.getInt("JadeArmorMode"), ARMOR_MODES.length);
         if (!isModeEquipped(var1, ARMOR_MODES[var3])) {
            var2.putLong("JadeLastAction", var1.level().getGameTime());
            save(var0, var2);
            equipArmorMode(var1, ARMOR_MODES[var3]);
            updateVisual(var0, var1.level());
         } else {
            int var4 = (var3 + 1) % ARMOR_MODES.length;
            var2.putInt("JadeArmorMode", var4);
            var2.putLong("JadeLastAction", var1.level().getGameTime());
            save(var0, var2);
            equipArmorMode(var1, ARMOR_MODES[var4]);
            updateVisual(var0, var1.level());
         }
      }
   }

   public static void selectArmorMode(ItemStack var0, Player var1, String var2) {
      if (!"none".equals(var2) && !isModeEquipped(var1, var2)) {
         int var3 = "dragon".equals(var2) ? 1 : 0;
         if (isTransforming(var0, var1.level())) {
            var1.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
         } else {
            CompoundTag var4 = tag(var0);
            var4.putInt("JadeArmorMode", var3);
            var4.putLong("JadeLastAction", var1.level().getGameTime());
            save(var0, var4);
            equipArmorMode(var1, ARMOR_MODES[var3]);
            updateVisual(var0, var1.level());
         }
      } else {
         unequipArmor(var1);
      }
   }

   public static boolean isModeEquipped(Player var0, String var1) {
      return switch (var1) {
         case "dragon" -> var0.getItemBySlot(EquipmentSlot.HEAD).is((Item)JadeTransmutavel.DRAGON_HELMET.get())
            && var0.getItemBySlot(EquipmentSlot.CHEST).is((Item)JadeTransmutavel.DRAGON_CHEST.get())
            && var0.getItemBySlot(EquipmentSlot.LEGS).is((Item)JadeTransmutavel.DRAGON_LEGS.get())
            && var0.getItemBySlot(EquipmentSlot.FEET).is((Item)JadeTransmutavel.DRAGON_BOOTS.get());
         default -> var0.getItemBySlot(EquipmentSlot.HEAD).is((Item)JadeTransmutavel.BASIC_HELMET.get())
            && var0.getItemBySlot(EquipmentSlot.CHEST).is((Item)JadeTransmutavel.BASIC_CHEST.get())
            && var0.getItemBySlot(EquipmentSlot.LEGS).is((Item)JadeTransmutavel.BASIC_LEGS.get())
            && var0.getItemBySlot(EquipmentSlot.FEET).is((Item)JadeTransmutavel.BASIC_BOOTS.get());
      };
   }

   private static void unequipArmor(Player var0) {
      for (EquipmentSlot var4 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         if (isModArmor(var0.getItemBySlot(var4))) {
            var0.setItemSlot(var4, ItemStack.EMPTY);
         }
      }

      for (int var5 = 0; var5 < var0.getInventory().getContainerSize(); var5++) {
         if (isModArmor(var0.getInventory().getItem(var5))) {
            var0.getInventory().setItem(var5, ItemStack.EMPTY);
         }
      }

      var0.displayClientMessage(Component.translatable("message.jadetransmutavel.armor_off"), true);
   }

   private static void equipArmorMode(Player var0, String var1) {
      byte var4 = -1;
      switch (var1.hashCode()) {
         case -1323778541:
            if (var1.equals("dragon")) {
               var4 = 0;
            }
         default:
            ItemStack[] var2 = switch (var4) {
               case 0 -> new ItemStack[]{
                  new ItemStack((ItemLike)JadeTransmutavel.DRAGON_HELMET.get()),
                  new ItemStack((ItemLike)JadeTransmutavel.DRAGON_CHEST.get()),
                  new ItemStack((ItemLike)JadeTransmutavel.DRAGON_LEGS.get()),
                  new ItemStack((ItemLike)JadeTransmutavel.DRAGON_BOOTS.get())
               };
               default -> new ItemStack[]{
                  new ItemStack((ItemLike)JadeTransmutavel.BASIC_HELMET.get()),
                  new ItemStack((ItemLike)JadeTransmutavel.BASIC_CHEST.get()),
                  new ItemStack((ItemLike)JadeTransmutavel.BASIC_LEGS.get()),
                  new ItemStack((ItemLike)JadeTransmutavel.BASIC_BOOTS.get())
               };
            };
            EquipmentSlot[] var3 = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

            for (int var7 = 0; var7 < var0.getInventory().getContainerSize(); var7++) {
               if (isModArmor(var0.getInventory().getItem(var7))) {
                  var0.getInventory().setItem(var7, ItemStack.EMPTY);
               }
            }

            for (int var8 = 0; var8 < var3.length; var8++) {
               ItemStack var5 = var0.getItemBySlot(var3[var8]);
               if (!var5.isEmpty() && !isModArmor(var5)) {
                  ItemStack var6 = var5.copy();
                  var0.setItemSlot(var3[var8], ItemStack.EMPTY);
                  if (!var0.getInventory().add(var6)) {
                     var0.drop(var6, false);
                  }
               }

               var0.setItemSlot(var3[var8], var2[var8]);
            }

            var0.displayClientMessage(
               Component.translatable("message.jadetransmutavel.armor_equipped", new Object[]{Component.translatable("armor_mode.jadetransmutavel." + var1)}),
               true
            );
            transformationEffect(var0, var1);
      }
   }

   private static void transformationEffect(Player var0, String var1) {
      if (var0.level() instanceof ServerLevel var2) {
         double var20 = var0.getX();
         double var5 = var0.getY();
         double var7 = var0.getZ();

         for (int var9 = 0; var9 < 90; var9++) {
            double var10 = var9 * 0.55;
            double var12 = 0.85 - var9 * 0.005;
            double var14 = var20 + Math.cos(var10) * var12;
            double var16 = var7 + Math.sin(var10) * var12;
            double var18 = var5 + var9 * 0.028;
            var2.sendParticles(ParticleTypes.CHERRY_LEAVES, var14, var18, var16, 1, 0.02, 0.02, 0.02, 0.0);
            if (var9 % 2 == 0) {
               var2.sendParticles("dragon".equals(var1) ? ParticleTypes.FLAME : ParticleTypes.END_ROD, var14, var18, var16, 1, 0.02, 0.05, 0.02, 0.01);
            }

            if (var9 % 3 == 0) {
               var2.sendParticles(ParticleTypes.FALLING_LAVA, var20, var5 + 1.0, var7, 1, 0.45, 0.8, 0.45, 0.0);
            }
         }

         var2.sendParticles(ParticleTypes.EXPLOSION, var20, var5 + 1.0, var7, 2, 0.2, 0.2, 0.2, 0.0);
         var2.playSound(null, var20, var5, var7, SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.9F, "dragon".equals(var1) ? 0.75F : 1.15F);
         var2.playSound(null, var20, var5, var7, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.7F, 1.2F);
      }
   }

   private static boolean isModArmor(ItemStack var0) {
      return var0.is((Item)JadeTransmutavel.BASIC_HELMET.get())
         || var0.is((Item)JadeTransmutavel.BASIC_CHEST.get())
         || var0.is((Item)JadeTransmutavel.BASIC_LEGS.get())
         || var0.is((Item)JadeTransmutavel.BASIC_BOOTS.get())
         || var0.is((Item)JadeTransmutavel.DRAGON_HELMET.get())
         || var0.is((Item)JadeTransmutavel.DRAGON_CHEST.get())
         || var0.is((Item)JadeTransmutavel.DRAGON_LEGS.get())
         || var0.is((Item)JadeTransmutavel.DRAGON_BOOTS.get());
   }

   public static int formIndex(String var0) {
      for (int var1 = 0; var1 < FORMS.length; var1++) {
         if (FORMS[var1].equals(var0)) {
            return var1;
         }
      }

      return 0;
   }

   public static int modelValue(int var0, String var1, boolean var2) {
      return 1 + Math.max(0, Math.min(6, var0)) * FORMS.length * 2 + formIndex(var1) * 2 + (var2 ? 1 : 0);
   }

   private static void setModel(ItemStack var0, int var1) {
      CompoundTag var2 = tag(var0);
      if (var2.getInt("JadeVisualModel") != var1 || !var0.has(DataComponents.CUSTOM_MODEL_DATA)) {
         var2.putInt("JadeVisualModel", var1);
         save(var0, var2);
         var0.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(var1));
      }
   }

   public static boolean isTransforming(ItemStack var0, Level var1) {
      long var2 = tag(var0).getLong("JadeTransformUntil");
      return var2 > var1.getGameTime();
   }

   public static float transformProgress(ItemStack var0, Level var1) {
      long var2 = tag(var0).getLong("JadeTransformUntil");
      return var2 <= var1.getGameTime() ? 1.0F : Math.max(0.0F, 1.0F - (float)(var2 - var1.getGameTime()) / 30.0F);
   }

   public static void updateVisual(ItemStack var0, Level var1) {
      CompoundTag var2 = tag(var0);
      long var3 = var2.getLong("JadeTransformUntil");
      if (var3 > var1.getGameTime()) {
         setModel(var0, modelValue(getLevel(var0), getForm(var0), false));
      } else {
         if (var3 != 0L) {
            var2.remove("JadeTransformUntil");
            save(var0, var2);
         }

         long var5 = tag(var0).getLong("JadeLastAction");
         boolean var7 = var1.getGameTime() - var5 >= 40L;
         setModel(var0, modelValue(getLevel(var0), getForm(var0), var7));
      }
   }

   public static void markActive(ItemStack var0, Level var1) {
      CompoundTag var2 = tag(var0);
      var2.putLong("JadeLastAction", var1.getGameTime());
      save(var0, var2);
      updateVisual(var0, var1);
   }

   public static void setForm(ItemStack var0, String var1, Player var2) {
      boolean var3 = false;

      for (String var7 : FORMS) {
         if (var7.equals(var1)) {
            var3 = true;
         }
      }

      if (var3 && var0.getItem() instanceof TransmutableItem) {
         if (isTransforming(var0, var2.level())) {
            var2.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
         } else {
            String var8 = getForm(var0);
            if (var8.equals(var1)) {
               markActive(var0, var2.level());
            } else {
               CompoundTag var9 = tag(var0);
               var9.putString("JadeForm", var1);
               var9.putLong("JadeLastAction", var2.level().getGameTime());
               var9.putLong("JadeTransformUntil", var2.level().getGameTime() + 30L);
               save(var0, var9);
               refreshComponents(var0, var2);
               setModel(var0, modelValue(getLevel(var0), var1, false));
               JadeSounds.playForm(var2, var1, "transform");
               var2.displayClientMessage(
                  Component.translatable("message.jadetransmutavel.form", new Object[]{Component.translatable("form.jadetransmutavel." + var1)}), true
               );
            }
         }
      }
   }

   public static void setFormForPreview(ItemStack var0, String var1) {
      CompoundTag var2 = tag(var0);
      var2.putString("JadeForm", var1);
      save(var0, var2);
      var0.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(modelValue(getLevel(var0), var1, false)));
   }

   public static void setLevel(ItemStack var0, int var1, Player var2) {
      CompoundTag var3 = tag(var0);
      var3.putInt("JadeLevel", Math.max(0, Math.min(6, var1)));
      var3.putLong("JadeLastAction", var2.level().getGameTime());
      var3.putLong("JadeTransformUntil", var2.level().getGameTime() + 30L);
      save(var0, var3);
      refreshComponents(var0, var2);
      setModel(var0, modelValue(getLevel(var0), getForm(var0), false));
   }

   public static void copyProgress(ItemStack var0, ItemStack var1, Player var2) {
      var1.set(DataComponents.CUSTOM_DATA, CustomData.of(tag(var0)));
      refreshComponents(var1, var2);
      updateVisual(var1, var2.level());
   }

   public static void recordKill(ItemStack var0, Player var1) {
      CompoundTag var2 = tag(var0);
      var2.putInt("JadeKills", Math.min(1000, var2.getInt("JadeKills") + 1));
      var2.putLong("JadeLastAction", var1.level().getGameTime());
      save(var0, var2);
      refreshComponents(var0, var1);
      updateVisual(var0, var1.level());
   }

   public static void refreshComponents(ItemStack var0, Player var1) {
      int var2 = getLevel(var0);
      int var3 = getKills(var0);
      String var4 = getForm(var0);
      float var5 = 6.5F + var2 * 2.0F;

      var5 += switch (var4) {
         case "scythe", "axe" -> 1.8F;
         case "trident", "spear" -> 1.4F;
         case "pickaxe", "shovel" -> -0.5F;
         default -> 0.0F;
      };
      float var6 = -2.4F + Math.min(var3, 60) * 0.04F;
      ItemAttributeModifiers var11 = ItemAttributeModifiers.builder()
         .add(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "jade_damage"), var5, Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .add(
            Attributes.ATTACK_SPEED,
            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "jade_speed"), var6, Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .add(
            Attributes.ENTITY_INTERACTION_RANGE,
            new AttributeModifier(
               ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "jade_reach"),
               var4.equals("spear") ? 2.0 : (var4.equals("trident") ? 0.5 : 0.0),
               Operation.ADD_VALUE
            ),
            EquipmentSlotGroup.MAINHAND
         )
         .build();
      var0.set(DataComponents.ATTRIBUTE_MODIFIERS, var11);
      ArrayList var8 = new ArrayList();
      float var9 = 4.0F + var2 * 2.2F;
      if (var4.equals("pickaxe")) {
         var8.add(Rule.minesAndDrops(BlockTags.MINEABLE_WITH_PICKAXE, var9));
      } else if (var4.equals("axe")) {
         var8.add(Rule.minesAndDrops(BlockTags.MINEABLE_WITH_AXE, var9));
      } else if (var4.equals("shovel")) {
         var8.add(Rule.minesAndDrops(BlockTags.MINEABLE_WITH_SHOVEL, var9));
      }

      if (var8.isEmpty()) {
         var0.remove(DataComponents.TOOL);
      } else {
         var0.set(DataComponents.TOOL, new Tool(var8, 1.0F, 1));
      }

      if (var1 != null) {
         updateVisual(var0, var1.level());
      }
   }

   public static boolean hasCorrectTier(ItemStack var0, BlockState var1) {
      int var2 = getLevel(var0);
      if (var1.is(BlockTags.NEEDS_STONE_TOOL) && var2 < 1) {
         return false;
      } else {
         return var1.is(BlockTags.NEEDS_IRON_TOOL) && var2 < 3 ? false : !var1.is(BlockTags.NEEDS_DIAMOND_TOOL) || var2 >= 5;
      }
   }

   public void inventoryTick(ItemStack var1, Level var2, Entity var3, int var4, boolean var5) {
      boolean var6 = var3 instanceof LivingEntity var7 && var7.isUsingItem() && var7.getUseItem().getItem() == this && getForm(var1).equals("bow");
      if (!var6 && (!var2.isClientSide || var5)) {
         updateVisual(var1, var2);
      }

      super.inventoryTick(var1, var2, var3, var4, var5);
   }

   public InteractionResult useOn(UseOnContext var1) {
      Player var2 = var1.getPlayer();
      if (isTransforming(var1.getItemInHand(), var1.getLevel())) {
         if (var2 != null) {
            var2.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
         }

         return InteractionResult.FAIL;
      } else if (var2 != null && var2.isShiftKeyDown()) {
         if (!var1.getLevel().isClientSide) {
            cycleArmorMode(var1.getItemInHand(), var2);
         }

         return InteractionResult.sidedSuccess(var1.getLevel().isClientSide);
      } else {
         return isTransforming(var1.getItemInHand(), var1.getLevel()) ? InteractionResult.FAIL : InteractionResult.PASS;
      }
   }

   public InteractionResultHolder<ItemStack> use(Level var1, Player var2, InteractionHand var3) {
      ItemStack var4 = var2.getItemInHand(var3);
      if (isTransforming(var4, var1)) {
         var2.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
         return InteractionResultHolder.fail(var4);
      } else if (var2.isShiftKeyDown()) {
         if (!var1.isClientSide) {
            cycleArmorMode(var4, var2);
         }

         return InteractionResultHolder.sidedSuccess(var4, var1.isClientSide);
      } else {
         String var5 = getForm(var4);
         if (var1.isClientSide) {
            if (!var5.equals("bow") && !var5.equals("shield")) {
               return InteractionResultHolder.success(var4);
            } else {
               var2.startUsingItem(var3);
               return InteractionResultHolder.consume(var4);
            }
         } else {
            switch (var5) {
               case "shield":
                  markActive(var4, var1);
                  var2.startUsingItem(var3);
                  return InteractionResultHolder.consume(var4);
               case "bow":
                  markActive(var4, var1);
                  var2.startUsingItem(var3);
                  return InteractionResultHolder.consume(var4);
               case "trident":
               case "spear":
                  int var8 = var2.getInventory().selected;
                  ItemStack var9 = var4.copy();
                  pd(var2).putBoolean("JadeTridentLock", true);
                  pd(var2).putInt("JadeTridentSlot", var8);
                  var2.getInventory().setItem(var8, ItemStack.EMPTY);
                  JadeThrownTrident var10 = new JadeThrownTrident(var1, var2, var9, var8);
                  var10.shootFromRotation(var2, var2.getXRot(), var2.getYRot(), 0.0F, 2.8F, 0.55F);
                  var1.addFreshEntity(var10);
                  var2.displayClientMessage(Component.translatable("message.jadetransmutavel.trident_thrown"), true);
                  var2.getCooldowns().addCooldown(this, 52);
                  return InteractionResultHolder.consume(ItemStack.EMPTY);
               default:
                  markActive(var4, var1);
                  return InteractionResultHolder.success(var4);
            }
         }
      }
   }

   public int getUseDuration(ItemStack var1, LivingEntity var2) {
      return !getForm(var1).equals("shield") && !getForm(var1).equals("bow") ? 0 : 72000;
   }

   public UseAnim getUseAnimation(ItemStack var1) {
      String var2 = getForm(var1);

      return switch (var2) {
         case "shield" -> UseAnim.BLOCK;
         case "bow" -> UseAnim.BOW;
         default -> UseAnim.NONE;
      };
   }

   public void onUseTick(Level var1, LivingEntity var2, ItemStack var3, int var4) {
      if (getForm(var3).equals("bow")) {
         int var5 = this.getUseDuration(var3, var2) - var4;
         float var6 = Math.min(1.0F, var5 / 22.0F);
         Vec3 var7 = var2.getLookAngle();
         Vec3 var8 = var2.getEyePosition().add(var7.scale(0.9)).add(0.0, -0.15, 0.0);
         Random var9 = new Random(var2.tickCount * 31L + var5);
         int var10 = 5 + (int)(var6 * 11.0F);

         for (int var11 = 0; var11 < var10; var11++) {
            double var12 = var9.nextDouble() * Math.PI * 2.0;
            double var14 = 0.45 * (1.0 - var6 * 0.75);
            double var16 = var8.x + Math.cos(var12) * var14;
            double var18 = var8.y + (var9.nextDouble() - 0.5) * var14;
            double var20 = var8.z + Math.sin(var12) * var14;
            if (var1.isClientSide) {
               var1.addParticle(
                  new DustParticleOptions(new Vector3f(1.0F, 0.55F + var6 * 0.35F, 0.65F - var6 * 0.5F), 1.5F + var6 * 1.1F),
                  var16,
                  var18,
                  var20,
                  (var8.x - var16) * 0.25,
                  (var8.y - var18) * 0.25,
                  (var8.z - var20) * 0.25
               );
            }
         }

         if (var5 >= 10 && var5 % 3 == 0 && var1.isClientSide) {
            var1.addParticle(ParticleTypes.END_ROD, var8.x, var8.y, var8.z, 0.0, 0.02, 0.0);
         }
      }

      super.onUseTick(var1, var2, var3, var4);
   }

   public void releaseUsing(ItemStack var1, Level var2, LivingEntity var3, int var4) {
      if (var3 instanceof Player var5 && !var2.isClientSide && getForm(var1).equals("bow")) {
         int var6 = this.getUseDuration(var1, var3) - var4;
         if (var6 < 4) {
            var5.displayClientMessage(Component.translatable("message.jadetransmutavel.light_not_ready"), true);
            updateVisual(var1, var2);
         } else {
            float var7 = Math.min(1.0F, var6 / 22.0F);
            float var8 = (5.5F + getLevel(var1) * 1.65F) * (0.45F + 0.55F * var7);
            JadeLightBolt var9 = new JadeLightBolt(var2, var5, var8);
            var9.shootFromRotation(var5, var5.getXRot(), var5.getYRot(), 0.0F, 1.8F + var7 * 2.2F, 0.25F);
            var2.addFreshEntity(var9);
            var5.getCooldowns().addCooldown(this, 6);
            markActive(var1, var2);
         }
      }
   }

   public boolean hurtEnemy(ItemStack var1, LivingEntity var2, LivingEntity var3) {
      if (var3 instanceof Player var4) {
         JadeSounds.playForm(var4, getForm(var1), "hit");
         if (getLevel(var1) >= 6) {
            var3.heal(2.0F);
         }

         markActive(var1, var4.level());
      }

      return true;
   }

   public String getDescriptionId(ItemStack var1) {
      return "item.jadetransmutavel.transmutable_heart";
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4) {
      int var5 = getLevel(var1);
      var3.add(Component.translatable("tooltip.jadetransmutavel.level", new Object[]{var5 + 1, 7, LEVEL_NAMES[var5]}));
      var3.add(Component.translatable("tooltip.jadetransmutavel.form", new Object[]{Component.translatable("form.jadetransmutavel." + getForm(var1))}));
      var3.add(Component.translatable("tooltip.jadetransmutavel.kills", new Object[]{getKills(var1)}));
      var3.add(Component.translatable("tooltip.jadetransmutavel.controls"));
      var3.add(
         Component.translatable(
            "tooltip.jadetransmutavel.armor_mode", new Object[]{Component.translatable("armor_mode.jadetransmutavel." + getArmorMode(var1))}
         )
      );
      if (var5 == 6) {
         var3.add(Component.translatable("tooltip.jadetransmutavel.lifesteal"));
         var3.add(Component.translatable("tooltip.jadetransmutavel.killspeed"));
      }

      super.appendHoverText(var1, var2, var3, var4);
   }

   private static CompoundTag pd(Player var0) {
      try {
         return (CompoundTag)var0.getClass().getMethod("getPersistentData").invoke(var0);
      } catch (Exception var2) {
         throw new RuntimeException(var2);
      }
   }
}
