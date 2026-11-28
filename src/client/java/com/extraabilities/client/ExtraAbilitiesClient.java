package com.extraabilities.client;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.hud.HudOverlay;
import com.extraabilities.client.hud.PerformanceMonitor;
import com.extraabilities.client.input.EaKeyMappings;
import com.extraabilities.client.optimize.MotionBlur;
import com.extraabilities.client.optimize.OptimizationApplier;
import com.extraabilities.client.resource.BackgroundManager;
import com.extraabilities.client.resource.ForcedPackManager;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

public final class ExtraAbilitiesClient implements ClientModInitializer {
	private int sampleTick;

	@Override
	public void onInitializeClient() {
		ExtraAbilities.LOGGER.info("Starting ExtraAbilities {}", ExtraAbilities.VERSION);
		ConfigStore.load();
		EaKeyMappings.register();
		BackgroundManager.start();
		ForcedPackManager.start();
		HudElementRegistry.addFirst(ExtraAbilities.id("motion_blur"), (graphics, delta) -> MotionBlur.draw(graphics));
		HudElementRegistry.addLast(ExtraAbilities.id("hud"), (graphics, delta) -> {
			HudOverlay.render(graphics);
			com.extraabilities.client.ui.NotificationManager.render(graphics, net.minecraft.client.Minecraft.getInstance().font, graphics.guiWidth());
		});
		ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> {
			minecraft.getDownloadedPackSource().rejectServerPacks();
			OptimizationApplier.apply();
			ForcedPackManager.enforceSelection();
		});
		ClientLifecycleEvents.CLIENT_STOPPING.register(minecraft -> ConfigStore.save());
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
			EaKeyMappings.tick(minecraft);
			BackgroundManager.tick();
			ForcedPackManager.tick();
			if (++sampleTick >= 20) {
				sampleTick = 0;
				PerformanceMonitor.sample();
			}
		});
	}
}
