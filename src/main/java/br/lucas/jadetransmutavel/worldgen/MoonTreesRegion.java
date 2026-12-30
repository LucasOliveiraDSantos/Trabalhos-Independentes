package br.lucas.jadetransmutavel.worldgen;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

/** Bioma Árvores da Lua: nasce nos parâmetros dos picos de montanha. */
public final class MoonTreesRegion extends Region {
    public static final ResourceKey<Biome> MOON_TREES = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "moon_trees"));

    public MoonTreesRegion() {
        super(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "moon_trees"),
                RegionType.OVERWORLD, 1);
    }

    @Override
    public void addBiomes(Registry<Biome> registry,
                          Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        addBiomeSimilar(mapper, Biomes.JAGGED_PEAKS, MOON_TREES);
    }
}
