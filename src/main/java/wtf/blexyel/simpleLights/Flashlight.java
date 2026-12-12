package wtf.blexyel.simpleLights;

import foundry.veil.api.client.color.Color;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.light.data.AreaLightData;
import foundry.veil.api.client.render.light.renderer.LightRenderHandle;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3d;

public class Flashlight {
  private static final Map<UUID, LightRenderHandle<AreaLightData>> LIGHTS = new HashMap<>();

  private static Minecraft client = Minecraft.getInstance();

  public static boolean localOn = false;

  public static void enable(UUID id) {
    if (LIGHTS.containsKey(id)) return;

    Player player = client.level == null ? null : client.level.getPlayerByUUID(id);
    if (player == null) return;

    Quaternionf orientation =
        new Quaternionf()
            .rotateXYZ(
                (float) -Math.toRadians(player.getXRot()),
                (float) Math.toRadians(player.getYRot()),
                0.0f);

    AreaLightData data = new AreaLightData();
    data.setDistance(45F);
    data.setBrightness(1.5F);
    data.setAngle(1.0F);
    data.setSize(0.5F, 0.5F);
    data.getOrientation().set(orientation);
    data.getPosition().set(player.position().toVector3f());

    LightRenderHandle<AreaLightData> handle =
        VeilRenderSystem.renderer().getLightRenderer().addLight(data);
    handle.getLightData().setColor(Color.WHITE);
    LIGHTS.put(id, handle);
  }

  public static void disable(UUID id) {
    LightRenderHandle<AreaLightData> handle = LIGHTS.remove(id);
    if (handle != null) handle.free();
  }

  public static void clear() {
    for (LightRenderHandle<AreaLightData> handle : LIGHTS.values()) {
      handle.free();
    }
    LIGHTS.clear();
    localOn = false;
  }

  private static long lastNanos = System.nanoTime();

  public static void update(Minecraft client, float partialTick) {
    long now = System.nanoTime();
    float dt = Math.min((now - lastNanos) / 1_000_000_000f, 0.1f);
    lastNanos = now;

    final float TAU = 0.06f;

    LIGHTS
        .entrySet()
        .removeIf(
            e -> {
              Player player =
                  client.level == null ? null : client.level.getPlayerByUUID(e.getKey());
              if (player == null) {
                e.getValue().free();
                return true;
              }

              AreaLightData data = e.getValue().getLightData();

              Vec3 goal = player.getEyePosition(partialTick).add(0, -1, 0);
              Vector3d cur = data.getPosition();
              double dx = goal.x - cur.x, dy = goal.y - cur.y, dz = goal.z - cur.z;
              boolean posAtRest = dx * dx + dy * dy + dz * dz <= 1e-6;

              Quaternionf curRot = new Quaternionf(data.getOrientation());
              Quaternionf target =
                  new Quaternionf()
                      .rotateXYZ(
                          (float) -Math.toRadians(player.getViewXRot(partialTick)),
                          (float) Math.toRadians(player.getViewYRot(partialTick)),
                          0.0f);
              if (curRot.dot(target) < 0) {
                target.set(-target.x, -target.y, -target.z, -target.w);
              }
              boolean rotAtRest = curRot.equals(target, 1e-6f);

              if (posAtRest && rotAtRest) {
                return false;
              }

              float alpha = 1f - (float) Math.exp(-dt / TAU);

              if (posAtRest) {
                data.getPositionMutable().set(goal.x, goal.y, goal.z);
              } else {
                data.getPositionMutable()
                    .set(cur.x + dx * alpha, cur.y + dy * alpha, cur.z + dz * alpha);
              }

              if (rotAtRest) {
                data.getOrientation().set(target);
              } else {
                data.getOrientation().set(new Quaternionf(curRot).slerp(target, alpha));
              }

              return false;
            });
  }
}
