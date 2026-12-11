package wtf.blexyel.simpleLights;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import wtf.blexyel.simpleLights.items.Items;
import wtf.blexyel.simpleLights.network.FlashlightPayload;

public class SimpleLights implements ModInitializer {
  @Override
  public void onInitialize() {
    PayloadTypeRegistry.playC2S().register(FlashlightPayload.TYPE, FlashlightPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(FlashlightPayload.TYPE, FlashlightPayload.CODEC);

    ServerPlayNetworking.registerGlobalReceiver(
        FlashlightPayload.TYPE,
        (payload, context) -> {
          ServerPlayer sender = context.player();
          FlashlightPayload relay = new FlashlightPayload(sender.getUUID(), payload.enabled());
          for (ServerPlayer other : PlayerLookup.tracking(sender)) {
            ServerPlayNetworking.send(other, relay);
          }
        });

    Items.initialize();
  }
}
