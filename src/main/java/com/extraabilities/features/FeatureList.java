package com.extraabilities.features;

import java.util.List;

import com.extraabilities.config.ClientConfig;

public final class FeatureList {
	public static final List<String> TOGGLES = List.of(
		"hudEnabled", "hudFps", "hudCoords", "hudPing", "hudBiome", "hudDirection", "hudSpeed", "hudCps", "hudKeystrokes",
		"hudArmor", "hudPotions", "hudHunger", "hudMemory", "hudTarget", "hudLight", "hudServer", "showPerformance",
		"fullbright", "zoomEnabled", "motionBlur", "hideScoreboard", "hideBossBar", "hideFireOverlay", "hidePumpkin",
		"hidePortal", "hideTitles", "hideEffectIcons", "hideSnowOverlay", "noHurtCam", "noViewBob", "noFovEffects",
		"noDistortion", "noDarkness", "vignetteOff", "shadowsOff", "cloudsOff", "minParticles", "vsync",
		"showHitboxes", "showChunkBorders", "toggleSprint", "toggleCrouch", "autoJump", "rawMouse", "invertMouse",
		"subtitles", "pauseOnLostFocus", "advancedTooltips", "forceUltraOnStart"
	);

	public static final List<String> ACTIONS = List.of(
		"screenshot", "copyIp", "copyCoords", "clearChat", "muteMaster", "unmuteMaster", "disconnect", "openScreenshots",
		"cyclePerspective", "cycleFov", "cycleGuiScale", "fullscreen", "applyUltra", "applyBalanced", "fps60",
		"fpsUnlimited", "renderClose", "renderFar", "reloadPacks", "hideGui"
	);

	private FeatureList() {
	}

	public static int count() {
		return TOGGLES.size() + ACTIONS.size();
	}

	public static String label(String id) {
		return switch (id) {
			case "hudEnabled" -> "HUD master";
			case "hudFps" -> "HUD FPS";
			case "hudCoords" -> "HUD coordinates";
			case "hudPing" -> "HUD ping";
			case "hudBiome" -> "HUD biome";
			case "hudDirection" -> "HUD direction";
			case "hudSpeed" -> "HUD speed";
			case "hudCps" -> "HUD CPS";
			case "hudKeystrokes" -> "HUD keystrokes";
			case "hudArmor" -> "HUD armor";
			case "hudPotions" -> "HUD potions";
			case "hudHunger" -> "HUD hunger";
			case "hudMemory" -> "HUD memory";
			case "hudTarget" -> "HUD target";
			case "hudLight" -> "HUD light";
			case "hudServer" -> "HUD server";
			case "showPerformance" -> "HUD CPU/RAM detail";
			case "fullbright" -> "Fullbright";
			case "zoomEnabled" -> "Zoom key (C)";
			case "motionBlur" -> "Motion blur";
			case "hideScoreboard" -> "Hide scoreboard";
			case "hideBossBar" -> "Hide boss bar";
			case "hideFireOverlay" -> "Hide fire overlay";
			case "hidePumpkin" -> "Hide pumpkin overlay";
			case "hidePortal" -> "Hide portal overlay";
			case "hideTitles" -> "Hide titles";
			case "hideEffectIcons" -> "Hide effect icons";
			case "hideSnowOverlay" -> "Hide powder snow";
			case "noHurtCam" -> "No hurt cam";
			case "noViewBob" -> "No view bobbing";
			case "noFovEffects" -> "No FOV punch";
			case "noDistortion" -> "No distortion";
			case "noDarkness" -> "No darkness overlay";
			case "vignetteOff" -> "No vignette";
			case "shadowsOff" -> "No entity shadows";
			case "cloudsOff" -> "No clouds";
			case "minParticles" -> "Minimal particles";
			case "vsync" -> "VSync";
			case "showHitboxes" -> "Hitboxes";
			case "showChunkBorders" -> "Chunk borders";
			case "toggleSprint" -> "Toggle sprint";
			case "toggleCrouch" -> "Toggle sneak";
			case "autoJump" -> "Auto jump";
			case "rawMouse" -> "Raw mouse";
			case "invertMouse" -> "Invert mouse";
			case "subtitles" -> "Subtitles";
			case "pauseOnLostFocus" -> "Pause on lost focus";
			case "advancedTooltips" -> "Advanced tooltips";
			case "forceUltraOnStart" -> "Apply Ultra on launch";
			case "screenshot" -> "Take screenshot";
			case "copyIp" -> "Copy server IP";
			case "copyCoords" -> "Copy coordinates";
			case "clearChat" -> "Clear chat";
			case "muteMaster" -> "Mute master";
			case "unmuteMaster" -> "Unmute master";
			case "disconnect" -> "Disconnect";
			case "openScreenshots" -> "Open screenshots folder";
			case "cyclePerspective" -> "Cycle camera";
			case "cycleFov" -> "Cycle FOV 70/90/110";
			case "cycleGuiScale" -> "Cycle GUI scale";
			case "fullscreen" -> "Toggle fullscreen";
			case "applyUltra" -> "Apply Ultra profile";
			case "applyBalanced" -> "Apply Balanced profile";
			case "fps60" -> "Cap FPS 60";
			case "fpsUnlimited" -> "Unlimited FPS";
			case "renderClose" -> "Render distance 2";
			case "renderFar" -> "Render distance 8";
			case "reloadPacks" -> "Reload resources";
			case "hideGui" -> "Toggle hide GUI";
			default -> id;
		};
	}

