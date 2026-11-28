package com.extraabilities.client.optimize;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.ui.NotificationManager;
import com.extraabilities.config.ClientConfig;
import com.extraabilities.config.Presets;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.InactivityFpsLimit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.server.level.ParticleStatus;

public final class OptimizationApplier {
	private OptimizationApplier() {
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	public static void apply() {
		apply(true);
	}

	public static void apply(boolean persist) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null || minecraft.options == null) {
			return;
		}
		ClientConfig config = ConfigStore.get();
		Presets.clamp(config);
		Options options = minecraft.options;
		SettingPolicy.beginApply();
		try {
			set(options.renderDistance(), config.renderDistance);
			set(options.simulationDistance(), config.simulationDistance);
			set(options.entityDistanceScaling(), config.entityDistance);
			set(options.framerateLimit(), config.maxFps);
			set(options.mipmapLevels(), config.mipmapLevels);
			set(options.biomeBlendRadius(), config.biomeBlend);
			set(options.ambientOcclusion(), config.ambientOcclusion);
			set(options.cutoutLeaves(), config.cutoutLeaves);
			set(options.improvedTransparency(), config.improvedTransparency);
			set(options.enableVsync(), config.vsync);
			set(options.entityShadows(), config.shadows);
			set(options.vignette(), config.vignette);
			set(options.menuBackgroundBlurriness(), config.menuBlur);
			set(options.weatherRadius(), config.weatherRadius);
			set(options.cloudRange(), config.cloudRange);
			set(options.maxAnisotropyBit(), config.anisotropy);
			set(options.particles(), particleStatus(config.particles));
			set(options.cloudStatus(), cloudStatus(config.clouds));
			set(options.prioritizeChunkUpdates(), config.prioritizeNearby ? PrioritizeChunkUpdates.NEARBY : PrioritizeChunkUpdates.PLAYER_AFFECTED);
			set(options.textureFiltering(), config.fastFiltering ? TextureFilteringMethod.NONE : TextureFilteringMethod.RGSS);
			set(options.inactivityFpsLimit(), config.reducedBackground ? InactivityFpsLimit.MINIMIZED : InactivityFpsLimit.AFK);
			set(options.graphicsPreset(), GraphicsPreset.CUSTOM);
			if (persist) {
				options.save();
			}
		} catch (RuntimeException exception) {
			ExtraAbilities.LOGGER.error("Could not apply optimization settings", exception);
			NotificationManager.push("Some optimization settings could not be applied");
		} finally {
			SettingPolicy.endApply();
		}
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void set(OptionInstance option, Object value) {
		option.set(value);
	}

	private static ParticleStatus particleStatus(String name) {
		try {
			return ParticleStatus.valueOf(name);
		} catch (IllegalArgumentException exception) {
			return ParticleStatus.DECREASED;
		}
	}

	private static CloudStatus cloudStatus(String name) {
		try {
			return CloudStatus.valueOf(name);
		} catch (IllegalArgumentException exception) {
			return CloudStatus.FAST;
		}
	}
}
