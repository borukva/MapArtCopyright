package net.somyk.mapartcopyright.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.somyk.mapartcopyright.MapArtCopyright;

public final class ItemTags {
  public static final TagKey<Item> WATER_ITEMS = of("water_items");

  private static TagKey<Item> of(String path) {
    return TagKey.create(Registries.ITEM, MapArtCopyright.id(path));
  }
}
