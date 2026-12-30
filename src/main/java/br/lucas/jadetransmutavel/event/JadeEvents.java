package br.lucas.jadetransmutavel.event;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

public final class JadeEvents {
    private static final String VEIN_ACTIVE = "JadeVeinActive";
    private static final String TRIDENT_LOCK = "JadeTridentLock";
    private static final String TRIDENT_SLOT = "JadeTridentSlot";
    private static final String DRAGON_FLIGHT = "JadeDragonFlight";

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getLevel().isClientSide || event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof TransmutableItem)) return;

        BlockState state = event.getLevel().getBlockState(event.getPos());
        String target = null;
        if (!TransmutableItem.isAutoTransformEnabled(held)) {
            TransmutableItem.markActive(held, player.level());
            return;
        }
        if (state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)) target = "pickaxe";
        else if (state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE)) target = "axe";
        else if (state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL)) target = "shovel";
        if (target != null && !target.equals(TransmutableItem.getForm(held))) {
            TransmutableItem.setForm(held, target, player);
        } else {
            TransmutableItem.markActive(held, player.level());
        }
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof TransmutableItem)) return;

        if (TransmutableItem.isTransforming(held, player.level())) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("message.jadetransmutavel.transforming"), true);
            return;
        }

        String form = TransmutableItem.getForm(held);
        boolean correctTool = (form.equals("pickaxe") && event.getState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE))
                || (form.equals("axe") && event.getState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE))
                || (form.equals("shovel") && event.getState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL));
        if (correctTool && !TransmutableItem.hasCorrectTier(held, event.getState())) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("message.jadetransmutavel.tier_too_low"), true);
            return;
        }

        if (!(event.getLevel() instanceof ServerLevel server)
                || !player.getPersistentData().getBoolean("JadeVeinMiner")
                || player.getPersistentData().getBoolean(VEIN_ACTIVE)
                || !form.equals("pickaxe")
                || TransmutableItem.getLevel(held) < 3
                || !event.getState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)) return;

        BlockPos origin = event.getPos().immutable();
        Block targetBlock = event.getState().getBlock();
        ItemStack toolSnapshot = held.copy();
        int maxBlocks = Math.min(48, 12 + TransmutableItem.getLevel(held) * 6);
        player.getPersistentData().putBoolean(VEIN_ACTIVE, true);
        server.getServer().execute(() -> veinMine(server, player, origin, targetBlock, toolSnapshot, maxBlocks));
    }

    private void veinMine(ServerLevel level, Player player, BlockPos origin, Block target,
                          ItemStack tool, int maxBlocks) {
        try {
            Queue<BlockPos> queue = new ArrayDeque<>();
            Set<BlockPos> visited = new HashSet<>();
            for (Direction direction : Direction.values()) queue.add(origin.relative(direction));
            int broken = 0;
            while (!queue.isEmpty() && broken < maxBlocks && player.isAlive()) {
                BlockPos pos = queue.remove();
                if (!visited.add(pos)) continue;
                BlockState state = level.getBlockState(pos);
                if (state.isAir() || state.getBlock() != target
                        || !state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
                        || !TransmutableItem.hasCorrectTier(tool, state)) continue;
                if (level.destroyBlock(pos, true, player)) {
                    broken++;
                    for (Direction direction : Direction.values()) queue.add(pos.relative(direction));
                }
            }
        } finally {
            player.getPersistentData().putBoolean(VEIN_ACTIVE, false);
        }
    }

    @SubscribeEvent
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        // Energy arrows ignite on impact and leave a short lingering flame.
        if (event.getSource().getDirectEntity() instanceof br.lucas.jadetransmutavel.entity.JadeLightBolt) {
            event.getEntity().setRemainingFireTicks(Math.max(event.getEntity().getRemainingFireTicks(), 100));
            event.getEntity().level().addParticle(net.minecraft.core.particles.ParticleTypes.FLAME,
                    event.getEntity().getX(), event.getEntity().getY() + 0.8D, event.getEntity().getZ(),
                    0.0D, 0.025D, 0.0D);
        }

        // Escudo normal (campo de força desativado): bloqueia só de FRENTE,
        // como shield vanilla, segurando botão direito (UseAnim.BLOCK).
        if (event.getEntity() instanceof Player defender && defender.isUsingItem()) {
            ItemStack useItem = defender.getUseItem();
            if (useItem.getItem() instanceof TransmutableItem
                    && TransmutableItem.getForm(useItem).equals("shield")
                    && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
                    && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD)) {
                var srcPos = event.getSource().getSourcePosition();
                boolean frontal = true;
                if (srcPos != null) {
                    var toSrc = srcPos.subtract(defender.position()).normalize();
                    frontal = defender.getLookAngle().dot(toSrc) > 0.25D;
                }
                if (frontal) {
                    event.setCanceled(true);
                    defender.level().playSound(null, defender.blockPosition(),
                            net.minecraft.sounds.SoundEvents.SHIELD_BLOCK,
                            net.minecraft.sounds.SoundSource.PLAYERS, 0.65F, 1.15F);
                    return;
                }
            }
        }

        Entity source = event.getSource().getEntity();
        if (source instanceof Player attacker) {
            ItemStack held = attacker.getMainHandItem();
            if (held.getItem() instanceof TransmutableItem) {
                if (!TransmutableItem.isAutoTransformEnabled(held)) return;
                if (TransmutableItem.isTransforming(held, attacker.level())) {
                    event.setCanceled(true);
                    return;
                }
                if (!TransmutableItem.getForm(held).equals("sword")) {
                    TransmutableItem.setForm(held, "sword", attacker);
                } else {
                    TransmutableItem.markActive(held, attacker.level());
                }
                if (TransmutableItem.getLevel(held) >= 6) {
                    TransmutableItem.recordKill(held, attacker);
                    attacker.displayClientMessage(Component.translatable(
                            "message.jadetransmutavel.kill_bonus",
                            TransmutableItem.getKills(held)), true);
                }
            }
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        var dead = event.getEntity();
        if (!(dead instanceof Player) && !dead.level().isClientSide) {
            var center = dead.blockPosition();
            outer:
            for (int dx = -3; dx <= 3; dx++) {
                for (int dy = -2; dy <= 1; dy++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        var check = center.offset(dx, dy, dz);
                        if (dead.level().getBlockState(check).is(JadeTransmutavel.MOON_FLOWER.get())) {
                            dead.level().setBlock(check,
                                    JadeTransmutavel.BLOOD_FLOWER.get().defaultBlockState(), 3);
                            if (dead.level() instanceof ServerLevel server) {
                                server.sendParticles(ParticleTypes.CRIMSON_SPORE,
                                        check.getX() + 0.5, check.getY() + 0.6, check.getZ() + 0.5,
                                        40, 0.4, 0.4, 0.4, 0.02);
                            }
                            break outer;
                        }
                    }
                }
            }
        }
        Entity source = event.getSource().getEntity();
        if (source instanceof Player attacker) {
            ItemStack held = attacker.getMainHandItem();
            if (held.getItem() instanceof TransmutableItem) {
                if (!TransmutableItem.isAutoTransformEnabled(held)) return;
                if (TransmutableItem.isTransforming(held, attacker.level())) {
                    event.setCanceled(true);
                    return;
                }
                if (!TransmutableItem.getForm(held).equals("sword")) {
                    TransmutableItem.setForm(held, "sword", attacker);
                } else {
                    TransmutableItem.markActive(held, attacker.level());
                }
            }
        }
    }

    @SubscribeEvent
    public void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack result = event.getCrafting();
        if (!result.is(JadeTransmutavel.TRANSMUTABLE_HEART.get())) return;
        Container grid = event.getInventory();
        if (grid.getContainerSize() < 9) return;
        Player player = event.getEntity();
        ItemStack center = grid.getItem(4);

        if (center.is(JadeTransmutavel.GREEN_JADE.get())) {
            TransmutableItem.setLevel(result, 0, player);
            TransmutableItem.setForm(result, "sword", player);
            player.displayClientMessage(Component.translatable("message.jadetransmutavel.created"), true);
            return;
        }
        if (!center.is(JadeTransmutavel.TRANSMUTABLE_HEART.get())) return;

        int previous = TransmutableItem.getLevel(center);
        int next = -1;
        for (int slot : new int[]{0, 2, 6, 8}) {
            ItemStack material = grid.getItem(slot);
            if (material.is(Items.COBBLESTONE)) next = 1;
            else if (material.is(Items.COPPER_INGOT)) next = 2;
            else if (material.is(Items.IRON_INGOT)) next = 3;
            else if (material.is(Items.GOLD_INGOT)) next = 4;
            else if (material.is(Items.DIAMOND)) next = 5;
            else if (material.is(Items.NETHERITE_INGOT)) next = 6;
        }
        if (next != previous + 1) {
            player.displayClientMessage(Component.translatable("message.jadetransmutavel.upgrade_invalid"), true);
            return;
        }
        TransmutableItem.copyProgress(center, result, player);
        TransmutableItem.setLevel(result, next, player);
        player.displayClientMessage(Component.translatable("message.jadetransmutavel.upgraded", next + 1), true);
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        // The thrown trident temporarily owns the active hotbar slot. Keep it locked until it reforms.
        if (player.getPersistentData().getBoolean(TRIDENT_LOCK)) {
            int slot = player.getPersistentData().getInt(TRIDENT_SLOT);
            if (slot >= 0 && slot < 9 && player.getInventory().selected != slot) {
                player.getInventory().selected = slot;
                long previous = player.getPersistentData().getLong("JadeTridentMessage");
                if (player.level().getGameTime() - previous >= 20L) {
                    player.getPersistentData().putLong("JadeTridentMessage", player.level().getGameTime());
                    player.displayClientMessage(Component.translatable("message.jadetransmutavel.material_missing"), true);
                }
            }
        }

        boolean dragonSet = player.getItemBySlot(EquipmentSlot.HEAD).is(JadeTransmutavel.DRAGON_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(JadeTransmutavel.DRAGON_CHEST.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(JadeTransmutavel.DRAGON_LEGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(JadeTransmutavel.DRAGON_BOOTS.get());

        if (dragonSet && !player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.getPersistentData().putBoolean(DRAGON_FLIGHT, true);
            player.onUpdateAbilities();
        } else if (!dragonSet && player.getPersistentData().getBoolean(DRAGON_FLIGHT)) {
            player.getAbilities().flying = false;
            player.getAbilities().mayfly = false;
            player.getPersistentData().putBoolean(DRAGON_FLIGHT, false);
            player.onUpdateAbilities();
        }

        moonTreePollen(player);

        if (dragonSet && player.isFallFlying() && player.tickCount % 4 == 0) {
            player.level().addParticle(ParticleTypes.END_ROD,
                    player.getX(), player.getY() + 1.1D, player.getZ(),
                    (player.getRandom().nextDouble() - 0.5D) * 0.08D, 0.01D,
                    (player.getRandom().nextDouble() - 0.5D) * 0.08D);
        }
    }


    /** Lua cheia: pólen transforma flores e grama ao redor/embaixo da copa em Flor da Lua. */
    private void moonTreePollen(Player player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        if (level.isDay() || level.getMoonPhase() != 0) return;
        if (player.tickCount % 10 != 0) return;
        var center = player.blockPosition();
        for (int i = 0; i < 40; i++) {
            var leaf = center.offset(
                    player.getRandom().nextInt(33) - 16,
                    player.getRandom().nextInt(17) - 8,
                    player.getRandom().nextInt(33) - 16);
            if (!level.getBlockState(leaf).is(JadeTransmutavel.MOON_LEAVES.get())) continue;
            level.sendParticles(ParticleTypes.END_ROD,
                    leaf.getX() + 0.5, leaf.getY() - 0.5, leaf.getZ() + 0.5,
                    8, 1.6, 1.0, 1.6, 0.01);
            for (int tries = 0; tries < 12; tries++) {
                var ground = level.getHeightmapPos(
                        net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        leaf.offset(player.getRandom().nextInt(15) - 7, 0,
                                player.getRandom().nextInt(15) - 7));
                var state = level.getBlockState(ground);
                if (state.is(JadeTransmutavel.MOON_FLOWER.get())
                        || state.is(JadeTransmutavel.BLOOD_FLOWER.get())) continue;
                boolean transformable = state.is(net.minecraft.tags.BlockTags.FLOWERS)
                        || state.is(net.minecraft.world.level.block.Blocks.SHORT_GRASS)
                        || state.is(net.minecraft.world.level.block.Blocks.TALL_GRASS)
                        || state.isAir();
                if (!transformable) continue;
                if (JadeTransmutavel.MOON_FLOWER.get().defaultBlockState().canSurvive(level, ground)) {
                    level.setBlock(ground, JadeTransmutavel.MOON_FLOWER.get().defaultBlockState(), 3);
                    level.sendParticles(ParticleTypes.END_ROD,
                            ground.getX() + 0.5, ground.getY() + 0.7, ground.getZ() + 0.5,
                            16, 0.4, 0.5, 0.4, 0.02);
                }
                break;
            }
            break;
        }
    }

    private int netheriteKills(Player player) {
        int highest = -1;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof TransmutableItem && TransmutableItem.getLevel(stack) >= 6) {
                highest = Math.max(highest, TransmutableItem.getKills(stack));
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.getItem() instanceof TransmutableItem && TransmutableItem.getLevel(offhand) >= 6) {
            highest = Math.max(highest, TransmutableItem.getKills(offhand));
        }
        return highest;
    }
}
