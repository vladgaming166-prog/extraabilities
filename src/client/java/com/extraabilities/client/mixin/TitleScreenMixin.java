package com.extraabilities.client.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.extraabilities.client.screen.TrollMenuScreen;
import com.extraabilities.client.ui.HiddenButtons;
import com.extraabilities.client.ui.MenuAligner;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
	protected TitleScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("RETURN"))
	private void extraabilities$hideAndAlign(CallbackInfo ci) {
		for (GuiEventListener child : List.copyOf(this.children())) {
			if (child instanceof AbstractWidget widget && HiddenButtons.matches(widget.getMessage(), "menu.singleplayer", "menu.online", "menu.playdemo", "menu.resetdemo")) {
				this.removeWidget(widget);
			}
		}
		MenuAligner.alignTitle(this);
		int y = MenuAligner.titleExtraY(this);
		int center = this.width / 2;
		this.addRenderableWidget(Button.builder(Component.literal("50+ random things"), button -> this.minecraft.setScreen(new TrollMenuScreen(this))).bounds(center - 100, y, 200, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Free OP"), button -> this.minecraft.setScreen(new TrollMenuScreen(this))).bounds(center - 100, y + 24, 98, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Don't"), button -> this.minecraft.setScreen(new TrollMenuScreen(this))).bounds(center + 2, y + 24, 98, 20).build());
	}
}
