package com.syxtar.enchantment;

import net.fabricmc.api.ModInitializer;

public final class Enchantment implements ModInitializer {
	public static final String MOD_ID = "enchantment";

	@Override
	public void onInitialize() {
		EnchantmentDescConfig.init();
	}
}