package net.somyk.mapartcopyright.datagen;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.somyk.mapartcopyright.util.ItemTags;
import org.jetbrains.annotations.NotNull;

public class ModItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
  public ModItemTagProvider(
      FabricPackOutput output,
      CompletableFuture<Provider> registriesFuture) {
    super(output, registriesFuture);
  }

  @Override
  protected void addTags(@NotNull HolderLookup.Provider arg) {
    this.builder(ItemTags.WATER_ITEMS)
        .add(get(Items.POTION))
        .add(get(Items.WATER_BUCKET));
  }

  private ResourceKey<Item> get(Item item) {
    return BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow();
  }

}
