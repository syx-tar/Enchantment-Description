package com.syxtar.enchantment.mixin;

import com.syxtar.enchantment.EnchantmentLoreUtil;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
	@Inject(method = "createResult", at = @At("RETURN"))
	private void enchantmentdesc$afterCreateResult(CallbackInfo ci) {
		Slot outSlot = ((AbstractContainerMenu)(Object)this).getSlot(2);
		ItemStack result = outSlot.getItem();
		if (result == null || result.isEmpty()) {
			return;
		}

		if (result.is(Items.ENCHANTED_BOOK)) {
			EnchantmentLoreUtil.refreshEnchantedBookLore(result);
		} else {
			EnchantmentLoreUtil.refreshItemLore(result);
		}

		outSlot.set(result);
	}
}
