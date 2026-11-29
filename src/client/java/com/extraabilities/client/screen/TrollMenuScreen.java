package com.extraabilities.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.extraabilities.troll.TrollCatalog;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class TrollMenuScreen extends Screen {
	private static final String[] TOGGLES = {
		"Herobrine",
		"1000 FPS",
		"Free robux",
		"Legal 32k",
		"Unban hammer",
		"Touch grass",
		"Skill issue shield",
		"Invisible to moms"
	};
	private static final String[] CYCLES = {
		"Rank",
		"Region",
		"Main",
		"Aura mode"
	};

	private final Screen parent;
	private final List<AbstractWidget> scrolling = new ArrayList<>();
	private int scroll;
	private int contentHeight;
	private Button back;

	public TrollMenuScreen(Screen parent) {
		super(Component.literal("50+ random things (aligned)"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.scrolling.clear();
		this.scroll = 0;
		List<TrollCatalog.Joke> jokes = TrollCatalog.jokes();
		for (TrollCatalog.Joke joke : jokes) {
			Button button = Button.builder(Component.literal(joke.title()), pressed -> this.prank(joke, pressed))
				.tooltip(Tooltip.create(Component.literal(joke.punchline())))
				.size(140, 20)
				.build();
			this.scrolling.add(this.addRenderableWidget(button));
		}
		for (String toggle : TOGGLES) {
			Checkbox box = Checkbox.builder(Component.literal(toggle), this.font)
				.selected(false)
				.maxWidth(140)
				.onValueChange((checkbox, selected) -> this.toast(toggle, selected ? "Enabled in a parallel universe." : "Disabled. It never worked."))
				.build();
			this.scrolling.add(this.addRenderableWidget(box));
		}
		for (String cycle : CYCLES) {
			CycleButton<String> button = CycleButton.builder(Component::literal, "off")
				.withValues("off", "on", "maybe", "banned")
				.create(0, 0, 140, 20, Component.literal(cycle), (ignored, value) -> this.toast(cycle, "Set to " + value + ". The server yawned."));
			this.scrolling.add(this.addRenderableWidget(button));
		}
		this.scrolling.add(this.addRenderableWidget(new StringWidget(Component.literal("Nothing here is real. Join still uses vanilla."), this.font)));
		this.scrolling.add(this.addRenderableWidget(new StringWidget(Component.literal("Scroll for more aligned nonsense."), this.font)));
		this.scrolling.add(this.addRenderableWidget(new StringWidget(Component.literal("If it looks useful, it is a troll."), this.font)));
		this.back = this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, button -> this.onClose()).bounds(this.width / 2 - 100, this.height - 28, 200, 20).build());
		this.applyLayout();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFF);
		graphics.drawCenteredString(this.font, Component.literal(this.scrolling.size() + " aligned troll widgets"), this.width / 2, 20, 0xA0A0A0);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		int view = Math.max(24, this.height - 68);
		int max = Math.max(0, this.contentHeight - view);
		this.scroll = Mth.clamp(this.scroll - (int) (scrollY * 18), 0, max);
		this.applyLayout();
		return true;
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(this.parent);
	}

	private void applyLayout() {
		int columns = this.width >= 480 ? 4 : this.width >= 320 ? 3 : 2;
		int gap = 4;
		int buttonWidth = Math.min(150, Math.max(90, (this.width - 32 - gap * (columns - 1)) / columns));
		int total = columns * buttonWidth + (columns - 1) * gap;
		int startX = this.width / 2 - total / 2;
		int top = 32;
		int bottom = this.height - 36;
		this.contentHeight = ((this.scrolling.size() + columns - 1) / columns) * 24;
		for (int i = 0; i < this.scrolling.size(); i++) {
			AbstractWidget widget = this.scrolling.get(i);
			int column = i % columns;
			int row = i / columns;
			int x = startX + column * (buttonWidth + gap);
			int y = top - this.scroll + row * 24;
			widget.setRectangle(buttonWidth, 20, x, y);
			boolean onScreen = y + 20 > top && y < bottom;
			widget.visible = onScreen;
			widget.active = onScreen;
		}
		if (this.back != null) {
			this.back.setRectangle(200, 20, this.width / 2 - 100, this.height - 28);
			this.back.visible = true;
			this.back.active = true;
		}
	}

	private void prank(TrollCatalog.Joke joke, Button pressed) {
		int roll = Math.floorMod(joke.title().hashCode(), 5);
		if (roll == 0) {
			pressed.setMessage(Component.literal("got you"));
			pressed.active = false;
			this.toast(joke.title(), joke.punchline());
			return;
		}
		if (roll == 1) {
			pressed.setRectangle(pressed.getWidth(), pressed.getHeight(), ThreadLocalRandom.current().nextInt(Math.max(1, this.width - pressed.getWidth())), ThreadLocalRandom.current().nextInt(32, Math.max(33, this.height - 48)));
			this.toast(joke.title(), "The button fled. " + joke.punchline());
			return;
		}
		Minecraft minecraft = this.minecraft;
		if (roll == 2) {
			minecraft.setScreen(new ConfirmScreen(ok -> minecraft.setScreen(this), Component.literal(joke.title()), Component.literal(joke.punchline()), Component.literal("I fell for it"), Component.literal("I knew it")));
			return;
		}
		if (roll == 3) {
			minecraft.setScreen(new DisconnectedScreen(this, Component.literal(joke.title()), Component.literal(joke.punchline()), Component.literal("Back to the bits")));
			return;
		}
		minecraft.getNarrator().saySystemNow(joke.punchline());
		this.toast(joke.title(), joke.punchline());
	}

	private void toast(String title, String body) {
		SystemToast.add(this.minecraft.getToastManager(), new SystemToast.SystemToastId(4500L), Component.literal(title), Component.literal(body));
	}
}
