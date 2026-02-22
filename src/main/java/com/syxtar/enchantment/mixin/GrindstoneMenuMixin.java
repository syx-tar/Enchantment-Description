package com.syxtar.enchantment.mixin;

import com.syxtar.enchantment.EnchantmentLoreUtil;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {
	@Inject(method = "createResult", at = @At("RETURN"), require = 0)
	private void enchantmentdesc$afterCreateResult(CallbackInfo ci) {
		AbstractContainerMenu self = (AbstractContainerMenu)(Object)this;
		refreshSlot(self.getSlot(0));
		refreshSlot(self.getSlot(1));
		refreshSlot(self.getSlot(2));
	}

	private static void refreshSlot(Slot slot) {
		ItemStack stack = slot.getItem();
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
