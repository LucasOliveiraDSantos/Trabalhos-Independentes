package br.lucas.jadetransmutavel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public final class JadeNetwork {
    private JadeNetwork(){}
    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToServer(JadeTransmutavel.ToggleWingsPayload.TYPE,
            JadeTransmutavel.ToggleWingsPayload.STREAM_CODEC,JadeTransmutavel.ToggleWingsPayload::handle);
    }
}
