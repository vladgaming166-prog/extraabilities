package com.extraabilities.config;

public final class Presets {
	private Presets() {
	}

	public static void apply(ClientConfig config, String name) {
		config.profile = name;
		switch (name) {
			case "LOW_END" -> lowEnd(config);
			case "HIGH_FPS" -> highFps(config);
			case "EXTREME" -> extreme(config);
			case "ULTRA" -> ultra(config);
			default -> balanced(config);
		}
		config.profile = name;
		clamp(config);
	}

	public static void clamp(ClientConfig config) {
		config.renderDistance = clamp(config.renderDistance, 2, 32);
		config.simulationDistance = clamp(config.simulationDistance, 5, 32);
		config.maxFps = clamp(config.maxFps, 10, 260);
		config.mipmapLevels = clamp(config.mipmapLevels, 0, 4);
		config.biomeBlend = clamp(config.biomeBlend, 0, 7);
		config.entityDistance = Math.max(0.5, Math.min(5.0, config.entityDistance));
		config.entityCullDistance = clamp(config.entityCullDistance, 0, 256);
		config.particleBudget = clamp(config.particleBudget, 0, 100000);
		config.animationStride = clamp(config.animationStride, 1, 6);
		config.anisotropy = clamp(config.anisotropy, 1, 3);
		config.menuBlur = clamp(config.menuBlur, 0, 10);
		config.weatherRadius = clamp(config.weatherRadius, 3, 10);
		config.cloudRange = clamp(config.cloudRange, 2, 128);
		config.motionBlurIntensity = clamp(config.motionBlurIntensity, 0, 100);
		if (config.particles == null) {
			config.particles = "DECREASED";
		}
		if (config.clouds == null) {
			config.clouds = "FAST";
		}
	}

	private static void balanced(ClientConfig config) {
		config.optimizedRendering = false;
		config.entityRendering = true;
		config.chunkRendering = true;
		config.particleOptimization = true;
		config.animationOptimization = false;
		config.memoryOptimization = true;
		config.reducedBackground = true;
		config.gpuOptimization = true;
		config.cpuOptimization = true;
		config.networkOptimization = true;
		config.renderDistance = 10;
		config.simulationDistance = 8;
		config.maxFps = 260;
		config.mipmapLevels = 2;
		config.biomeBlend = 2;
		config.entityDistance = 0.75;
		config.entityCullDistance = 72;
		config.particleBudget = 220;
		config.animationStride = 1;
		config.particles = "DECREASED";
		config.clouds = "FAST";
		config.ambientOcclusion = true;
		config.vsync = false;
		config.shadows = false;
		config.vignette = true;
		config.cutoutLeaves = true;
		config.improvedTransparency = false;
		config.prioritizeNearby = false;
		config.fastFiltering = false;
		config.anisotropy = 1;
		config.menuBlur = 2;
		config.weatherRadius = 8;
		config.cloudRange = 64;
		config.motionBlur = false;
		config.motionBlurIntensity = 40;
	}

	private static void lowEnd(ClientConfig config) {
		balanced(config);
		config.optimizedRendering = true;
		config.animationOptimization = true;
		config.renderDistance = 6;
		config.simulationDistance = 5;
		config.maxFps = 120;
		config.mipmapLevels = 0;
		config.biomeBlend = 1;
		config.entityDistance = 0.5;
		config.entityCullDistance = 40;
		config.particleBudget = 60;
		config.animationStride = 2;
		config.particles = "MINIMAL";
		config.clouds = "OFF";
		config.ambientOcclusion = false;
		config.shadows = false;
		config.vignette = false;
		config.cutoutLeaves = false;
		config.prioritizeNearby = true;
		config.fastFiltering = true;
		config.menuBlur = 0;
		config.weatherRadius = 3;
		config.cloudRange = 32;
	}

	private static void highFps(ClientConfig config) {
		balanced(config);
		config.optimizedRendering = true;
		config.animationOptimization = true;
		config.renderDistance = 8;
		config.simulationDistance = 5;
		config.maxFps = 260;
		config.mipmapLevels = 1;
		config.biomeBlend = 1;
		config.entityDistance = 0.5;
		config.entityCullDistance = 48;
		config.particleBudget = 80;
		config.animationStride = 2;
		config.particles = "MINIMAL";
		config.clouds = "OFF";
		config.ambientOcclusion = false;
		config.shadows = false;
		config.vignette = false;
		config.cutoutLeaves = false;
		config.prioritizeNearby = true;
		config.fastFiltering = true;
		config.menuBlur = 1;
		config.weatherRadius = 5;
		config.cloudRange = 32;
	}

	private static void extreme(ClientConfig config) {
		highFps(config);
		config.renderDistance = 4;
		config.simulationDistance = 5;
		config.mipmapLevels = 0;
		config.biomeBlend = 0;
		config.entityCullDistance = 28;
		config.particleBudget = 24;
		config.animationStride = 3;
		config.menuBlur = 0;
		config.weatherRadius = 3;
		config.cloudRange = 32;
	}

	private static void ultra(ClientConfig config) {
		extreme(config);
		config.profile = "ULTRA";
		config.optimizedRendering = true;
		config.entityRendering = true;
		config.chunkRendering = true;
		config.particleOptimization = true;
		config.animationOptimization = true;
		config.memoryOptimization = true;
		config.reducedBackground = true;
		config.gpuOptimization = true;
		config.cpuOptimization = true;
		config.networkOptimization = true;
		config.renderDistance = 2;
		config.simulationDistance = 5;
		config.maxFps = 260;
		config.mipmapLevels = 0;
		config.biomeBlend = 0;
		config.entityDistance = 0.5;
		config.entityCullDistance = 32;
		config.particleBudget = 12;
		config.animationStride = 4;
		config.particles = "MINIMAL";
		config.clouds = "OFF";
		config.ambientOcclusion = false;
		config.vsync = false;
		config.shadows = false;
		config.vignette = false;
		config.cutoutLeaves = false;
		config.improvedTransparency = false;
		config.prioritizeNearby = true;
		config.fastFiltering = true;
		config.anisotropy = 1;
		config.menuBlur = 0;
		config.weatherRadius = 3;
		config.cloudRange = 2;
		config.motionBlur = false;
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
