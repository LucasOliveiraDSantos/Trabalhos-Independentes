package br.lucas.jadetransmutavel.client;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = JadeTransmutavel.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class JadeKeyMappings {
    public static final KeyMapping OPEN_WHEEL = new KeyMapping(
            "key.jadetransmutavel.form_wheel", GLFW.GLFW_KEY_R, "key.categories.jadetransmutavel");
    public static final KeyMapping TOGGLE_VEIN = new KeyMapping(
            "key.jadetransmutavel.vein_miner", GLFW.GLFW_KEY_APOSTROPHE, "key.categories.jadetransmutavel");

    private JadeKeyMappings() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_WHEEL);
        event.register(TOGGLE_VEIN);
    }

    @EventBusSubscriber(modid = JadeTransmutavel.MODID, value = Dist.CLIENT)
    public static final class ClientEvents {
        private static boolean veinEnabled;
        private ClientEvents() {}

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (player == null || minecraft.screen != null) return;

            if (OPEN_WHEEL.consumeClick()) {
                if (player.getMainHandItem().is(JadeTransmutavel.TRANSMUTABLE_HEART.get())) {
                    minecraft.setScreen(new FormWheelScreen());
                } else {
                    player.displayClientMessage(Component.translatable("message.jadetransmutavel.hold_heart"), true);
                }
            }

            if (TOGGLE_VEIN.consumeClick()) {
                if (!player.getMainHandItem().is(JadeTransmutavel.TRANSMUTABLE_HEART.get())) {
                    player.displayClientMessage(Component.translatable("message.jadetransmutavel.hold_heart"), true);
                    return;
                }
                veinEnabled = !veinEnabled;
                PacketDistributor.sendToServer(new br.lucas.jadetransmutavel.network.JadeNetwork.ToggleVeinMiner(veinEnabled));
            }
        }
    }
}
