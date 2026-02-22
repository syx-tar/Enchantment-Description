package com.syxtar.enchantment;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.List;

 public final class EnchantmentLoreUtil {
	private EnchantmentLoreUtil() {
	}

	public static void refreshEnchantedBookLore(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return;
		}

		ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
		ItemEnchantments regular = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
		boolean useStored = !stored.isEmpty() || regular.isEmpty();
		ItemEnchantments ench = useStored ? stored : regular;

		if (ench.isEmpty()) {
			stack.remove(DataComponents.LORE);
			if (useStored) {
				stack.set(DataComponents.STORED_ENCHANTMENTS, stored.withTooltip(true));
			} else {
				stack.set(DataComponents.ENCHANTMENTS, regular.withTooltip(true));
			}
			return;
		}

		List<Component> lines = buildEnchantLoreLines(ench);
		if (lines.isEmpty()) {
			stack.remove(DataComponents.LORE);
			if (useStored) {
				stack.set(DataComponents.STORED_ENCHANTMENTS, stored.withTooltip(true));
			} else {
				stack.set(DataComponents.ENCHANTMENTS, regular.withTooltip(true));
			}
			return;
		}

		if (useStored) {
			stack.set(DataComponents.STORED_ENCHANTMENTS, stored.withTooltip(false));
		} else {
			stack.set(DataComponents.ENCHANTMENTS, regular.withTooltip(false));
		}
		stack.set(DataComponents.LORE, new ItemLore(lines));
	}

	public static void refreshItemLore(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return;
		}

		ItemEnchantments ench = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
		if (ench.isEmpty()) {
			stack.remove(DataComponents.LORE);
			stack.set(DataComponents.ENCHANTMENTS, ench.withTooltip(true));
			return;
		}

		List<Component> lines = buildEnchantLoreLines(ench);
		if (lines.isEmpty()) {
			stack.remove(DataComponents.LORE);
			stack.set(DataComponents.ENCHANTMENTS, ench.withTooltip(true));
			return;
		}

		stack.set(DataComponents.ENCHANTMENTS, ench.withTooltip(false));
		stack.set(DataComponents.LORE, new ItemLore(lines));
	}

	private static List<Component> buildEnchantLoreLines(ItemEnchantments enchantments) {
		List<Component> lines = new ArrayList<>();
		boolean first = true;
		for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
			Holder<Enchantment> holder = entry.getKey();
			int level = entry.getIntValue();
			ResourceLocation id = holder.unwrapKey().map(resourceKey -> resourceKey.location()).orElse(null);
			if (id == null) {
				continue;
			}

			String desc = EnchantmentDescConfig.getDescription(id);
			if (desc == null || desc.isBlank()) {
				continue;
			}

			if (!first) {
				lines.add(Component.literal(""));
			}
			first = false;

			lines.add(Enchantment.getFullname(holder, level));
			for (String part : wrap(desc, 42)) {
				lines.add(Component.literal(stylize(part)));
			}
		}
		return lines;
	}

	private static String stylize(String input) {
		if (input == null || input.isEmpty()) {
			return input;
		}

		StringBuilder out = new StringBuilder(input.length());
		for (int i = 0; i < input.length(); i++) {
			char c = input.charAt(i);
			int codePoint = -1;
			if (c >= 'A' && c <= 'Z') {
				codePoint = 0x1D670 + (c - 'A');
			} else if (c >= 'a' && c <= 'z') {
				codePoint = 0x1D68A + (c - 'a');
			}

			if (codePoint >= 0) {
				out.append(Character.toChars(codePoint));
			} else {
				out.append(c);
			}
		}
		return out.toString();
	}

	private static List<String> wrap(String text, int maxLen) {
		List<String> out = new ArrayList<>();
		String remaining = text.strip();
		while (!remaining.isEmpty()) {
			if (remaining.length() <= maxLen) {
				out.add(remaining);
				break;
			}

			int breakAt = remaining.lastIndexOf(' ', maxLen);
			if (breakAt <= 0) {
				breakAt = maxLen;
			}

			String line = remaining.substring(0, breakAt).strip();
			if (!line.isEmpty()) {
				out.add(line);
			}
			remaining = remaining.substring(breakAt).strip();
		}
		return out;
	}
}
