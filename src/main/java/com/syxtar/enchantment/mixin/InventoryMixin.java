package com.syxtar.enchantment.mixin;

import com.syxtar.enchantment.EnchantmentLoreUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
	@Inject(method = "add(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), require = 0)
	private void enchantmentdesc$beforeAdd(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		refresh(stack);
	}

	@Inject(method = "placeItemBackInInventory(Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"), require = 0)
	private void enchantmentdesc$beforePlaceItemBackInInventory(ItemStack stack, CallbackInfo ci) {
		refresh(stack);
	}

	private static void refresh(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return;
		}

		if (stack.is(Items.ENCHANTED_BOOK)) {
			EnchantmentLoreUtil.refreshEnchantedBookLore(stack);
		} else {
			EnchantmentLoreUtil.refreshItemLore(stack);
		}
	}
}
