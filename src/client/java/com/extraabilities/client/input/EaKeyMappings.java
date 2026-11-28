package com.extraabilities.client.input;

import org.lwjgl.glfw.GLFW;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.screen.EaOptimizationScreen;
import com.extraabilities.client.ui.NotificationManager;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class EaKeyMappings {
	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(ExtraAbilities.id("main"));
	public static KeyMapping toggleHud;
	public static KeyMapping toggleBlur;
	public static KeyMapping openOptimization;

	private EaKeyMappings() {
	}

	public static void register() {
		toggleHud = register("key.extraabilities.hud", GLFW.GLFW_KEY_F8);
		toggleBlur = register("key.extraabilities.motion_blur", GLFW.GLFW_KEY_F7);
		openOptimization = register("key.extraabilities.optimize", GLFW.GLFW_KEY_F6);
	}

	public static void tick(Minecraft minecraft) {
		while (toggleHud != null && toggleHud.consumeClick()) {
			ConfigStore.get().hudEnabled = !ConfigStore.get().hudEnabled;
			ConfigStore.save();
			NotificationManager.push(ConfigStore.get().hudEnabled ? "HUD enabled" : "HUD hidden");
		}
		while (toggleBlur != null && toggleBlur.consumeClick()) {
			ConfigStore.get().motionBlur = !ConfigStore.get().motionBlur;
			ConfigStore.get().profile = "CUSTOM";
			ConfigStore.save();
			NotificationManager.push(ConfigStore.get().motionBlur ? "Motion blur enabled" : "Motion blur disabled");
		}
		while (openOptimization != null && openOptimization.consumeClick()) {
			if (minecraft.screen == null) {
				minecraft.setScreen(new EaOptimizationScreen(null));
			}
		}
	}

	private static KeyMapping register(String name, int key) {
		return KeyBindingHelper.registerKeyBinding(new KeyMapping(name, InputConstants.Type.KEYSYM, key, CATEGORY));
	}
}
