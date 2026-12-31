package br.lucas.jadetransmutavel.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.lang.reflect.Field;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate.Sampler;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement.ExclusionZone;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement.FrequencyReductionMethod;

public final class NoMoonVillagePlacement extends RandomSpreadStructurePlacement {
   public static final MapCodec<NoMoonVillagePlacement> CODEC = RecordCodecBuilder.mapCodec(
      var0 -> placementCodec(var0)
         .and(
            var0.group(
               Codec.intRange(0, 4096).fieldOf("spacing").forGetter(RandomSpreadStructurePlacement::spacing),
               Codec.intRange(0, 4096).fieldOf("separation").forGetter(RandomSpreadStructurePlacement::separation),
               RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(RandomSpreadStructurePlacement::spreadType)
            )
         )
         .apply(var0, NoMoonVillagePlacement::new)
   );
   public static final StructurePlacementType<NoMoonVillagePlacement> TYPE = () -> CODEC;
   private static final int RADIUS_CHUNKS = 6;
   private static volatile Field biomeSourceField;

   public NoMoonVillagePlacement(
      Vec3i var1, FrequencyReductionMethod var2, float var3, int var4, Optional<ExclusionZone> var5, int var6, int var7, RandomSpreadType var8
   ) {
      super(var1, var2, var3, var4, var5, var6, var7, var8);
   }

   public StructurePlacementType<?> type() {
      return TYPE;
   }

   protected boolean isPlacementChunk(ChunkGeneratorStructureState var1, int var2, int var3) {
      if (!super.isPlacementChunk(var1, var2, var3)) {
         return false;
      } else {
         try {
            BiomeSource var4 = biomeSource(var1);
            if (var4 == null) {
               return true;
            }

            Sampler var5 = var1.randomState().sampler();

            for (byte var6 = -6; var6 <= 6; var6 += 2) {
               for (byte var7 = -6; var7 <= 6; var7 += 2) {
                  int var8 = (var2 + var6) * 4 + 2;
                  int var9 = (var3 + var7) * 4 + 2;
                  if (var4.getNoiseBiome(var8, 16, var9, var5).is(MoonTreesRegion.MOON_TREES)) {
                     return false;
                  }
               }
            }
         } catch (Throwable var10) {
         }

         return true;
      }
   }

   private static BiomeSource biomeSource(ChunkGeneratorStructureState var0) throws Exception {
      Field var1 = biomeSourceField;
      if (var1 == null) {
         for (Field var5 : ChunkGeneratorStructureState.class.getDeclaredFields()) {
            if (BiomeSource.class.isAssignableFrom(var5.getType())) {
               var5.setAccessible(true);
               var1 = var5;
               break;
            }
         }

         biomeSourceField = var1;
      }

      return var1 == null ? null : (BiomeSource)var1.get(var0);
   }
}
