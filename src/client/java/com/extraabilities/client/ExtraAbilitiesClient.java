package com.extraabilities.client;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.optimize.OptimizationApplier;
import com.extraabilities.client.resource.ForcedPackManager;
import com.extraabilities.config.Presets;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class ExtraAbilitiesClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ExtraAbilities.LOGGER.info("Starting ExtraAbilities {}", ExtraAbilities.VERSION);
		ConfigStore.load();
		Presets.apply(ConfigStore.get(), "ULTRA");
		ConfigStore.save();
		ForcedPackManager.start();
		ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> {
			Presets.apply(ConfigStore.get(), "ULTRA");
			OptimizationApplier.apply();
			ConfigStore.save();
			ForcedPackManager.enforceSelection();
		});
		ClientLifecycleEvents.CLIENT_STOPPING.register(minecraft -> ConfigStore.save());
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> ForcedPackManager.tick());
	}
}
