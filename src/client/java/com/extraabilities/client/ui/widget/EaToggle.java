package com.extraabilities.client.ui.widget;

import com.extraabilities.client.ui.UiTheme;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Consumer;

public final class EaToggle extends AbstractWidget {
	private boolean on;
	private final Consumer<Boolean> listener;
	private float slide;

	public EaToggle(int x, int y, boolean on, Consumer<Boolean> listener) {
		super(x, y, 42, 20, Component.empty());
		this.on = on;
		this.listener = listener;
		this.slide = on ? 1.0F : 0.0F;
	}

	public void setOn(boolean on) {
		this.on = on;
	}

	public boolean isOn() {
		return on;
	}

	@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		slide = Mth.lerp(0.2F, slide, on ? 1.0F : 0.0F);
		int track = on ? 0xFF1C3A2A : 0xFF1A1E1C;
		graphics.fill(getX(), getY(), getX() + width, getY() + height, track);
		graphics.fill(getX(), getY(), getX() + width, getY() + 1, UiTheme.LINE);
		graphics.fill(getX(), getY() + height - 1, getX() + width, getY() + height, UiTheme.LINE);
		int knob = 16;
		int knobX = getX() + 2 + Math.round((width - knob - 4) * slide);
		graphics.fill(knobX, getY() + 2, knobX + knob, getY() + height - 2, on ? UiTheme.ACCENT : 0xFFD5DBD6);
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		on = !on;
		if (listener != null) {
			listener.accept(on);
		}
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}
}
