package net.somyk.mapartcopyright.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.somyk.mapartcopyright.util.AuthorMethods;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;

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

    @WrapOperation(method = "lambda$setupResultSlot$0", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/ResultContainer;removeItemNoUpdate(I)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack checkIfWaterContainer(ResultContainer instance, int slot, Operation<ItemStack> original, ItemStack map, ItemStack item, ItemStack oldResult, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {

        if (item.is(Items.WATER_BUCKET) || Objects.equals(item.get(DataComponents.POTION_CONTENTS), PotionContents.createItemStack(Items.POTION, Potions.WATER).get(DataComponents.POTION_CONTENTS))) {
            instance.setItem(slot, Items.MAP.getDefaultInstance());
            return ItemStack.EMPTY;
        } else {
            return original.call(instance, slot);
        }
    }
}