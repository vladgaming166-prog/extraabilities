package com.extraabilities.client.features;

import java.io.File;
import java.util.Locale;

import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.optimize.OptimizationApplier;
import com.extraabilities.client.optimize.SettingPolicy;
import com.extraabilities.config.ClientConfig;
import com.extraabilities.config.Presets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class ExtraFeatures {
	private static int clicks;
	private static int cps;
	private static long cpsWindow;
	private static boolean attackWasDown;

	private ExtraFeatures() {
	}

	public static void tick(Minecraft minecraft) {
		if (minecraft.options.keyAttack.isDown()) {
			if (!attackWasDown) {
				clicks++;
			}
			attackWasDown = true;
		} else {
			attackWasDown = false;
		}
		long now = Util.getMillis();
		if (now - cpsWindow >= 1000L) {
			cps = clicks;
			clicks = 0;
			cpsWindow = now;
		}
	}

	public static int cps() {
		return cps;
	}

	public static void sync() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null || minecraft.options == null) {
			return;
		}
		ClientConfig config = ConfigStore.get();
		SettingPolicy.beginApply();
		try {
			minecraft.options.gamma().set(config.fullbright ? 1.0 : 0.5);
			minecraft.options.damageTiltStrength().set(config.noHurtCam ? 0.0 : 1.0);
			minecraft.options.bobView().set(!config.noViewBob);
			minecraft.options.fovEffectScale().set(config.noFovEffects ? 0.0 : 1.0);
			minecraft.options.screenEffectScale().set(config.noDistortion ? 0.0 : 1.0);
			minecraft.options.darknessEffectScale().set(config.noDarkness ? 0.0 : 1.0);
			minecraft.options.toggleSprint().set(config.toggleSprint);
			minecraft.options.toggleCrouch().set(config.toggleCrouch);
			minecraft.options.autoJump().set(config.autoJump);
			minecraft.options.rawMouseInput().set(config.rawMouse);
			minecraft.options.invertMouseX().set(config.invertMouse);
			minecraft.options.invertMouseY().set(config.invertMouse);
			minecraft.options.showSubtitles().set(config.subtitles);
			minecraft.options.pauseOnLostFocus = config.pauseOnLostFocus;
			minecraft.options.advancedItemTooltips = config.advancedTooltips;
			minecraft.debugEntries.setStatus(DebugScreenEntries.ENTITY_HITBOXES, config.showHitboxes ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER);
			minecraft.debugEntries.setStatus(DebugScreenEntries.CHUNK_BORDERS, config.showChunkBorders ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER);
			minecraft.debugEntries.save();
		} finally {
			SettingPolicy.endApply();
		}
		OptimizationApplier.apply();
		minecraft.options.save();
		ConfigStore.save();
	}

	public static void run(String id) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientConfig config = ConfigStore.get();
		switch (id) {
			case "screenshot" -> Screenshot.grab(minecraft.gameDirectory, minecraft.getMainRenderTarget(), message -> {
				minecraft.gui.getChat().addMessage(message);
				toast("Screenshot", message.getString());
			});
			case "copyIp" -> {
				ServerData server = minecraft.getCurrentServer();
				String ip = server == null ? "" : server.ip;
				minecraft.keyboardHandler.setClipboard(ip);
				toast("Server IP", ip.isEmpty() ? "Not on a server" : ip);
			}
			case "copyCoords" -> {
				if (minecraft.player == null) {
					toast("Coordinates", "Not in a world");
					return;
				}
				String coords = String.format(Locale.ROOT, "%.1f %.1f %.1f", minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ());
				minecraft.keyboardHandler.setClipboard(coords);
				toast("Coordinates", coords);
			}
			case "clearChat" -> minecraft.gui.getChat().clearMessages(false);
			case "muteMaster" -> {
				SettingPolicy.beginApply();
				try {
					minecraft.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0);
				} finally {
					SettingPolicy.endApply();
				}
				minecraft.options.save();
				toast("Sound", "Master muted");
			}
			case "unmuteMaster" -> {
				SettingPolicy.beginApply();
				try {
					minecraft.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(1.0);
				} finally {
					SettingPolicy.endApply();
				}
				minecraft.options.save();
				toast("Sound", "Master at 100%");
			}
			case "disconnect" -> {
				if (minecraft.level != null) {
					minecraft.disconnectFromWorld(Component.literal("Disconnected by ExtraAbilities"));
				} else {
					toast("Disconnect", "Not in a world");
				}
			}
			case "openScreenshots" -> Util.getPlatform().openFile(new File(minecraft.gameDirectory, Screenshot.SCREENSHOT_DIR));
			case "cyclePerspective" -> minecraft.options.setCameraType(minecraft.options.getCameraType().cycle());
			case "cycleFov" -> {
				int fov = minecraft.options.fov().get();
				int next = fov < 80 ? 90 : fov < 100 ? 110 : 70;
				minecraft.options.fov().set(next);
				minecraft.options.save();
				toast("FOV", Integer.toString(next));
			}
			case "cycleGuiScale" -> {
				int scale = minecraft.options.guiScale().get();
				int next = scale >= 4 ? 0 : scale + 1;
				minecraft.options.guiScale().set(next);
				minecraft.resizeDisplay();
				minecraft.options.save();
				toast("GUI scale", next == 0 ? "Auto" : Integer.toString(next));
			}
			case "fullscreen" -> minecraft.getWindow().toggleFullScreen();
			case "applyUltra" -> {
				Presets.apply(config, "ULTRA");
				OptimizationApplier.apply();
				toast("Profile", "Ultra applied");
			}
			case "applyBalanced" -> {
				Presets.apply(config, "BALANCED");
				OptimizationApplier.apply();
				toast("Profile", "Balanced applied");
			}
			case "fps60" -> {
				config.maxFps = 60;
				OptimizationApplier.apply();
				toast("FPS cap", "60");
			}
			case "fpsUnlimited" -> {
				config.maxFps = 260;
				OptimizationApplier.apply();
				toast("FPS cap", "Unlimited");
			}
			case "renderClose" -> {
				config.renderDistance = 2;
				OptimizationApplier.apply();
				toast("Render distance", "2");
			}
			case "renderFar" -> {
				config.renderDistance = 8;
				OptimizationApplier.apply();
				toast("Render distance", "8");
			}
			case "reloadPacks" -> {
				if (minecraft.getConnection() != null) {
					toast("Resources", "Not while connected");
					return;
				}
				minecraft.reloadResourcePacks();
				toast("Resources", "Reloading");
			}
			case "hideGui" -> minecraft.options.hideGui = !minecraft.options.hideGui;
			default -> {
			}
		}
	}

	public static int ping(Minecraft minecraft) {
		ClientPacketListener connection = minecraft.getConnection();
		if (connection == null || minecraft.player == null) {
			return -1;
		}
		PlayerInfo info = connection.getPlayerInfo(minecraft.player.getUUID());
		return info == null ? -1 : info.getLatency();
	}

	public static String lookingAt(Minecraft minecraft) {
		HitResult hit = minecraft.hitResult;
		if (hit == null || hit.getType() == HitResult.Type.MISS) {
			return "none";
		}
		if (hit instanceof BlockHitResult block) {
			return block.getBlockPos().getX() + " " + block.getBlockPos().getY() + " " + block.getBlockPos().getZ();
		}
		return hit.getType().name().toLowerCase(Locale.ROOT);
	}

	public static String direction(float yaw) {
		int index = Mth.floor(yaw / 90.0F + 0.5F) & 3;
		return switch (index) {
			case 0 -> "S";
			case 1 -> "W";
			case 2 -> "N";
			default -> "E";
		};
	}

	private static void toast(String title, String body) {
		Minecraft minecraft = Minecraft.getInstance();
		SystemToast.add(minecraft.getToastManager(), new SystemToast.SystemToastId(3500L), Component.literal(title), Component.literal(body));
	}

}
