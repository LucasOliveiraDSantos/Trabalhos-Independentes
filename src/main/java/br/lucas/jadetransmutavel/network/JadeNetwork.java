package br.lucas.jadetransmutavel.network;

import br.lucas.jadetransmutavel.client.anim.CinematicFx;
import br.lucas.jadetransmutavel.entity.StoneJadeGuardian;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class JadeNetwork {
   private JadeNetwork() {
   }

   public static void register(RegisterPayloadHandlersEvent var0) {
      var0.registrar("10")
         .playToServer(JadeNetwork.SelectForm.TYPE, JadeNetwork.SelectForm.STREAM_CODEC, JadeNetwork::handleSelectForm)
         .playToServer(JadeNetwork.SelectArmor.TYPE, JadeNetwork.SelectArmor.STREAM_CODEC, JadeNetwork::handleSelectArmor)
         .playToServer(JadeNetwork.ToggleVeinMiner.TYPE, JadeNetwork.ToggleVeinMiner.STREAM_CODEC, JadeNetwork::handleVeinToggle)
         .playToClient(JadeNetwork.GuardianSpawnCinematic.TYPE, JadeNetwork.GuardianSpawnCinematic.STREAM_CODEC, JadeNetwork::handleGuardianSpawn)
         .playToServer(JadeNetwork.CinematicControl.TYPE, JadeNetwork.CinematicControl.STREAM_CODEC, JadeNetwork::handleCinematicControl);
   }

   private static void handleGuardianSpawn(JadeNetwork.GuardianSpawnCinematic var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (FMLEnvironment.dist == Dist.CLIENT) {
            CinematicFx.playGuardianSpawn(new Vec3(var0.x(), var0.y(), var0.z()), var0.entityId());
         }
      });
   }

   private static void handleCinematicControl(JadeNetwork.CinematicControl var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var1.player() instanceof ServerPlayer var2) {
            if (var2.serverLevel().getEntity(var0.entityId()) instanceof StoneJadeGuardian var4) {
               if (var0.action() == 1) {
                  var4.holdCutscene(var2);
               } else {
                  var4.releasePlayer(var2);
               }
            }
         }
      });
   }

   private static void handleSelectForm(JadeNetwork.SelectForm var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var1.player() instanceof ServerPlayer var2) {
            ItemStack var4 = var2.getMainHandItem();
            if (var4.getItem() instanceof TransmutableItem) {
               TransmutableItem.setForm(var4, var0.form(), var2);
            }
         }
      });
   }

   private static void handleSelectArmor(JadeNetwork.SelectArmor var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var1.player() instanceof ServerPlayer var2) {
            ItemStack var4 = var2.getMainHandItem();
            if (var4.getItem() instanceof TransmutableItem) {
               TransmutableItem.selectArmorMode(var4, var2, var0.mode());
            }
         }
      });
   }

   private static void handleVeinToggle(JadeNetwork.ToggleVeinMiner var0, IPayloadContext var1) {
      var1.enqueueWork(
         () -> {
            if (var1.player() instanceof ServerPlayer var2) {
               ItemStack var4 = var2.getMainHandItem();
               if (var4.getItem() instanceof TransmutableItem && TransmutableItem.getLevel(var4) >= 3) {
                  pd(var2).putBoolean("JadeVeinMiner", var0.enabled());
                  var2.displayClientMessage(
                     Component.translatable(var0.enabled() ? "message.jadetransmutavel.vein_on" : "message.jadetransmutavel.vein_off"), true
                  );
               } else {
                  var2.displayClientMessage(Component.translatable("message.jadetransmutavel.vein_locked"), true);
               }
            }
         }
      );
   }

   private static CompoundTag pd(Player var0) {
      try {
         return (CompoundTag)var0.getClass().getMethod("getPersistentData").invoke(var0);
      } catch (ReflectiveOperationException var2) {
         throw new IllegalStateException("getPersistentData indisponível", var2);
      }
   }

   public record CinematicControl(int entityId, int action) implements CustomPacketPayload {
      public static final Type<JadeNetwork.CinematicControl> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "cinematic_control"));
      public static final StreamCodec<RegistryFriendlyByteBuf, JadeNetwork.CinematicControl> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.INT, JadeNetwork.CinematicControl::entityId, ByteBufCodecs.INT, JadeNetwork.CinematicControl::action, JadeNetwork.CinematicControl::new
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record GuardianSpawnCinematic(double x, double y, double z, int entityId) implements CustomPacketPayload {
      public static final Type<JadeNetwork.GuardianSpawnCinematic> TYPE = new Type(
         ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "guardian_spawn_cinematic")
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, JadeNetwork.GuardianSpawnCinematic> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.DOUBLE,
         JadeNetwork.GuardianSpawnCinematic::x,
         ByteBufCodecs.DOUBLE,
         JadeNetwork.GuardianSpawnCinematic::y,
         ByteBufCodecs.DOUBLE,
         JadeNetwork.GuardianSpawnCinematic::z,
         ByteBufCodecs.INT,
         JadeNetwork.GuardianSpawnCinematic::entityId,
         JadeNetwork.GuardianSpawnCinematic::new
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record SelectArmor(String mode) implements CustomPacketPayload {
      public static final Type<JadeNetwork.SelectArmor> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "select_armor"));
      public static final StreamCodec<RegistryFriendlyByteBuf, JadeNetwork.SelectArmor> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8, JadeNetwork.SelectArmor::mode, JadeNetwork.SelectArmor::new
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record SelectForm(String form) implements CustomPacketPayload {
      public static final Type<JadeNetwork.SelectForm> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "select_form"));
      public static final StreamCodec<RegistryFriendlyByteBuf, JadeNetwork.SelectForm> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8, JadeNetwork.SelectForm::form, JadeNetwork.SelectForm::new
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record ToggleVeinMiner(boolean enabled) implements CustomPacketPayload {
      public static final Type<JadeNetwork.ToggleVeinMiner> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("jadetransmutavel", "toggle_vein_miner"));
      public static final StreamCodec<RegistryFriendlyByteBuf, JadeNetwork.ToggleVeinMiner> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.BOOL, JadeNetwork.ToggleVeinMiner::enabled, JadeNetwork.ToggleVeinMiner::new
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }
}
