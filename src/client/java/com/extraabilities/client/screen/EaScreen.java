package com.extraabilities.client.screen;

import com.extraabilities.client.ui.NotificationManager;
import com.extraabilities.client.ui.UiDraw;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

public abstract class EaScreen extends Screen {
	private final long openedAt = Util.getMillis();

	protected EaScreen(Component title) {
		super(title);
	}

	protected float ageSeconds() {
		return (Util.getMillis() - openedAt) / 1000.0F;
	}

	protected void drawBackdrop(GuiGraphics graphics, float partialTick) {
		UiDraw.menuBackdrop(graphics, width, height, ageSeconds());
		if (minecraft.options.getMenuBackgroundBlurriness() >= 1) {
			graphics.blurBeforeThisStratum();
		}
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		drawBackdrop(graphics, partialTick);
	}

	protected void drawNotices(GuiGraphics graphics) {
		NotificationManager.render(graphics, font, width);
	}
}
