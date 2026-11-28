package com.extraabilities.client.screen;

import org.jspecify.annotations.Nullable;

import com.extraabilities.client.mixin.JoinScreenAccess;
import com.extraabilities.client.mixin.OptionsScreenAccess;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.DirectJoinServerScreen;
import net.minecraft.client.gui.screens.ManageServerScreen;

public final class ScreenRouter {
	private ScreenRouter() {
	}

	public static @Nullable Screen route(@Nullable Screen screen) {
		if (screen == null || screen instanceof EaTitleScreen || screen instanceof EaMultiplayerScreen || screen instanceof EaOptimizationScreen || screen instanceof EaOptionsScreen || screen instanceof EaPauseScreen) {
			return screen;
		}
		if (screen instanceof TitleScreen) {
			return new EaTitleScreen();
		}
		if (screen instanceof JoinMultiplayerScreen join) {
			Screen parent = ((JoinScreenAccess) join).getLastScreen();
			return new EaMultiplayerScreen(parent instanceof TitleScreen || parent == null ? new EaTitleScreen() : parent);
		}
		if (screen instanceof DirectJoinServerScreen || screen instanceof ManageServerScreen) {
			return multiplayerFromCurrent();
		}
		if (screen instanceof PauseScreen) {
			return new EaPauseScreen();
		}
		if (screen instanceof OptionsScreen options) {
			Screen parent = ((OptionsScreenAccess) options).getLastScreen();
			return new EaOptionsScreen(parent instanceof TitleScreen ? new EaTitleScreen() : parent);
		}
		if (screen instanceof PackSelectionScreen) {
			Screen current = Minecraft.getInstance().screen;
			if (current instanceof EaOptionsScreen) {
				return current;
			}
			return new EaOptionsScreen(current == null ? new EaTitleScreen() : current);
		}
		return screen;
	}

	private static Screen multiplayerFromCurrent() {
		Screen current = Minecraft.getInstance().screen;
		if (current instanceof EaMultiplayerScreen existing) {
			return existing;
		}
		Screen parent = current instanceof EaTitleScreen ? current : new EaTitleScreen();
		return new EaMultiplayerScreen(parent);
	}
}
