package wtf.blexyel.simpleLights.items;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class Items {
  public static final Item FLASHLIGHT =
      register(new FlashlightItem(new Properties().stacksTo(1)), "flashlight");

  public static Item register(Item item, String id) {
    ResourceLocation itemID = ResourceLocation.fromNamespaceAndPath("simplelights", id);

    return Registry.register(BuiltInRegistries.ITEM, itemID, item);
  }

  public static void initialize() {
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.REDSTONE_BLOCKS)
        .register((itemGroup) -> itemGroup.accept(Items.FLASHLIGHT));

    System.out.println("OK: simpleLights.items.initialize");
  }
}
