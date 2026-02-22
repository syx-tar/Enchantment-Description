package com.syxtar.enchantment;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static java.nio.file.StandardWatchEventKinds.ENTRY_CREATE;
import static java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY;

public final class EnchantmentDescConfig {
    private static final Gson GSON = new Gson();
    private static final String CONFIG_FILE_NAME = "enchantment.json";
    private static final String DEFAULT_RESOURCE_PATH = "/assets/enchantment/enchantment.json";
    private static final String NEO_ENCHANT_MOD_ID = "mr_neoenchant";
    private static final String NEO_ENCHANT_LANG_PATH = "assets/minecraft/lang/en_us.json";

    private static volatile Map<String, String> descriptionsById = Collections.emptyMap();
    private static volatile Map<String, String> neoDescriptionsByTranslationKey = Collections.emptyMap();

    private EnchantmentDescConfig() {
    }

	public static void init() {
		Path configPath = getConfigPath();
		ensureConfigExists(configPath);
		reload(configPath);
		reloadNeoEnchantDescriptions();
		startWatcherThread(configPath);
	}

	public static String getDescription(ResourceLocation enchantmentId) {
		String direct = descriptionsById.get(enchantmentId.toString());
		if (direct != null) {
			return direct;
		}
		return getNeoEnchantDescription(enchantmentId);
	}

	private static String getNeoEnchantDescription(ResourceLocation enchantmentId) {
		if (neoDescriptionsByTranslationKey.isEmpty()) {
			return null;
		}

		String namespace = enchantmentId.getNamespace();
		String path = enchantmentId.getPath();
		String key = "enchantment." + namespace + "." + path + ".desc";
		String desc = neoDescriptionsByTranslationKey.get(key);
		if (desc != null) {
			return desc;
		}

		int lastSlash = path.lastIndexOf('/');
		if (lastSlash >= 0 && lastSlash + 1 < path.length()) {
			String lastSegment = path.substring(lastSlash + 1);
			String altKey = "enchantment." + namespace + "." + lastSegment + ".desc";
			return neoDescriptionsByTranslationKey.get(altKey);
		}
		return null;
	}

	private static Path getConfigPath() {
		return FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE_NAME);
	}

	private static void ensureConfigExists(Path configPath) {
		if (Files.exists(configPath)) {
			return;
		}

		try {
			Files.createDirectories(configPath.getParent());
			try (InputStream in = EnchantmentDescConfig.class.getResourceAsStream(DEFAULT_RESOURCE_PATH)) {
				if (in == null) {
					Files.writeString(configPath, "{}\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
					return;
				}
				Files.copy(in, configPath, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static void reload(Path configPath) {
		Map<String, String> newMap;
		try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
			newMap = parse(reader);
		} catch (IOException e) {
			newMap = Collections.emptyMap();
		}

		descriptionsById = Collections.unmodifiableMap(newMap);
	}

	private static void reloadNeoEnchantDescriptions() {
		if (!FabricLoader.getInstance().isModLoaded(NEO_ENCHANT_MOD_ID)) {
			neoDescriptionsByTranslationKey = Collections.emptyMap();
			return;
		}

		Map<String, String> out = new HashMap<>();
		try {
			Path langPath = FabricLoader.getInstance()
					.getModContainer(NEO_ENCHANT_MOD_ID)
					.flatMap(container -> container.findPath(NEO_ENCHANT_LANG_PATH))
					.orElse(null);
			if (langPath == null || !Files.exists(langPath)) {
				neoDescriptionsByTranslationKey = Collections.emptyMap();
				return;
			}

			try (Reader reader = Files.newBufferedReader(langPath, StandardCharsets.UTF_8)) {
				JsonElement element = GSON.fromJson(reader, JsonElement.class);
				if (element instanceof JsonObject obj) {
					for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
						String key = entry.getKey();
						if (!key.startsWith("enchantment.") || !key.endsWith(".desc")) {
							continue;
						}
						JsonElement value = entry.getValue();
						if (!(value instanceof JsonPrimitive prim) || !prim.isString()) {
							continue;
						}
						out.put(key, prim.getAsString());
					}
				}
			}
		} catch (IOException ignored) {
			out = Collections.emptyMap();
		}

		neoDescriptionsByTranslationKey = out.isEmpty() ? Collections.emptyMap() : Collections.unmodifiableMap(out);
	}

	private static Map<String, String> parse(Reader reader) {
		JsonElement element = GSON.fromJson(reader, JsonElement.class);
		if (!(element instanceof JsonObject obj)) {
			return Collections.emptyMap();
		}

		Map<String, String> map = new HashMap<>();
		for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
			String key = entry.getKey();
			if (!(entry.getValue() instanceof JsonPrimitive prim) || !prim.isString()) {
				continue;
			}

			ResourceLocation id;
			if (key.indexOf(':') >= 0) {
				id = ResourceLocation.tryParse(key);
			} else {
				id = ResourceLocation.tryParse("minecraft:" + key);
			}
			if (id == null) {
				continue;
			}

			map.put(id.toString(), prim.getAsString());
		}
		return map;
	}

	private static void startWatcherThread(Path configPath) {
		Thread t = new Thread(() -> {
			Path dir = configPath.getParent();
			if (dir == null) {
				return;
			}

			try (WatchService watcher = FileSystems.getDefault().newWatchService()) {
				dir.register(watcher, ENTRY_CREATE, ENTRY_MODIFY);
				while (true) {
					WatchKey key = watcher.take();
					boolean shouldReload = false;
					for (WatchEvent<?> event : key.pollEvents()) {
						Object ctx = event.context();
						if (ctx instanceof Path p && p.getFileName().toString().equals(CONFIG_FILE_NAME)) {
							shouldReload = true;
							break;
						}
					}
					key.reset();
					if (shouldReload) {
						try {
							Thread.sleep(50L);
						} catch (InterruptedException ignored) {
							return;
						}
						reload(configPath);
					}
				}
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			} catch (IOException ignored) {
			}
		}, "EnchantmentDescConfigWatcher");
		t.setDaemon(true);
		t.start();
	}
}
