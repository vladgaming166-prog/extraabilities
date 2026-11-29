package com.extraabilities.client.ui;

import com.extraabilities.ExtraAbilities;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;

public final class EaText {
	private static final Style FONT = Style.EMPTY.withFont(new FontDescription.Resource(ExtraAbilities.id("modern")));

	private EaText() {
	}

	public static Component of(String text) {
		return Component.literal(text).withStyle(FONT);
	}
}
