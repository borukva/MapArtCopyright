package net.somyk.mapartcopyright.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Objects;

@Mixin(targets = "net/minecraft/world/inventory/CartographyTableMenu$5")
public class CartographyTableMenu$5Mixin {

    // Gets empty bucket after a player takes an empty map
    @WrapOperation(method = "onTake", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/Slot;remove(I)Lnet/minecraft/world/item/ItemStack;", ordinal = 1))
    private ItemStack setEmptyContainer(Slot instance, int amount, Operation<ItemStack> original){
        if(instance.getItem().is(Items.WATER_BUCKET)) {
            instance.set(Items.BUCKET.getDefaultInstance());
            return null;
        } else if (Objects.equals(instance.getItem().getComponents(), PotionContents.createItemStack(Items.POTION, Potions.WATER).getComponents())){
            instance.set(Items.GLASS_BOTTLE.getDefaultInstance());
            return null;
        } else {
            return original.call(instance, amount);
        }
    }
}
