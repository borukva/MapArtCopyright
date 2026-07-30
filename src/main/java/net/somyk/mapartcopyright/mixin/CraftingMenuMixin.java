package net.somyk.mapartcopyright.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.somyk.mapartcopyright.util.AuthorMethods;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CraftingMenu.class)
public class CraftingMenuMixin {

    @WrapOperation(
        method = "slotChangedCraftingGrid",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/CraftingRecipe;assemble(Lnet/minecraft/world/item/crafting/RecipeInput;)Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private static ItemStack playerCanCopyCheck(CraftingRecipe instance, RecipeInput recipeInput,
        Operation<ItemStack> original, final AbstractContainerMenu menu, final ServerLevel level,
        final Player player)
    {
        ItemStack result = original.call(instance, recipeInput);

        if (result.is(Items.FILLED_MAP)) {
            if (!AuthorMethods.canCopy(result, player)) return ItemStack.EMPTY;
        }

        return result;
    }
}