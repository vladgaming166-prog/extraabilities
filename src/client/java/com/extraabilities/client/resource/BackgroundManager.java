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
import java.util.concurrent.atomic.AtomicBoolean;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.ui.NotificationManager;
import com.extraabilities.net.DownloadChecks;
import com.mojang.blaze3d.platform.NativeImage;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class BackgroundManager {
	public static final Identifier TEXTURE = ExtraAbilities.id("dynamic/menu_background");
	private static final int MAX_BYTES = 16 * 1024 * 1024;
	private static final AtomicBoolean BUSY = new AtomicBoolean();
	private static final HttpClient HTTP = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(12)).build();

	private static volatile boolean ready;
	private static volatile int width = 1;
	private static volatile int height = 1;
	private static volatile long nextAttempt;

	private BackgroundManager() {
	}

	public static boolean hasImage() {
		return ready;
	}

	public static Identifier texture() {
		return TEXTURE;
	}

	public static int width() {
		return width;
	}

	public static int height() {
		return height;
	}

	public static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("extraabilities").resolve("menu-background.png");
	}

	public static void start() {
		loadExisting();
		request(true);
	}

	public static void tick() {
		if (!ready && System.currentTimeMillis() >= nextAttempt) {
			request(false);
		}
	}

	private static void loadExisting() {
		if (DownloadChecks.isPng(file())) {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft != null) {
				minecraft.execute(BackgroundManager::upload);
			}
		}
	}

	private static void request(boolean announce) {
		if (!BUSY.compareAndSet(false, true)) {
			return;
		}
		nextAttempt = System.currentTimeMillis() + 30_000L;
		Thread.ofVirtual().name("ExtraAbilities-Background").start(() -> {
			try {
				Path destination = file();
				Files.createDirectories(destination.getParent());
				Path temp = destination.resolveSibling("menu-background.png.part");
				HttpRequest request = HttpRequest.newBuilder(URI.create(ExtraAbilities.BACKGROUND_URL))
					.timeout(Duration.ofSeconds(30))
					.header("User-Agent", "ExtraAbilities/1.0")
					.GET()
					.build();
				HttpResponse<InputStream> response = HTTP.send(request, HttpResponse.BodyHandlers.ofInputStream());
				if (response.statusCode() != 200) {
					throw new IllegalStateException("HTTP " + response.statusCode());
				}
				try (InputStream input = response.body()) {
					copyLimited(input, temp, MAX_BYTES);
				}
				if (!DownloadChecks.isPng(temp)) {
					Files.deleteIfExists(temp);
					if (announce) {
						NotificationManager.push("Menu background is unavailable. Retrying.");
					}
					return;
				}
				Files.move(temp, destination, StandardCopyOption.REPLACE_EXISTING);
				Minecraft.getInstance().execute(BackgroundManager::upload);
			} catch (Exception exception) {
				ExtraAbilities.LOGGER.warn("Menu background download failed: {}", exception.toString());
				if (announce) {
					NotificationManager.push("Menu background download failed. Retrying.");
				}
			} finally {
				BUSY.set(false);
			}
		});
	}

	private static void upload() {
		Path path = file();
		if (!DownloadChecks.isPng(path)) {
			ready = false;
			return;
		}
		try (InputStream input = Files.newInputStream(path)) {
			NativeImage image = NativeImage.read(input);
			width = image.getWidth();
			height = image.getHeight();
			Minecraft.getInstance().getTextureManager().register(TEXTURE, new DynamicTexture(() -> "ExtraAbilities menu", image));
			ready = true;
		} catch (Exception exception) {
			ready = false;
			ExtraAbilities.LOGGER.warn("Could not upload the menu background", exception);
		}
	}

	static void copyLimited(InputStream input, Path destination, int maxBytes) throws java.io.IOException {
		try (java.io.OutputStream output = Files.newOutputStream(destination)) {
			byte[] buffer = new byte[8192];
			int total = 0;
			int read;
			while ((read = input.read(buffer)) >= 0) {
				total += read;
				if (total > maxBytes) {
					throw new java.io.IOException("Download exceeded the size limit");
				}
				output.write(buffer, 0, read);
			}
		}
	}
}
