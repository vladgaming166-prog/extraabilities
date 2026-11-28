package com.extraabilities.client.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.config.ClientConfig;
import com.extraabilities.config.Presets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

public final class ConfigStore {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final ClientConfig CONFIG = new ClientConfig();

	private ConfigStore() {
	}

	public static ClientConfig get() {
		return CONFIG;
	}

	public static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("extraabilities.json");
	}

	public static void load() {
		Path path = file();
		if (!Files.isRegularFile(path)) {
			Presets.apply(CONFIG, "BALANCED");
			save();
			return;
		}
		try (Reader reader = Files.newBufferedReader(path)) {
			ClientConfig loaded = GSON.fromJson(reader, ClientConfig.class);
			if (loaded != null) {
				CONFIG.copyFrom(loaded);
			}
			Presets.clamp(CONFIG);
		} catch (Exception exception) {
			ExtraAbilities.LOGGER.error("Could not read ExtraAbilities config", exception);
			Presets.apply(CONFIG, "BALANCED");
		}
	}

	public static void save() {
		Presets.clamp(CONFIG);
		Path path = file();
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(CONFIG, writer);
			}
		} catch (IOException exception) {
			ExtraAbilities.LOGGER.error("Could not save ExtraAbilities config", exception);
		}
	}
}
