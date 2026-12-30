package br.lucas.jadetransmutavel.network;

import br.lucas.jadetransmutavel.JadeTransmutavel;
import br.lucas.jadetransmutavel.item.TransmutableItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class JadeNetwork {
    private JadeNetwork() {}

    public record SelectForm(String form) implements CustomPacketPayload {
        public static final Type<SelectForm> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID, "select_form"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SelectForm> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.STRING_UTF8, SelectForm::form, SelectForm::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record ToggleVeinMiner(boolean enabled) implements CustomPacketPayload {
        public static final Type<ToggleVeinMiner> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID, "toggle_vein_miner"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ToggleVeinMiner> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL, ToggleVeinMiner::enabled, ToggleVeinMiner::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record ToggleAutoTransform(boolean enabled) implements CustomPacketPayload {
        public static final Type<ToggleAutoTransform> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(JadeTransmutavel.MODID, "toggle_auto_transform"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ToggleAutoTransform> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL, ToggleAutoTransform::enabled, ToggleAutoTransform::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2")
                .playToServer(SelectForm.TYPE, SelectForm.STREAM_CODEC, JadeNetwork::handleSelectForm)
                .playToServer(ToggleVeinMiner.TYPE, ToggleVeinMiner.STREAM_CODEC, JadeNetwork::handleVeinToggle)\n                .playToServer(ToggleAutoTransform.TYPE, ToggleAutoTransform.STREAM_CODEC, JadeNetwork::handleAutoTransform);
    }

    private static void handleSelectForm(SelectForm payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() instanceof TransmutableItem) {
                TransmutableItem.setForm(stack, payload.form(), player);
            }
        });
    }

    private static void handleAutoTransform(ToggleAutoTransform payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof TransmutableItem)) {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "message.jadetransmutavel.hold_heart"), true);
                return;
            }
            TransmutableItem.setAutoTransformEnabled(stack, payload.enabled(), player);
        });
    }

    private static void handleVeinToggle(ToggleVeinMiner payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof TransmutableItem) || TransmutableItem.getLevel(stack) < 3) {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "message.jadetransmutavel.vein_locked"), true);
                return;
            }
            player.getPersistentData().putBoolean("JadeVeinMiner", payload.enabled());
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    payload.enabled() ? "message.jadetransmutavel.vein_on" : "message.jadetransmutavel.vein_off"), true);
        });
    }
}
