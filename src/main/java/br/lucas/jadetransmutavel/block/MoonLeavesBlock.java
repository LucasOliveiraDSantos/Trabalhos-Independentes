package br.lucas.jadetransmutavel.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Folhas da Árvore da Lua: nunca decaem/somem sozinhas. */
public final class MoonLeavesBlock extends LeavesBlock {
    public MoonLeavesBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends LeavesBlock> codec() {
        return MapCodec.unit(() -> new MoonLeavesBlock(BlockBehaviour.Properties.of()));
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return false;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // sem decay: a copa lunar é permanente
    }
}
