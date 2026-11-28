package com.extraabilities.client.ui.widget;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

import com.extraabilities.client.ui.UiTheme;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class EaSlider extends AbstractWidget {
	private final double min;
	private final double max;
	private double value;
	private final DoubleConsumer listener;
	private final Runnable onRelease;
	private final DoubleFunction<String> formatter;

	public EaSlider(int x, int y, int width, double min, double max, double value, DoubleConsumer listener, Runnable onRelease, DoubleFunction<String> formatter) {
		super(x, y, width, 20, Component.empty());
		this.min = min;
		this.max = max;
		this.value = Mth.clamp(value, min, max);
		this.listener = listener;
		this.onRelease = onRelease;
		this.formatter = formatter;
	}

	public void setValue(double value) {
		this.value = Mth.clamp(value, min, max);
	}

	@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		int y = getY() + 8;
		graphics.fill(getX(), y, getX() + width, y + 3, 0xFF242826);
		double t = (value - min) / (max - min);
		int fill = (int) Math.round(width * t);
		graphics.fill(getX(), y, getX() + fill, y + 3, UiTheme.ACCENT);
		int knob = getX() + fill - 2;
		graphics.fill(knob, getY() + 4, knob + 4, getY() + 16, UiTheme.TEXT);
		String label = formatter.apply(value);
		graphics.drawString(Minecraft.getInstance().font, label, getX(), getY() - 10, UiTheme.MUTED, false);
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		update(event.x());
	}

	@Override
	protected void onDrag(MouseButtonEvent event, double dx, double dy) {
		update(event.x());
	}

	@Override
	public void onRelease(MouseButtonEvent event) {
		if (onRelease != null) {
			onRelease.run();
		}
	}

	private void update(double mouseX) {
		double t = (mouseX - getX()) / width;
		double next = min + (max - min) * Mth.clamp(t, 0.0, 1.0);
		if (Math.abs(next - value) < (max - min) / 400.0) {
			return;
		}
		value = next;
		if (listener != null) {
			listener.accept(value);
		}
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}
}
