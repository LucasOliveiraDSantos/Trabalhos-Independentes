package br.lucas.jadetransmutavel.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

/**
 * Flor da Lua / Flor de Sangue: só pode ser colhida com frasco de vidro
 * (botão direito). Quebrar, mesmo com Silk Touch, não dropa nada.
 * A flor da lua some ao amanhecer; a de sangue permanece.
 */
public final class MoonFlowerBlock extends BushBlock {
    private final Supplier<Item> bottled;
    private final boolean vanishesAtDawn;

    public MoonFlowerBlock(BlockBehaviour.Properties properties,
                           Supplier<Item> bottled, boolean vanishesAtDawn) {
        super(properties);
        this.bottled = bottled;
        this.vanishesAtDawn = vanishesAtDawn;
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends BushBlock> codec() {
        return com.mojang.serialization.MapCodec.unit(
                () -> new MoonFlowerBlock(BlockBehaviour.Properties.of(), bottled, vanishesAtDawn));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
                                              BlockPos pos, Player player, InteractionHand hand,
                                              BlockHitResult hit) {
        if (!stack.is(Items.GLASS_BOTTLE)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            ItemStack result = new ItemStack(bottled.get());
            if (!player.getInventory().add(result)) player.drop(result, false);
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.2F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (vanishesAtDawn && level.isDay()) {
            level.removeBlock(pos, false);
        }
    }
}
