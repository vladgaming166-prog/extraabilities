package com.extraabilities.client.screen;

import com.extraabilities.client.ui.EaText;
import com.extraabilities.client.ui.UiTheme;
import com.extraabilities.client.ui.widget.EaButton;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class EaPauseScreen extends EaScreen {
	public EaPauseScreen() {
		super(Component.literal("Game Menu"));
	}

	@Override
	protected void init() {
		int buttonWidth = 220;
		int x = width / 2 - buttonWidth / 2;
		int y = height / 2 - 52;
		addRenderableWidget(new EaButton(x, y, buttonWidth, 34, "BACK TO GAME", this::resume));
		addRenderableWidget(new EaButton(x, y + 42, buttonWidth, 34, "OPTIMIZATION", () -> minecraft.setScreen(new EaOptimizationScreen(this))));
		addRenderableWidget(new EaButton(x, y + 84, buttonWidth, 34, "OPTIONS", () -> minecraft.setScreen(new EaOptionsScreen(this))));
		addRenderableWidget(new EaButton(x, y + 126, buttonWidth, 34, "DISCONNECT", () -> minecraft.disconnectFromWorld(Component.literal("Disconnected"))));
	}

	private void resume() {
		minecraft.setScreen(null);
		minecraft.mouseHandler.grabMouse();
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (minecraft.level != null && minecraft.options.getMenuBackgroundBlurriness() >= 1) {
			graphics.blurBeforeThisStratum();
		}
		graphics.fill(0, 0, width, height, 0xC00C0E0D);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, EaText.of("PAUSED"), width / 2, height / 2 - 86, UiTheme.TEXT);
		drawNotices(graphics);
	}

	@Override
	public boolean isPauseScreen() {
		return true;
	}
}
