package net.somyk.mapartcopyright.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.somyk.mapartcopyright.util.AuthorMethods;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingMenu.class)
public class CraftingMenuMixin {

    @Inject(
            method = "slotChangedCraftingGrid",
            at = @At(value = "TAIL") // Runs at the end of the method after item stack is put in the output slot
    )
    private static void playerCanCopyCheck(AbstractContainerMenu menu, ServerLevel level, Player player, CraftingContainer craftingContainer, ResultContainer resultContainer, RecipeHolder<CraftingRecipe> recipe, CallbackInfo ci)
    {
        ItemStack resultStack = resultContainer.getItem(0);

        if (resultStack.is(Items.FILLED_MAP)) {
            if (!AuthorMethods.canCopy(resultStack, player)) {
                resultContainer.setItem(0, ItemStack.EMPTY);
            }
        }
    }
}