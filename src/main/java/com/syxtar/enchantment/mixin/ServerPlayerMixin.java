package com.syxtar.enchantment.mixin;

import com.syxtar.enchantment.EnchantmentLoreUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
	@Inject(method = "addItem(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), require = 0)
	private void enchantmentdesc$beforeAddItem(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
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
