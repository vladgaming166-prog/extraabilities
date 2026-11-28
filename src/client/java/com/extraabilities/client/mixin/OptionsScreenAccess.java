package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;

@Mixin(OptionsScreen.class)
public interface OptionsScreenAccess {
	@Accessor("lastScreen")
	Screen getLastScreen();
}
