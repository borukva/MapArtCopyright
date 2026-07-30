package net.somyk.mapartcopyright.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.somyk.mapartcopyright.util.AuthorMethods;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CartographyTableMenu.class)
public class CartographyTableMenuMixin {

    @Unique
    private Player playerEntity;

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void getPlayerEntity(int syncId, Inventory inventory, ContainerLevelAccess context, CallbackInfo ci) {
        playerEntity = inventory.player;
    }

    // method_17382 -> updateRecipeResult
    @ModifyExpressionValue(method = "lambda$setupResultSlot$0", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;copyWithCount(I)Lnet/minecraft/world/item/ItemStack;", ordinal = 2))
    private ItemStack playerCanCopyCheck(ItemStack original) {
        if (AuthorMethods.canCopy(original, playerEntity)) {
            return original.copyWithCount(2);
        }
        return ItemStack.EMPTY;
    }

}