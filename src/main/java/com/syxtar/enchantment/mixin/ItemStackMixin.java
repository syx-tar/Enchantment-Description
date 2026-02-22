package com.syxtar.enchantment.mixin;

import com.syxtar.enchantment.EnchantmentLoreUtil;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public final class ItemStackMixin {
	@Inject(method = "enchant", at = @At("RETURN"))
	private void enchantmentdesc$afterEnchant(Holder<Enchantment> enchantment, int level, CallbackInfo ci) {
		ItemStack self = (ItemStack)(Object)this;
		if (self.is(Items.ENCHANTED_BOOK)) {
			EnchantmentLoreUtil.refreshEnchantedBookLore(self);
		} else {
			EnchantmentLoreUtil.refreshItemLore(self);
		}
	}
}
