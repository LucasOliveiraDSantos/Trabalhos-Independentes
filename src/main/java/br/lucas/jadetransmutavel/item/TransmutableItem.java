package br.lucas.jadetransmutavel.item;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.entity.JadeThrownTrident;
import br.lucas.jadetransmutavel.entity.JadeLightBolt;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class TransmutableItem extends Item {
    public static final String LEVEL = "JadeLevel";
    public static final String FORM = "JadeForm";
    public static final String KILLS = "JadeKills";
    public static final String LAST_ACTION = "JadeLastAction";
    public static final String TRANSFORM_UNTIL = "JadeTransformUntil";
    public static final String VISUAL_MODEL = "JadeVisualModel";
    public static final String ARMOR_MODE = "JadeArmorMode";
    public static final String AUTO_TRANSFORM = "JadeAutoTransform";
    private static final String[] ARMOR_MODES = {"basic", "dragon"};
    public static final String[] FORMS = {"sword", "scythe", "pickaxe", "axe", "shovel", "bow", "trident", "spear", "shield"};
    private static final String[] LEVEL_NAMES = {"Madeira Lunar", "Pedra", "Cobre", "Ferro", "Ouro", "Diamante", "Netherite"};
    public static final int TRANSFORM_MODEL = 9000;

    public TransmutableItem(Properties properties) {
        super(properties);
    }

    private static CompoundTag tag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void save(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static int getLevel(ItemStack stack) {
        return Math.max(0, Math.min(6, tag(stack).getInt(LEVEL)));
    }

    public static int getKills(ItemStack stack) {
        return Math.max(0, tag(stack).getInt(KILLS));
    }

    public static String getForm(ItemStack stack) {
        String value = tag(stack).getString(FORM);
        for (String form : FORMS) if (form.equals(value)) return value;
        return "sword";
    }

    public static boolean isAutoTransformEnabled(ItemStack stack) {
        CompoundTag data = tag(stack);
        return false; // troca automática removida a pedido do Luc
    }

    public static void setAutoTransformEnabled(ItemStack stack, boolean enabled, Player player) {
        CompoundTag data = tag(stack);
        data.putBoolean(AUTO_TRANSFORM, enabled);
        save(stack, data);
        player.displayClientMessage(Component.translatable(enabled
                ? "message.jadetransmutavel.auto_transform_on"
                : "message.jadetransmutavel.auto_transform_off"), true);
    }

    public static String getArmorMode(ItemStack stack) {
        int index = Math.max(0, Math.min(ARMOR_MODES.length - 1, tag(stack).getInt(ARMOR_MODE)));
        return ARMOR_MODES[index];
    }

    public static void cycleArmorMode(ItemStack stack, Player player) {
        if (isTransforming(stack, player.level())) {
            player.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
            return;
        }
        CompoundTag data = tag(stack);
        int current = Math.floorMod(data.getInt(ARMOR_MODE), ARMOR_MODES.length);
        if (!isModeEquipped(player, ARMOR_MODES[current])) {
            data.putLong(LAST_ACTION, player.level().getGameTime());
            save(stack, data);
            equipArmorMode(player, ARMOR_MODES[current]);
            updateVisual(stack, player.level());
            return;
        }
        int next = (current + 1) % ARMOR_MODES.length;
        data.putInt(ARMOR_MODE, next);
        data.putLong(LAST_ACTION, player.level().getGameTime());
        save(stack, data);
        equipArmorMode(player, ARMOR_MODES[next]);
        updateVisual(stack, player.level());
    }

    private static boolean isModeEquipped(Player player, String mode) {
        return switch (mode) {
            case "dragon" -> player.getItemBySlot(EquipmentSlot.HEAD).is(JadeTransmutavel.DRAGON_HELMET.get())
                    && player.getItemBySlot(EquipmentSlot.CHEST).is(JadeTransmutavel.DRAGON_CHEST.get())
                    && player.getItemBySlot(EquipmentSlot.LEGS).is(JadeTransmutavel.DRAGON_LEGS.get())
                    && player.getItemBySlot(EquipmentSlot.FEET).is(JadeTransmutavel.DRAGON_BOOTS.get());
            default -> player.getItemBySlot(EquipmentSlot.HEAD).is(JadeTransmutavel.BASIC_HELMET.get())
                    && player.getItemBySlot(EquipmentSlot.CHEST).is(JadeTransmutavel.BASIC_CHEST.get())
                    && player.getItemBySlot(EquipmentSlot.LEGS).is(JadeTransmutavel.BASIC_LEGS.get())
                    && player.getItemBySlot(EquipmentSlot.FEET).is(JadeTransmutavel.BASIC_BOOTS.get());
        };
    }

    private static void equipArmorMode(Player player, String mode) {
        ItemStack[] desired = switch (mode) {
            case "dragon" -> new ItemStack[] {
                    new ItemStack(JadeTransmutavel.DRAGON_HELMET.get()),
                    new ItemStack(JadeTransmutavel.DRAGON_CHEST.get()),
                    new ItemStack(JadeTransmutavel.DRAGON_LEGS.get()),
                    new ItemStack(JadeTransmutavel.DRAGON_BOOTS.get())
            };
            default -> new ItemStack[] {
                    new ItemStack(JadeTransmutavel.BASIC_HELMET.get()),
                    new ItemStack(JadeTransmutavel.BASIC_CHEST.get()),
                    new ItemStack(JadeTransmutavel.BASIC_LEGS.get()),
                    new ItemStack(JadeTransmutavel.BASIC_BOOTS.get())
            };
        };
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        // A armadura é uma forma do Coração: ao trocar de modo, o set antigo do mod
        // some (não volta ao inventário). Só armadura de fora do mod é devolvida.
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (isModArmor(player.getInventory().getItem(i))) {
                player.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }
        for (int i = 0; i < slots.length; i++) {
            ItemStack old = player.getItemBySlot(slots[i]);
            if (!old.isEmpty() && !isModArmor(old)) {
                ItemStack returned = old.copy();
                player.setItemSlot(slots[i], ItemStack.EMPTY);
                if (!player.getInventory().add(returned)) player.drop(returned, false);
            }
            player.setItemSlot(slots[i], desired[i]);
        }
        player.displayClientMessage(Component.translatable(
                "message.jadetransmutavel.armor_equipped",
                Component.translatable("armor_mode.jadetransmutavel." + mode)), true);
        transformationEffect(player, mode);
    }

    /** Transformação entre armaduras: espiral de pétalas, brasas e luz subindo. */
    private static void transformationEffect(Player player, String mode) {
        if (!(player.level() instanceof ServerLevel level)) return;
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        for (int i = 0; i < 90; i++) {
            double angle = i * 0.55D;
            double radius = 0.85D - i * 0.005D;
            double px = x + Math.cos(angle) * radius;
            double pz = z + Math.sin(angle) * radius;
            double py = y + i * 0.028D;
            level.sendParticles(ParticleTypes.CHERRY_LEAVES, px, py, pz, 1, 0.02, 0.02, 0.02, 0.0);
            if (i % 2 == 0) {
                level.sendParticles("dragon".equals(mode) ? ParticleTypes.FLAME : ParticleTypes.END_ROD,
                        px, py, pz, 1, 0.02, 0.05, 0.02, 0.01);
            }
            if (i % 3 == 0) {
                level.sendParticles(ParticleTypes.FALLING_LAVA, x, y + 1.0D, z, 1,
                        0.45, 0.8, 0.45, 0.0);
            }
        }
        level.sendParticles(ParticleTypes.EXPLOSION, x, y + 1.0D, z, 2, 0.2, 0.2, 0.2, 0.0);
        level.playSound(null, x, y, z, SoundEvents.EVOKER_CAST_SPELL,
                SoundSource.PLAYERS, 0.9F, "dragon".equals(mode) ? 0.75F : 1.15F);
        level.playSound(null, x, y, z, SoundEvents.ENDER_DRAGON_FLAP,
                SoundSource.PLAYERS, 0.7F, 1.2F);
    }

    private static boolean isModArmor(ItemStack stack) {
        return stack.is(JadeTransmutavel.BASIC_HELMET.get())
                || stack.is(JadeTransmutavel.BASIC_CHEST.get())
                || stack.is(JadeTransmutavel.BASIC_LEGS.get())
                || stack.is(JadeTransmutavel.BASIC_BOOTS.get())
                || stack.is(JadeTransmutavel.DRAGON_HELMET.get())
                || stack.is(JadeTransmutavel.DRAGON_CHEST.get())
                || stack.is(JadeTransmutavel.DRAGON_LEGS.get())
                || stack.is(JadeTransmutavel.DRAGON_BOOTS.get());
    }

    public static int formIndex(String form) {
        for (int i = 0; i < FORMS.length; i++) if (FORMS[i].equals(form)) return i;
        return 0;
    }

    public static int modelValue(int level, String form, boolean idle) {
        return 1 + Math.max(0, Math.min(6, level)) * FORMS.length * 2
                + formIndex(form) * 2 + (idle ? 1 : 0);
    }

    private static void setModel(ItemStack stack, int model) {
        CompoundTag data = tag(stack);
        if (data.getInt(VISUAL_MODEL) == model
                && stack.has(DataComponents.CUSTOM_MODEL_DATA)) return;
        data.putInt(VISUAL_MODEL, model);
        save(stack, data);
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(model));
    }

    public static boolean isTransforming(ItemStack stack, Level level) {
        long until = tag(stack).getLong(TRANSFORM_UNTIL);
        return until > level.getGameTime();
    }

    /** Progresso 0..1 da membrana moldando a forma nova (30 ticks). */
    public static float transformProgress(ItemStack stack, Level level) {
        long until = tag(stack).getLong(TRANSFORM_UNTIL);
        if (until <= level.getGameTime()) return 1.0F;
        return Math.max(0.0F, 1.0F - (until - level.getGameTime()) / 30.0F);
    }

    public static void updateVisual(ItemStack stack, Level level) {
        CompoundTag data = tag(stack);
        long until = data.getLong(TRANSFORM_UNTIL);
        if (until > level.getGameTime()) {
            // forma nova já visível; a membrana cresce moldando sobre ela
            setModel(stack, modelValue(getLevel(stack), getForm(stack), false));
            return;
        }
        if (until != 0L) {
            data.remove(TRANSFORM_UNTIL);
            save(stack, data);
        }
        long last = tag(stack).getLong(LAST_ACTION);
        boolean idle = level.getGameTime() - last >= 40L;
        setModel(stack, modelValue(getLevel(stack), getForm(stack), idle));
    }

    public static void markActive(ItemStack stack, Level level) {
        CompoundTag data = tag(stack);
        data.putLong(LAST_ACTION, level.getGameTime());
        save(stack, data);
        updateVisual(stack, level);
    }

    public static void setForm(ItemStack stack, String form, Player player) {
        boolean valid = false;
        for (String allowed : FORMS) if (allowed.equals(form)) valid = true;
        if (!valid || !(stack.getItem() instanceof TransmutableItem)) return;
        if (isTransforming(stack, player.level())) {
            player.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
            return;
        }
        String previous = getForm(stack);
        if (previous.equals(form)) {
            markActive(stack, player.level());
            return;
        }
        CompoundTag data = tag(stack);
        data.putString(FORM, form);
        data.putLong(LAST_ACTION, player.level().getGameTime());
        data.putLong(TRANSFORM_UNTIL, player.level().getGameTime() + 30L);
        save(stack, data);
        refreshComponents(stack, player);
        setModel(stack, modelValue(getLevel(stack), form, false));
        player.displayClientMessage(Component.translatable("message.jadetransmutavel.form",
                Component.translatable("form.jadetransmutavel." + form)), true);
    }

    public static void setFormForPreview(ItemStack stack, String form) {
        CompoundTag data = tag(stack);
        data.putString(FORM, form);
        save(stack, data);
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(modelValue(getLevel(stack), form, false)));
    }

    public static void setLevel(ItemStack stack, int level, Player player) {
        CompoundTag data = tag(stack);
        data.putInt(LEVEL, Math.max(0, Math.min(6, level)));
        data.putLong(LAST_ACTION, player.level().getGameTime());
        data.putLong(TRANSFORM_UNTIL, player.level().getGameTime() + 30L);
        save(stack, data);
        refreshComponents(stack, player);
        setModel(stack, modelValue(getLevel(stack), getForm(stack), false));
    }

    public static void copyProgress(ItemStack source, ItemStack destination, Player player) {
        destination.set(DataComponents.CUSTOM_DATA, CustomData.of(tag(source)));
        refreshComponents(destination, player);
        updateVisual(destination, player.level());
    }

    public static void recordKill(ItemStack stack, Player player) {
        CompoundTag data = tag(stack);
        data.putInt(KILLS, Math.min(1000, data.getInt(KILLS) + 1));
        data.putLong(LAST_ACTION, player.level().getGameTime());
        save(stack, data);
        refreshComponents(stack, player);
        updateVisual(stack, player.level());
    }

    public static void refreshComponents(ItemStack stack, Player player) {
        int level = getLevel(stack);
        int kills = getKills(stack);
        String form = getForm(stack);
        float damage = 6.5F + level * 2.0F;
        damage += switch (form) {
            case "scythe", "axe" -> 1.8F;
            case "trident", "spear" -> 1.4F;
            case "pickaxe", "shovel" -> -0.5F;
            default -> 0.0F;
        };
        float attackSpeed = -2.4F + Math.min(kills, 60) * 0.04F;
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID, "jade_damage"),
                                damage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID, "jade_speed"),
                                attackSpeed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);

        List<Tool.Rule> rules = new ArrayList<>();
        float miningSpeed = 4.0F + level * 2.2F;
        if (form.equals("pickaxe")) {
            rules.add(Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_PICKAXE, miningSpeed));
        } else if (form.equals("axe")) {
            rules.add(Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_AXE, miningSpeed));
        } else if (form.equals("shovel")) {
            rules.add(Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_SHOVEL, miningSpeed));
        }
        if (rules.isEmpty()) stack.remove(DataComponents.TOOL);
        else stack.set(DataComponents.TOOL, new Tool(rules, 1.0F, 1));
        if (player != null) updateVisual(stack, player.level());
    }

    public static boolean hasCorrectTier(ItemStack stack, BlockState state) {
        int level = getLevel(stack);
        if (state.is(BlockTags.NEEDS_STONE_TOOL) && level < 1) return false;
        if (state.is(BlockTags.NEEDS_IRON_TOOL) && level < 3) return false;
        if (state.is(BlockTags.NEEDS_DIAMOND_TOOL) && level < 5) return false;
        return true;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity,
                              int slotId, boolean isSelected) {
        boolean chargingBow = entity instanceof LivingEntity living && living.isUsingItem()
                && living.getUseItem().getItem() == this && getForm(stack).equals("bow");
        if (!chargingBow && (!level.isClientSide || isSelected)) updateVisual(stack, level);
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (isTransforming(context.getItemInHand(), context.getLevel())) {
            if (player != null) player.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
            return InteractionResult.FAIL;
        }
        if (player != null && player.isShiftKeyDown()) {
            if (!context.getLevel().isClientSide) cycleArmorMode(context.getItemInHand(), player);
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        if (isTransforming(context.getItemInHand(), context.getLevel())) return InteractionResult.FAIL;
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isTransforming(stack, level)) {
            player.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) cycleArmorMode(stack, player);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        String form = getForm(stack);
        if (level.isClientSide) {
            if (form.equals("bow") || form.equals("shield")) {
                player.startUsingItem(hand);
                return InteractionResultHolder.consume(stack);
            }
            return InteractionResultHolder.success(stack);
        }

        switch (form) {
            case "shield" -> {
                markActive(stack, level);
                player.startUsingItem(hand);
                return InteractionResultHolder.consume(stack);
            }
            case "bow" -> {
                markActive(stack, level);
                player.startUsingItem(hand);
                return InteractionResultHolder.consume(stack);
            }
            case "trident", "spear" -> {
                int slot = player.getInventory().selected;
                ItemStack returning = stack.copy();
                player.getPersistentData().putBoolean("JadeTridentLock", true);
                player.getPersistentData().putInt("JadeTridentSlot", slot);
                player.getInventory().setItem(slot, ItemStack.EMPTY);
                JadeThrownTrident thrown = new JadeThrownTrident(level, player, returning, slot);
                thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.8F, 0.55F);
                level.addFreshEntity(thrown);
                player.displayClientMessage(Component.translatable("message.jadetransmutavel.trident_thrown"), true);
                player.getCooldowns().addCooldown(this, 52);
                return InteractionResultHolder.consume(ItemStack.EMPTY);
            }
            default -> {
                markActive(stack, level);
                return InteractionResultHolder.success(stack);
            }
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return getForm(stack).equals("shield") || getForm(stack).equals("bow") ? 72000 : 0;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return switch (getForm(stack)) {
            case "shield" -> UseAnim.BLOCK;
            case "bow" -> UseAnim.BOW;
            default -> UseAnim.NONE;
        };
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (getForm(stack).equals("bow")) {
            int drawn = getUseDuration(stack, entity) - remainingUseDuration;
            float charge = Math.min(1.0F, drawn / 22.0F);
            net.minecraft.world.phys.Vec3 look = entity.getLookAngle();
            net.minecraft.world.phys.Vec3 center = entity.getEyePosition()
                    .add(look.scale(0.9D)).add(0.0D, -0.15D, 0.0D);
            java.util.Random r = new java.util.Random(entity.tickCount * 31L + drawn);
            int count = 5 + (int) (charge * 11.0F);
            for (int i = 0; i < count; i++) {
                double a = r.nextDouble() * Math.PI * 2.0D;
                double rad = 0.45D * (1.0D - charge * 0.75D);
                double x = center.x + Math.cos(a) * rad;
                double y = center.y + (r.nextDouble() - 0.5D) * rad;
                double z = center.z + Math.sin(a) * rad;
                if (level.isClientSide) {
                    level.addParticle(new net.minecraft.core.particles.DustParticleOptions(
                            new org.joml.Vector3f(1.0F, 0.55F + charge * 0.35F, 0.65F - charge * 0.5F),
                            1.5F + charge * 1.1F), x, y, z,
                            (center.x - x) * 0.25D, (center.y - y) * 0.25D, (center.z - z) * 0.25D);
                }
            }
            if (drawn >= 10 && drawn % 3 == 0 && level.isClientSide) {
                level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD,
                        center.x, center.y, center.z, 0.0D, 0.02D, 0.0D);
            }
        }
        super.onUseTick(level, entity, stack, remainingUseDuration);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player) || level.isClientSide || !getForm(stack).equals("bow")) return;
        int drawn = getUseDuration(stack, entity) - timeLeft;
        if (drawn < 4) {
            player.displayClientMessage(Component.translatable("message.jadetransmutavel.light_not_ready"), true);
            updateVisual(stack, level);
            return;
        }
        float charge = Math.min(1.0F, drawn / 22.0F);
        float damage = (5.5F + getLevel(stack) * 1.65F) * (0.45F + 0.55F * charge);
        JadeLightBolt bolt = new JadeLightBolt(level, player, damage);
        bolt.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
                1.8F + charge * 2.2F, 0.25F);
        level.addFreshEntity(bolt);
        player.getCooldowns().addCooldown(this, 6);
        markActive(stack, level);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player) {
            if (getLevel(stack) >= 6) attacker.heal(2.0F);
            if (isAutoTransformEnabled(stack) && !getForm(stack).equals("sword")) {
                setForm(stack, "sword", player);
            } else {
                markActive(stack, player.level());
            }
        }
        return true;
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return "item.jadetransmutavel.transmutable_heart";
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int level = getLevel(stack);
        tooltip.add(Component.translatable("tooltip.jadetransmutavel.level", level + 1, 7, LEVEL_NAMES[level]));
        tooltip.add(Component.translatable("tooltip.jadetransmutavel.form",
                Component.translatable("form.jadetransmutavel." + getForm(stack))));
        tooltip.add(Component.translatable("tooltip.jadetransmutavel.kills", getKills(stack)));
        tooltip.add(Component.translatable("tooltip.jadetransmutavel.controls"));
        tooltip.add(Component.translatable("tooltip.jadetransmutavel.armor_mode",
                Component.translatable("armor_mode.jadetransmutavel." + getArmorMode(stack))));
        if (level == 6) {
            tooltip.add(Component.translatable("tooltip.jadetransmutavel.lifesteal"));
            tooltip.add(Component.translatable("tooltip.jadetransmutavel.killspeed"));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
