package br.lucas.jadetransmutavel.block;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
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
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public final class MoonFlowerBlock extends BushBlock {
   private final Supplier<Item> bottled;
   private final boolean vanishesAtDawn;

   public MoonFlowerBlock(Properties var1, Supplier<Item> var2, boolean var3) {
      super(var1);
      this.bottled = var2;
      this.vanishesAtDawn = var3;
   }

   protected MapCodec<? extends BushBlock> codec() {
      return MapCodec.unit(() -> new MoonFlowerBlock(Properties.of(), this.bottled, this.vanishesAtDawn));
   }

   protected ItemInteractionResult useItemOn(ItemStack var1, BlockState var2, Level var3, BlockPos var4, Player var5, InteractionHand var6, BlockHitResult var7) {
      if (!var1.is(Items.GLASS_BOTTLE)) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      } else {
         if (!var3.isClientSide) {
            if (!var5.getAbilities().instabuild) {
               var1.shrink(1);
            }

            ItemStack var8 = new ItemStack((ItemLike)this.bottled.get());
            if (!var5.getInventory().add(var8)) {
               var5.drop(var8, false);
            }

            var3.removeBlock(var4, false);
            var3.playSound(null, var4, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.2F);
         }

         return ItemInteractionResult.sidedSuccess(var3.isClientSide);
      }
   }

   public void randomTick(BlockState var1, ServerLevel var2, BlockPos var3, RandomSource var4) {
      super.randomTick(var1, var2, var3, var4);
      if (this.vanishesAtDawn && var2.isDay()) {
         var2.removeBlock(var3, false);
      }
   }
}
