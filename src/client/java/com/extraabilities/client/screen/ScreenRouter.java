package com.extraabilities.client.screen;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DirectJoinServerScreen;
import net.minecraft.client.gui.screens.ManageServerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

public final class ScreenRouter {
	private ScreenRouter() {
	}

	public static @Nullable Screen route(@Nullable Screen screen) {
		if (screen instanceof DirectJoinServerScreen || screen instanceof ManageServerScreen || screen instanceof PackSelectionScreen || screen instanceof SelectWorldScreen || screen instanceof CreateWorldScreen) {
			return Minecraft.getInstance().screen;
		}
		return screen;
	}
}
