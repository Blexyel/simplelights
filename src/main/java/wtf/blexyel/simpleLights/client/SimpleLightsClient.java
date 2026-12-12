package wtf.blexyel.simpleLights.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import wtf.blexyel.simpleLights.Flashlight;
import wtf.blexyel.simpleLights.SimpleLights;
import wtf.blexyel.simpleLights.items.FlashlightItem;
import wtf.blexyel.simpleLights.network.FlashlightPayload;

public class SimpleLightsClient implements ClientModInitializer {
  private static int syncTicker = 0;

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
                      SimpleLights.LOGGER.info("{}", payload);
                      if (payload.enabled()) Flashlight.enable(payload.player());
                      else Flashlight.disable(payload.player());
                    }));

    WorldRenderEvents.AFTER_ENTITIES.register(
        context -> {
          Minecraft client = Minecraft.getInstance();
          Flashlight.update(client, client.getTimer().getGameTimeDeltaPartialTick(true));
        });

    ClientTickEvents.END_CLIENT_TICK.register(
        client -> {
          if (client.level == null || client.player == null) return;

          if (Flashlight.localOn
              && !(client.player.getMainHandItem().getItem() instanceof FlashlightItem
                  || client.player.getOffhandItem().getItem() instanceof FlashlightItem)) {
            Flashlight.localOn = false;
            Flashlight.disable(client.player.getUUID());
          }

          if (++syncTicker >= 20) { // 20 ticks = 1 second
            syncTicker = 0;
            ClientPlayNetworking.send(
                new FlashlightPayload(client.player.getUUID(), Flashlight.localOn));
          }
        });
  }
}
