package com.extraabilities.client.screen;

import java.util.ArrayList;
import java.util.List;

import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.features.ExtraFeatures;
import com.extraabilities.features.FeatureList;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class ExtraMenuScreen extends Screen {
	private final Screen parent;
	private final List<AbstractWidget> scrolling = new ArrayList<>();
	private int scroll;
	private int contentHeight;
	private Button back;

	public ExtraMenuScreen(Screen parent) {
		super(Component.literal("ExtraAbilities"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.scrolling.clear();
		this.scroll = 0;
		for (String id : FeatureList.TOGGLES) {
			boolean selected = FeatureList.get(ConfigStore.get(), id);
			Checkbox box = Checkbox.builder(Component.literal(FeatureList.label(id)), this.font)
				.selected(selected)
				.maxWidth(150)
				.onValueChange((checkbox, value) -> {
					FeatureList.set(ConfigStore.get(), id, value);
					ExtraFeatures.sync();
				})
				.build();
			this.scrolling.add(this.addRenderableWidget(box));
		}
		for (String id : FeatureList.ACTIONS) {
			Button button = Button.builder(Component.literal(FeatureList.label(id)), pressed -> ExtraFeatures.run(id))
				.size(150, 20)
				.build();
			this.scrolling.add(this.addRenderableWidget(button));
		}
		this.back = this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, button -> this.onClose()).bounds(this.width / 2 - 100, this.height - 28, 200, 20).build());
		this.applyLayout();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 8, 0xFFFFFF);
		graphics.drawCenteredString(this.font, Component.literal(this.scrolling.size() + " working options  •  scroll"), this.width / 2, 18, 0xA0A0A0);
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
}
