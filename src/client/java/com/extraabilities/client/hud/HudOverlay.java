package com.extraabilities.client.hud;

import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.ui.UiDraw;
import com.extraabilities.client.ui.UiTheme;
import com.extraabilities.config.ClientConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;

public final class HudOverlay {
	private HudOverlay() {
	}

	public static void render(GuiGraphics graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientConfig config = ConfigStore.get();
		if (!config.hudEnabled || minecraft.options.hideGui || minecraft.player == null || minecraft.screen != null) {
			return;
		}
		LocalPlayer player = minecraft.player;
		int ping = -1;
		if (minecraft.getConnection() != null) {
			PlayerInfo info = minecraft.getConnection().getPlayerInfo(player.getUUID());
			if (info != null) {
				ping = info.getLatency();
			}
		}
		String line = minecraft.getFps() + " fps";
		if (ping >= 0) {
			line += "   " + ping + " ms";
		}
		line += String.format("   %.0f  %.0f  %.0f", player.getX(), player.getY(), player.getZ());
		int width = minecraft.font.width(line) + 16;
		UiDraw.panel(graphics, 8, 8, width, config.showPerformance ? 34 : 18, 0xC0101211);
		graphics.drawString(minecraft.font, line, 16, 12, UiTheme.TEXT, false);
		if (config.showPerformance) {
			String extra = "CPU " + PerformanceMonitor.cpu() + "   RAM " + PerformanceMonitor.ram();
			graphics.drawString(minecraft.font, extra, 16, 24, UiTheme.MUTED, false);
		}
	}
}
