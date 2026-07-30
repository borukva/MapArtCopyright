package net.somyk.mapartcopyright.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;

import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;
import net.somyk.mapartcopyright.util.ItemTags;
import org.jspecify.annotations.NonNull;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider registryLookup, @NonNull RecipeOutput exporter) {
        return new RecipeProvider(registryLookup, exporter) {
            @Override
            public void buildRecipes() {

                shapeless(RecipeCategory.MISC, Items.MAP, 1)
                    .requires(Items.FILLED_MAP)
                    .requires(ItemTags.WATER_ITEMS)
                    .unlockedBy("item1", InventoryChangeTrigger.TriggerInstance.hasItems(Items.FILLED_MAP))
                    .save(output);

            }
        };
    }

    @Override
    public @NonNull String getName() {
        return "ModRecipeProvider";
    }

}