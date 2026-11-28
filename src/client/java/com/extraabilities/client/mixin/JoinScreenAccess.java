package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;

@Mixin(JoinMultiplayerScreen.class)
public interface JoinScreenAccess {
	@Accessor("lastScreen")
	Screen getLastScreen();
}
