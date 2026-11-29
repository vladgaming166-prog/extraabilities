package com.extraabilities.client.input;

import org.lwjgl.glfw.GLFW;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.features.ExtraFeatures;
import com.extraabilities.client.screen.ExtraMenuScreen;
import com.extraabilities.features.FeatureList;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class EaKeyMappings {
	public static KeyMapping menu;
	public static KeyMapping zoom;
	public static KeyMapping fullbright;
	public static KeyMapping hud;

	private EaKeyMappings() {
	}

	public static void register() {
		KeyMapping.Category category = KeyMapping.Category.register(ExtraAbilities.id("keys"));
		menu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.extraabilities.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.extraabilities.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
		fullbright = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.extraabilities.fullbright", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
		hud = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.extraabilities.hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));
	}

	public static void tick(Minecraft minecraft) {
		while (menu.consumeClick()) {
			minecraft.setScreen(new ExtraMenuScreen(minecraft.screen));
		}
		while (fullbright.consumeClick()) {
			FeatureList.set(ConfigStore.get(), "fullbright", !ConfigStore.get().fullbright);
			ExtraFeatures.sync();
		}
		while (hud.consumeClick()) {
			FeatureList.set(ConfigStore.get(), "hudEnabled", !ConfigStore.get().hudEnabled);
			ConfigStore.save();
		}
	}

	public static boolean zooming() {
		return ConfigStore.get().zoomEnabled && zoom != null && zoom.isDown();
	}
}
