package com.extraabilities.client;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.features.ExtraFeatures;
import com.extraabilities.client.features.ExtraHud;
import com.extraabilities.client.input.EaKeyMappings;
import com.extraabilities.client.optimize.MotionBlur;
import com.extraabilities.client.optimize.OptimizationApplier;
import com.extraabilities.client.resource.ForcedPackManager;
import com.extraabilities.config.Presets;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

public final class ExtraAbilitiesClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ExtraAbilities.LOGGER.info("Starting ExtraAbilities {}", ExtraAbilities.VERSION);
		ConfigStore.load();
		if (ConfigStore.get().forceUltraOnStart) {
			Presets.apply(ConfigStore.get(), "ULTRA");
		}
		ConfigStore.save();
		EaKeyMappings.register();
		ForcedPackManager.start();
		HudElementRegistry.addFirst(ExtraAbilities.id("motion_blur"), (graphics, delta) -> MotionBlur.draw(graphics));
		HudElementRegistry.addLast(ExtraAbilities.id("hud"), ExtraHud::render);
		ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> {
			if (ConfigStore.get().forceUltraOnStart) {
				Presets.apply(ConfigStore.get(), "ULTRA");
			}
			OptimizationApplier.apply();
			ExtraFeatures.sync();
			ForcedPackManager.enforceSelection();
		});
		ClientLifecycleEvents.CLIENT_STOPPING.register(minecraft -> ConfigStore.save());
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
			ForcedPackManager.tick();
			EaKeyMappings.tick(minecraft);
			ExtraFeatures.tick(minecraft);
		});
	}
}
