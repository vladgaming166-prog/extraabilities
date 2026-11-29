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
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;

@Mixin(JoinMultiplayerScreen.class)
public abstract class JoinMultiplayerScreenMixin extends Screen {
	protected JoinMultiplayerScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("RETURN"))
	private void extraabilities$hideAndAlign(CallbackInfo ci) {
		for (GuiEventListener child : List.copyOf(this.children())) {
			if (child instanceof AbstractWidget widget && HiddenButtons.matches(widget.getMessage(), "selectServer.direct", "selectServer.add", "selectServer.edit", "selectServer.delete")) {
				this.removeWidget(widget);
			}
		}
		MenuAligner.alignMultiplayer(this);
		this.addRenderableWidget(Button.builder(Component.literal("???"), button -> this.minecraft.setScreen(new TrollMenuScreen(this))).bounds(this.width - 44, 6, 20, 20).build());
	}
}
