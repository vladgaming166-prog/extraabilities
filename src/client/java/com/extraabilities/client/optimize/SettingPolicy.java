package com.extraabilities.client.optimize;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

public final class SettingPolicy {
	private static final ThreadLocal<Boolean> APPLYING = ThreadLocal.withInitial(() -> false);

	private SettingPolicy() {
	}

	public static void beginApply() {
		APPLYING.set(true);
	}

	public static void endApply() {
		APPLYING.set(false);
	}

	public static boolean isLocked(OptionInstance<?> option) {
		if (APPLYING.get()) {
			return false;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null || minecraft.options == null) {
			return false;
		}
		Options options = minecraft.options;
		return option == options.renderDistance()
			|| option == options.simulationDistance()
			|| option == options.entityDistanceScaling()
			|| option == options.graphicsPreset()
			|| option == options.cloudStatus()
			|| option == options.cloudRange()
			|| option == options.weatherRadius()
			|| option == options.cutoutLeaves()
			|| option == options.improvedTransparency()
			|| option == options.ambientOcclusion()
			|| option == options.prioritizeChunkUpdates()
			|| option == options.mipmapLevels()
			|| option == options.maxAnisotropyBit()
			|| option == options.textureFiltering()
			|| option == options.biomeBlendRadius()
			|| option == options.enableVsync()
			|| option == options.entityShadows()
			|| option == options.particles()
			|| option == options.framerateLimit()
			|| option == options.menuBackgroundBlurriness()
			|| option == options.vignette()
			|| option == options.inactivityFpsLimit();
	}
}
