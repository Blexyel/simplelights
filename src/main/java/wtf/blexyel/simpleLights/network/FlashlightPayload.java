package wtf.blexyel.simpleLights.network;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record FlashlightPayload(UUID player, boolean enabled) implements CustomPacketPayload {
  public static final ResourceLocation FLASHLIGHT_PAYLOAD_ID =
      ResourceLocation.fromNamespaceAndPath("simplelights", "flashlight_payload");
  public static final Type<FlashlightPayload> TYPE = new Type<>(FLASHLIGHT_PAYLOAD_ID);
  public static final StreamCodec<RegistryFriendlyByteBuf, FlashlightPayload> CODEC =
      StreamCodec.composite(
          UUIDUtil.STREAM_CODEC,
          FlashlightPayload::player,
          ByteBufCodecs.BOOL,
          FlashlightPayload::enabled,
          FlashlightPayload::new);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
