package com.extraabilities.client.ui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;

public final class MenuAligner {
	private MenuAligner() {
	}

	public static void alignTitle(Screen screen) {
		AbstractWidget multiplayer = null;
		AbstractWidget options = null;
		AbstractWidget quit = null;
		AbstractWidget language = null;
		AbstractWidget accessibility = null;
		for (GuiEventListener child : screen.children()) {
			if (!(child instanceof AbstractWidget widget)) {
				continue;
			}
			if (HiddenButtons.matches(widget.getMessage(), "menu.multiplayer")) {
				multiplayer = widget;
			} else if (HiddenButtons.matches(widget.getMessage(), "menu.options")) {
				options = widget;
			} else if (HiddenButtons.matches(widget.getMessage(), "menu.quit")) {
				quit = widget;
			} else if (HiddenButtons.matches(widget.getMessage(), "options.language")) {
				language = widget;
			} else if (HiddenButtons.matches(widget.getMessage(), "options.accessibility", "accessibility.onboarding.accessibility.button")) {
				accessibility = widget;
			}
		}
		int top = screen.height / 4 + 48;
		int center = screen.width / 2;
		if (multiplayer != null) {
			multiplayer.setRectangle(200, 20, center - 100, top);
		}
		if (language != null) {
			language.setRectangle(20, 20, center - 124, top + 24);
		}
		if (options != null) {
			options.setRectangle(98, 20, center - 100, top + 24);
		}
		if (quit != null) {
			quit.setRectangle(98, 20, center + 2, top + 24);
		}
		if (accessibility != null) {
			accessibility.setRectangle(20, 20, center + 104, top + 24);
		}
	}

	public static void alignMultiplayer(Screen screen) {
		AbstractWidget join = null;
		AbstractWidget refresh = null;
		AbstractWidget back = null;
		for (GuiEventListener child : screen.children()) {
			if (!(child instanceof AbstractWidget widget)) {
				continue;
			}
			if (HiddenButtons.matches(widget.getMessage(), "selectServer.select")) {
				join = widget;
			} else if (HiddenButtons.matches(widget.getMessage(), "selectServer.refresh")) {
				refresh = widget;
			} else if (HiddenButtons.matches(widget.getMessage(), "gui.back")) {
				back = widget;
			}
		}
		int joinY = join != null ? join.getY() : screen.height - 52;
		int rowY = back != null ? back.getY() : screen.height - 28;
		int center = screen.width / 2;
		if (join != null) {
			join.setRectangle(150, 20, center - 75, joinY);
		}
		int pair = 74 + 4 + 74;
		int start = center - pair / 2;
		if (refresh != null) {
			refresh.setRectangle(74, 20, start, rowY);
		}
		if (back != null) {
			back.setRectangle(74, 20, start + 78, rowY);
		}
	}

	public static void alignOptions(Screen screen) {
		List<AbstractWidget> buttons = new ArrayList<>();
		AbstractWidget done = null;
		for (GuiEventListener child : screen.children()) {
			if (!(child instanceof AbstractWidget widget)) {
				continue;
			}
			if (HiddenButtons.matches(widget.getMessage(), "gui.done")) {
				done = widget;
				continue;
			}
			if (widget instanceof Button && !(widget instanceof PlainTextButton)) {
				buttons.add(widget);
			}
		}
		int columns = 2;
		int width = 150;
		int gap = 4;
		int total = columns * width + (columns - 1) * gap;
		int startX = screen.width / 2 - total / 2;
		int top = 48;
		for (int i = 0; i < buttons.size(); i++) {
			int column = i % columns;
			int row = i / columns;
			buttons.get(i).setRectangle(width, 20, startX + column * (width + gap), top + row * 24);
		}
		if (done != null) {
			done.setRectangle(200, 20, screen.width / 2 - 100, screen.height - 28);
		}
	}

	public static int titleExtraY(Screen screen) {
		return screen.height / 4 + 48 + 48;
	}
}
