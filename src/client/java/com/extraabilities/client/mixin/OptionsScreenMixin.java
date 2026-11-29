package com.extraabilities.client.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.extraabilities.client.screen.ExtraMenuScreen;
import com.extraabilities.client.ui.HiddenButtons;
import com.extraabilities.client.ui.MenuAligner;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
	protected OptionsScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("RETURN"))
	private void extraabilities$hideAndAlign(CallbackInfo ci) {
		for (GuiEventListener child : List.copyOf(this.children())) {
			if (child instanceof AbstractWidget widget && HiddenButtons.matches(widget.getMessage(), "options.resourcepack")) {
				this.removeWidget(widget);
			}
		}
		MenuAligner.alignOptions(this);
		this.addRenderableWidget(Button.builder(Component.literal("ExtraAbilities"), button -> this.minecraft.setScreen(new ExtraMenuScreen(this))).bounds(this.width / 2 - 100, this.height - 52, 200, 20).build());
	}
}
