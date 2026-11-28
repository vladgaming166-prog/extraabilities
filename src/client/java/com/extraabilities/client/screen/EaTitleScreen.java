package com.extraabilities.client.screen;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.ui.EaText;
import com.extraabilities.client.ui.UiTheme;
import com.extraabilities.client.ui.widget.EaButton;

import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class EaTitleScreen extends EaScreen {
	public EaTitleScreen() {
		super(Component.literal("ExtraAbilities"));
	}

	@Override
	protected void init() {
		int buttonWidth = 240;
		int x = width / 2 - buttonWidth / 2;
		int y = height / 2 - 28;
		addRenderableWidget(new EaButton(x, y, buttonWidth, 36, "MULTIPLAYER", () -> minecraft.setScreen(new EaMultiplayerScreen(this))));
		addRenderableWidget(new EaButton(x, y + 44, buttonWidth, 36, "OPTIMIZATION", () -> minecraft.setScreen(new EaOptimizationScreen(this))));
		addRenderableWidget(new EaButton(x, y + 88, buttonWidth, 36, "OPTIONS", () -> minecraft.setScreen(new EaOptionsScreen(this))));
		addRenderableWidget(new EaButton(x, y + 132, buttonWidth, 36, "QUIT GAME", () -> minecraft.stop()));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		float reveal = Mth.clamp(ageSeconds() / 0.45F, 0.0F, 1.0F);
		for (var child : children()) {
			if (child instanceof EaButton button) {
				button.setAlpha(reveal);
			}
		}
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawString(font, EaText.of("EXTRAABILITIES"), width / 2 - 58, height / 2 - 78, UiTheme.TEXT, false);
		graphics.fill(width / 2 - 18, height / 2 - 60, width / 2 + 18, height / 2 - 58, UiTheme.ACCENT);
		String version = ExtraAbilities.NAME + " " + ExtraAbilities.VERSION + "  ·  " + SharedConstants.getCurrentVersion().name();
		graphics.drawString(font, version, 12, height - 16, UiTheme.MUTED, false);
		drawNotices(graphics);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
