package wtf.blexyel.simpleLights.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import wtf.blexyel.simpleLights.Flashlight;
import wtf.blexyel.simpleLights.network.FlashlightPayload;

public class SimpleLightsClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Flashlight.clear());

    ClientPlayNetworking.registerGlobalReceiver(
        FlashlightPayload.TYPE,
        (payload, context) ->
            context
                .client()
                .execute(
                    () -> {
                      if (payload.enabled()) Flashlight.enable(payload.player());
                      else Flashlight.disable(payload.player());
                    }));

    WorldRenderEvents.AFTER_ENTITIES.register(
        context -> {
          Minecraft client = Minecraft.getInstance();
          Flashlight.update(client, client.getTimer().getGameTimeDeltaPartialTick(true));
        });
  }
}
