package com.extraabilities.client.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

public final class VanillaButtonMixin {
	private VanillaButtonMixin() {
	}

	private static boolean matches(Component message, String... keys) {
		if (!(message.getContents() instanceof TranslatableContents contents)) {
			return false;
		}
		for (String key : keys) {
			if (key.equals(contents.getKey())) {
				return true;
			}
		}
		return false;
	}

	@Mixin(TitleScreen.class)
	public abstract static class Title extends Screen {
		protected Title(Component title) {
			super(title);
		}

		@Inject(method = "init", at = @At("RETURN"))
		private void extraabilities$hide(CallbackInfo ci) {
			hide("menu.singleplayer", "menu.online", "menu.playdemo", "menu.resetdemo");
		}

		private void hide(String... keys) {
			for (GuiEventListener child : List.copyOf(this.children())) {
				if (child instanceof AbstractWidget widget && matches(widget.getMessage(), keys)) {
					this.removeWidget(widget);
				}
			}
		}
	}

	@Mixin(JoinMultiplayerScreen.class)
	public abstract static class Multiplayer extends Screen {
		protected Multiplayer(Component title) {
			super(title);
		}

		@Inject(method = "init", at = @At("RETURN"))
		private void extraabilities$hide(CallbackInfo ci) {
			hide("selectServer.direct", "selectServer.add", "selectServer.edit", "selectServer.delete");
		}

		private void hide(String... keys) {
			for (GuiEventListener child : List.copyOf(this.children())) {
				if (child instanceof AbstractWidget widget && matches(widget.getMessage(), keys)) {
					this.removeWidget(widget);
				}
			}
		}
	}

	@Mixin(OptionsScreen.class)
	public abstract static class Options extends Screen {
		protected Options(Component title) {
			super(title);
		}

		@Inject(method = "init", at = @At("RETURN"))
		private void extraabilities$hide(CallbackInfo ci) {
			for (GuiEventListener child : List.copyOf(this.children())) {
				if (child instanceof AbstractWidget widget && matches(widget.getMessage(), "options.resourcepack")) {
					this.removeWidget(widget);
				}
			}
		}
	}
}
