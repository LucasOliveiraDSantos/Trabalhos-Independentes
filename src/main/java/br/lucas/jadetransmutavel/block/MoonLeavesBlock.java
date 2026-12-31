package br.lucas.jadetransmutavel.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public final class MoonLeavesBlock extends LeavesBlock {
   public MoonLeavesBlock(Properties var1) {
      super(var1);
   }

   public MapCodec<? extends LeavesBlock> codec() {
      return MapCodec.unit(() -> new MoonLeavesBlock(Properties.of()));
   }

   public boolean isRandomlyTicking(BlockState var1) {
      return false;
   }

   public void randomTick(BlockState var1, ServerLevel var2, BlockPos var3, RandomSource var4) {
   }
}
