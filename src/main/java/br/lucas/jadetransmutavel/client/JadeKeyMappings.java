package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.client.anim.CinematicFx;
import br.lucas.jadetransmutavel.client.transmutation.TransmutationHud;
import br.lucas.jadetransmutavel.client.transmutation.TransmutationHuds;
import br.lucas.jadetransmutavel.network.JadeNetwork;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Optional;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
public final class JadeKeyMappings {
   public static final KeyMapping OPEN_WHEEL = new KeyMapping("key.jadetransmutavel.form_wheel", 82, "key.categories.jadetransmutavel");
   public static final KeyMapping TOGGLE_VEIN = new KeyMapping("key.jadetransmutavel.vein_miner", 39, "key.categories.jadetransmutavel");
   public static final KeyMapping OPEN_MENU = new KeyMapping("key.jadetransmutavel.main_menu", 321, "key.categories.jadetransmutavel");

   private JadeKeyMappings() {
   }

   @SubscribeEvent
   public static void register(RegisterKeyMappingsEvent var0) {
      var0.register(OPEN_WHEEL);
      var0.register(TOGGLE_VEIN);
      var0.register(OPEN_MENU);
   }

   @SubscribeEvent
   public static void registerClientCommands(RegisterClientCommandsEvent var0) {
      var0.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("onyx").then(Commands.literal("menu").executes(var0x -> {
         Minecraft.getInstance().setScreen(new MainMenuScreen());
         return 1;
      })));
   }

   @EventBusSubscriber(modid = "jadetransmutavel", value = Dist.CLIENT)
   public static final class ClientEvents {
      private static boolean veinEnabled;

      private ClientEvents() {
      }

      @SubscribeEvent
      public static void onClientTick(Post var0) {
         Minecraft var1 = Minecraft.getInstance();
         LocalPlayer var2 = var1.player;
         if (var2 != null) {
            if (JadeKeyMappings.OPEN_MENU.consumeClick()) {
               if (var1.screen instanceof MainMenuScreen) {
                  var1.setScreen(null);
               } else if (var1.screen == null && !CinematicFx.isPlaying()) {
                  var1.setScreen(new MainMenuScreen());
               }
            }

            if (var1.screen == null) {
               if (!CinematicFx.isPlaying()) {
                  if (JadeKeyMappings.OPEN_WHEEL.consumeClick()) {
                     Optional var3 = TransmutationHuds.resolve(var2.getMainHandItem());
                     if (var3.isPresent()) {
                        var1.setScreen(((TransmutationHud)var3.get()).createScreen(var2.getMainHandItem()));
                     } else {
                        var2.displayClientMessage(Component.translatable("message.jadetransmutavel.hold_transmutable"), true);
                     }
                  }

                  if (JadeKeyMappings.TOGGLE_VEIN.consumeClick()) {
                     if (!var2.getMainHandItem().is((Item)JadeTransmutavel.TRANSMUTABLE_HEART.get())) {
                        var2.displayClientMessage(Component.translatable("message.jadetransmutavel.hold_heart"), true);
                        return;
                     }

                     veinEnabled = !veinEnabled;
                     PacketDistributor.sendToServer(new JadeNetwork.ToggleVeinMiner(veinEnabled), new CustomPacketPayload[0]);
                  }
               }
            }
         }
      }
   }
}
