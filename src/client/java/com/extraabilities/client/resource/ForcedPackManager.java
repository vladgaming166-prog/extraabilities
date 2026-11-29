package com.extraabilities.client.resource;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.ui.NotificationManager;
import com.extraabilities.net.DownloadChecks;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

public final class ForcedPackManager {
	public static final String PACK_ID = "file/" + ExtraAbilities.PACK_FILE_NAME;
	private static final int MAX_BYTES = 64 * 1024 * 1024;
	private static final AtomicBoolean BUSY = new AtomicBoolean();
	private static final HttpClient HTTP = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(15)).build();
	private static volatile long nextAttempt;
	private static volatile boolean pendingActivate;
	private static int tick;

	private ForcedPackManager() {
	}

	public static void start() {
		request(true);
	}

	public static void tick() {
		tick++;
		if (System.currentTimeMillis() >= nextAttempt) {
			request(false);
		}
		if (pendingActivate && safeToEnforce()) {
			activate();
		} else if (tick % 40 == 0 && safeToEnforce()) {
			enforceSelection();
		}
	}

	public static List<String> filterIds(Collection<?> incoming) {
		List<String> kept = new ArrayList<>();
		boolean highContrast = highContrastEnabled();
		for (Object value : incoming) {
			if (!(value instanceof String id) || id.isBlank()) {
				continue;
			}
			if (id.equals(PACK_ID) || id.equals("high_contrast") || id.equals("programmer_art")) {
				continue;
			}
			if (id.startsWith("file/")) {
				continue;
			}
			kept.add(id);
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft != null && minecraft.getResourcePackRepository().getPack(PACK_ID) != null) {
			kept.add(PACK_ID);
		}
		if (highContrast) {
			kept.add("high_contrast");
		}
		return kept;
	}

	public static boolean allowAdd(String id) {
		if (id == null) {
			return false;
		}
		if (id.equals(PACK_ID)) {
			return true;
		}
		if (id.equals("high_contrast")) {
			return highContrastEnabled();
		}
		return !id.startsWith("file/") && !id.equals("programmer_art");
	}

	public static boolean allowRemove(String id) {
		return id != null && !id.equals(PACK_ID);
	}

	public static void enforceSelection() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null || minecraft.options == null) {
			return;
		}
		PackRepository repository = minecraft.getResourcePackRepository();
		List<String> current = new ArrayList<>();
		for (Pack pack : repository.getSelectedPacks()) {
			current.add(pack.getId());
		}
		List<String> desired = filterIds(current);
		if (current.equals(desired)) {
			return;
		}
		repository.setSelected(desired);
		minecraft.options.updateResourcePacks(repository);
	}

	private static boolean safeToEnforce() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft != null && minecraft.getConnection() == null && !(minecraft.screen instanceof net.minecraft.client.gui.screens.ConnectScreen);
	}

	private static boolean highContrastEnabled() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft != null && minecraft.options != null && Boolean.TRUE.equals(minecraft.options.highContrast().get());
	}

	private static void request(boolean announce) {
		if (!BUSY.compareAndSet(false, true)) {
			return;
		}
		nextAttempt = System.currentTimeMillis() + 10_000L;
		Thread.ofVirtual().name("ExtraAbilities-Pack").start(() -> {
			try {
				Path installed = installedPath();
				Path cache = cachePath();
				Files.createDirectories(installed.getParent());
				Files.createDirectories(cache.getParent());
				if (valid(installed)) {
					if (!valid(cache)) {
						Files.copy(installed, cache, StandardCopyOption.REPLACE_EXISTING);
					}
					return;
				}
				if (valid(cache)) {
					Files.copy(cache, installed, StandardCopyOption.REPLACE_EXISTING);
					Minecraft.getInstance().execute(ForcedPackManager::activate);
					return;
				}
				Path temp = cache.resolveSibling("ExtraAbilities.zip.part");
				HttpRequest request = HttpRequest.newBuilder(URI.create(ExtraAbilities.PACK_URL))
					.timeout(Duration.ofSeconds(90))
					.header("User-Agent", "ExtraAbilities/1.0")
					.GET()
					.build();
				HttpResponse<InputStream> response = HTTP.send(request, HttpResponse.BodyHandlers.ofInputStream());
				if (response.statusCode() != 200) {
					throw new IllegalStateException("HTTP " + response.statusCode());
				}
				try (InputStream input = response.body()) {
					BackgroundManager.copyLimited(input, temp, MAX_BYTES);
				}
				String hash = DownloadChecks.sha256(temp);
				if (!DownloadChecks.sameHash(hash, ExtraAbilities.PACK_SHA256)) {
					Files.deleteIfExists(temp);
					throw new IllegalStateException("Resource pack hash did not match");
				}
				DownloadChecks.requireResourcePack(temp);
				Files.move(temp, cache, StandardCopyOption.REPLACE_EXISTING);
				Files.copy(cache, installed, StandardCopyOption.REPLACE_EXISTING);
				Minecraft.getInstance().execute(ForcedPackManager::activate);
				NotificationManager.push("ExtraAbilities resource pack installed");
			} catch (Exception exception) {
				nextAttempt = System.currentTimeMillis() + 30_000L;
				ExtraAbilities.LOGGER.warn("Resource pack install failed: {}", exception.toString());
				if (announce) {
					NotificationManager.push("Resource pack download failed. Retrying.");
				}
			} finally {
				BUSY.set(false);
			}
		});
	}

	private static void activate() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null) {
			return;
		}
		if (!safeToEnforce()) {
			pendingActivate = true;
			return;
		}
		pendingActivate = false;
		minecraft.getResourcePackRepository().reload();
		enforceSelection();
	}

	private static boolean valid(Path path) {
		try {
			if (!Files.isRegularFile(path)) {
				return false;
			}
			if (!DownloadChecks.sameHash(DownloadChecks.sha256(path), ExtraAbilities.PACK_SHA256)) {
				return false;
			}
			DownloadChecks.requireResourcePack(path);
			return true;
		} catch (Exception exception) {
			return false;
		}
	}

	private static Path installedPath() {
		return Minecraft.getInstance().getResourcePackDirectory().resolve(ExtraAbilities.PACK_FILE_NAME);
	}

	private static Path cachePath() {
		return FabricLoader.getInstance().getConfigDir().resolve("extraabilities").resolve(ExtraAbilities.PACK_FILE_NAME);
	}
}
