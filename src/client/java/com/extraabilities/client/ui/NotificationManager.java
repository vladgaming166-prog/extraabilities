package com.extraabilities.client.ui;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Util;

public final class NotificationManager {
	private static final List<Notice> NOTICES = new ArrayList<>();

	private NotificationManager() {
	}

	public static void push(String text) {
		if (text == null || text.isBlank()) {
			return;
		}
		synchronized (NOTICES) {
			for (Notice notice : NOTICES) {
				if (notice.text.equals(text)) {
					notice.expiresAt = Util.getMillis() + 4200L;
					return;
				}
			}
			NOTICES.add(new Notice(text, Util.getMillis() + 4200L));
			while (NOTICES.size() > 4) {
				NOTICES.remove(0);
			}
		}
	}

	public static void render(GuiGraphics graphics, Font font, int width) {
		List<Notice> snapshot;
		synchronized (NOTICES) {
			long now = Util.getMillis();
			Iterator<Notice> iterator = NOTICES.iterator();
			while (iterator.hasNext()) {
				if (iterator.next().expiresAt <= now) {
					iterator.remove();
				}
			}
			snapshot = List.copyOf(NOTICES);
		}
		int y = 12;
		for (Notice notice : snapshot) {
			int textWidth = font.width(notice.text);
			int box = textWidth + 24;
			int x = width - box - 12;
			UiDraw.panel(graphics, x, y, box, 22, 0xE0101211);
			graphics.fill(x, y, x + 2, y + 22, UiTheme.ACCENT);
			graphics.drawString(font, notice.text, x + 12, y + 7, UiTheme.TEXT, false);
			y += 26;
		}
	}

	private static final class Notice {
		private final String text;
		private long expiresAt;

		private Notice(String text, long expiresAt) {
			this.text = text;
			this.expiresAt = expiresAt;
		}
	}
}