	public static boolean get(ClientConfig config, String id) {
		return switch (id) {
			case "hudEnabled" -> config.hudEnabled;
			case "hudFps" -> config.hudFps;
			case "hudCoords" -> config.hudCoords;
			case "hudPing" -> config.hudPing;
			case "hudBiome" -> config.hudBiome;
			case "hudDirection" -> config.hudDirection;
			case "hudSpeed" -> config.hudSpeed;
			case "hudCps" -> config.hudCps;
			case "hudKeystrokes" -> config.hudKeystrokes;
			case "hudArmor" -> config.hudArmor;
			case "hudPotions" -> config.hudPotions;
			case "hudHunger" -> config.hudHunger;
			case "hudMemory" -> config.hudMemory;
			case "hudTarget" -> config.hudTarget;
			case "hudLight" -> config.hudLight;
			case "hudServer" -> config.hudServer;
			case "showPerformance" -> config.showPerformance;
			case "fullbright" -> config.fullbright;
			case "zoomEnabled" -> config.zoomEnabled;
			case "motionBlur" -> config.motionBlur;
			case "hideScoreboard" -> config.hideScoreboard;
			case "hideBossBar" -> config.hideBossBar;
			case "hideFireOverlay" -> config.hideFireOverlay;
			case "hidePumpkin" -> config.hidePumpkin;
			case "hidePortal" -> config.hidePortal;
			case "hideTitles" -> config.hideTitles;
			case "hideEffectIcons" -> config.hideEffectIcons;
			case "hideSnowOverlay" -> config.hideSnowOverlay;
			case "noHurtCam" -> config.noHurtCam;
			case "noViewBob" -> config.noViewBob;
			case "noFovEffects" -> config.noFovEffects;
			case "noDistortion" -> config.noDistortion;
			case "noDarkness" -> config.noDarkness;
			case "vignetteOff" -> !config.vignette;
			case "shadowsOff" -> !config.shadows;
			case "cloudsOff" -> "OFF".equals(config.clouds);
			case "minParticles" -> "MINIMAL".equals(config.particles);
			case "vsync" -> config.vsync;
			case "showHitboxes" -> config.showHitboxes;
			case "showChunkBorders" -> config.showChunkBorders;
			case "toggleSprint" -> config.toggleSprint;
			case "toggleCrouch" -> config.toggleCrouch;
			case "autoJump" -> config.autoJump;
			case "rawMouse" -> config.rawMouse;
			case "invertMouse" -> config.invertMouse;
			case "subtitles" -> config.subtitles;
			case "pauseOnLostFocus" -> config.pauseOnLostFocus;
			case "advancedTooltips" -> config.advancedTooltips;
			case "forceUltraOnStart" -> config.forceUltraOnStart;
			default -> false;
		};
	}

	public static void set(ClientConfig config, String id, boolean value) {
		switch (id) {
			case "hudEnabled" -> config.hudEnabled = value;
			case "hudFps" -> config.hudFps = value;
			case "hudCoords" -> config.hudCoords = value;
			case "hudPing" -> config.hudPing = value;
			case "hudBiome" -> config.hudBiome = value;
			case "hudDirection" -> config.hudDirection = value;
			case "hudSpeed" -> config.hudSpeed = value;
			case "hudCps" -> config.hudCps = value;
			case "hudKeystrokes" -> config.hudKeystrokes = value;
			case "hudArmor" -> config.hudArmor = value;
			case "hudPotions" -> config.hudPotions = value;
			case "hudHunger" -> config.hudHunger = value;
			case "hudMemory" -> config.hudMemory = value;
			case "hudTarget" -> config.hudTarget = value;
			case "hudLight" -> config.hudLight = value;
			case "hudServer" -> config.hudServer = value;
			case "showPerformance" -> config.showPerformance = value;
			case "fullbright" -> config.fullbright = value;
			case "zoomEnabled" -> config.zoomEnabled = value;
			case "motionBlur" -> config.motionBlur = value;
			case "hideScoreboard" -> config.hideScoreboard = value;
			case "hideBossBar" -> config.hideBossBar = value;
			case "hideFireOverlay" -> config.hideFireOverlay = value;
			case "hidePumpkin" -> config.hidePumpkin = value;
			case "hidePortal" -> config.hidePortal = value;
			case "hideTitles" -> config.hideTitles = value;
			case "hideEffectIcons" -> config.hideEffectIcons = value;
			case "hideSnowOverlay" -> config.hideSnowOverlay = value;
			case "noHurtCam" -> config.noHurtCam = value;
			case "noViewBob" -> config.noViewBob = value;
			case "noFovEffects" -> config.noFovEffects = value;
			case "noDistortion" -> config.noDistortion = value;
			case "noDarkness" -> config.noDarkness = value;
			case "vignetteOff" -> config.vignette = !value;
			case "shadowsOff" -> config.shadows = !value;
			case "cloudsOff" -> config.clouds = value ? "OFF" : "FAST";
			case "minParticles" -> config.particles = value ? "MINIMAL" : "DECREASED";
			case "vsync" -> config.vsync = value;
			case "showHitboxes" -> config.showHitboxes = value;
			case "showChunkBorders" -> config.showChunkBorders = value;
			case "toggleSprint" -> config.toggleSprint = value;
			case "toggleCrouch" -> config.toggleCrouch = value;
			case "autoJump" -> config.autoJump = value;
			case "rawMouse" -> config.rawMouse = value;
			case "invertMouse" -> config.invertMouse = value;
			case "subtitles" -> config.subtitles = value;
			case "pauseOnLostFocus" -> config.pauseOnLostFocus = value;
			case "advancedTooltips" -> config.advancedTooltips = value;
			case "forceUltraOnStart" -> config.forceUltraOnStart = value;
			default -> {
			}
		}
	}
}
