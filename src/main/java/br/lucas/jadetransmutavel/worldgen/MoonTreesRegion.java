package br.lucas.jadetransmutavel.worldgen;

import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import terrablender.api.Region;
import terrablender.api.RegionType;

public final class MoonTreesRegion extends Region {
   public static final ResourceKey<Biome> MOON_TREES = ResourceKey.create(
      Registries.BIOME, ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "moon_trees")
   );

   public MoonTreesRegion() {
      super(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "moon_trees"), RegionType.OVERWORLD, 4);
   }

   public void addBiomes(Registry<Biome> var1, Consumer<Pair<ParameterPoint, ResourceKey<Biome>>> var2) {
      this.addBiomeSimilar(var2, Biomes.JAGGED_PEAKS, MOON_TREES);
      this.addBiomeSimilar(var2, Biomes.FROZEN_PEAKS, MOON_TREES);
      this.addBiomeSimilar(var2, Biomes.STONY_PEAKS, MOON_TREES);
      this.addBiomeSimilar(var2, Biomes.SNOWY_SLOPES, MOON_TREES);
   }
}
