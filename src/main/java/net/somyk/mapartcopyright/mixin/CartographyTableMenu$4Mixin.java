package net.somyk.mapartcopyright.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Objects;

import static net.somyk.mapartcopyright.util.ModConfig.*;

@Mixin(targets = "net/minecraft/world/inventory/CartographyTableMenu$4")
public class CartographyTableMenu$4Mixin {

    @ModifyReturnValue(method = "mayPlace", at = @At("RETURN"))
    private boolean canInsert(boolean original, ItemStack stack) {
        return original || (getBooleanValue(cleanMap) && (stack.is(Items.WATER_BUCKET) || Objects.equals(stack.getComponents(), PotionContents.createItemStack(Items.POTION, Potions.WATER).getComponents())));
    }
}