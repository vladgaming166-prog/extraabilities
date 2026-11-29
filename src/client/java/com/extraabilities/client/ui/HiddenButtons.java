package com.extraabilities.client.ui;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

public final class HiddenButtons {
	private HiddenButtons() {
	}

	public static boolean matches(Component message, String... keys) {
		if (!(message.getContents() instanceof TranslatableContents contents)) {
			return false;
		}
		String key = contents.getKey();
		for (String expected : keys) {
			if (expected.equals(key)) {
				return true;
			}
		}
		return false;
	}
}
