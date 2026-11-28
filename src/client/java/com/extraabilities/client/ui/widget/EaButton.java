package com.extraabilities.client.ui.widget;

import com.extraabilities.client.ui.EaText;
import com.extraabilities.client.ui.UiDraw;
import com.extraabilities.client.ui.UiTheme;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class EaButton extends AbstractWidget {
	private final Runnable action;
	private float hover;

	public EaButton(int x, int y, int width, int height, String label, Runnable action) {
		super(x, y, width, height, EaText.of(label));
		this.action = action;
	}

	public void setLabel(String label) {
		setMessage(EaText.of(label));
	}

	@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		hover = Mth.lerp(0.18F, hover, isHovered() ? 1.0F : 0.0F);
		int fill = isHovered() ? UiTheme.HOVER : UiTheme.PANEL;
		UiDraw.panel(graphics, getX(), getY(), width, height, withAlpha(fill, alpha));
		int bar = Math.max(2, Math.round(height * hover));
		graphics.fill(getX(), getY() + height - bar, getX() + 2, getY() + height, UiTheme.ACCENT);
		Component message = getMessage();
		int color = active ? UiTheme.TEXT : UiTheme.MUTED;
		int textWidth = Minecraft.getInstance().font.width(message);
		graphics.drawString(Minecraft.getInstance().font, message, getX() + (width - textWidth) / 2, getY() + (height - 8) / 2, color, false);
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		if (action != null) {
			action.run();
		}
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}

	private static int withAlpha(int color, float widgetAlpha) {
		int alpha = Math.round(((color >>> 24) & 0xFF) * widgetAlpha);
		return (alpha << 24) | (color & 0x00FFFFFF);
	}
}
