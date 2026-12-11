package wtf.blexyel.simpleLights.items;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import wtf.blexyel.simpleLights.Flashlight;
import wtf.blexyel.simpleLights.network.FlashlightPayload;

public class FlashlightItem extends Item {
  public FlashlightItem(Properties properties) {
    super(properties);
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {

    if (level.isClientSide()) {
      Flashlight.localOn = !Flashlight.localOn;

      if (Flashlight.localOn) Flashlight.enable(player.getUUID());
      else Flashlight.disable(player.getUUID());

      ClientPlayNetworking.send(new FlashlightPayload(player.getUUID(), Flashlight.localOn));
    }

    return InteractionResultHolder.success(player.getItemInHand(hand));
  }
}
