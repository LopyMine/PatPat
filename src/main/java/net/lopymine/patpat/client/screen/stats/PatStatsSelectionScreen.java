package net.lopymine.patpat.client.screen.stats;

import net.lopymine.patpat.utils.TextUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class PatStatsSelectionScreen extends Screen {

	@Nullable
	private final Screen parent;

	public PatStatsSelectionScreen(@Nullable Screen parent) {
		super(Component.translatable("gui.stats"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int buttonWidth = 200;
		int buttonHeight = 20;
		int gap = 4;
		int x = (this.width - buttonWidth) / 2;
		int y = this.height / 2 - buttonHeight - gap / 2;

		StringWidget titleWidget = this.addRenderableWidget(new StringWidget(this.title, this.font));
		titleWidget.setPosition((this.width - titleWidget.getWidth()) / 2, y - 20);

		this.addRenderableWidget(Button.builder(TextUtils.literal("Minecraft"), button -> this.openMinecraftStats())
				.bounds(x, y, buttonWidth, buttonHeight)
				.build());
		this.addRenderableWidget(Button.builder(TextUtils.literal("PatPat"), button -> Minecraft.getInstance().gui.setScreen(new PatStatsPodiumScreen(this)))
				.bounds(x, y + buttonHeight + gap, buttonWidth, buttonHeight)
				.build());
	}

	private void openMinecraftStats() {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			Minecraft.getInstance().gui.setScreen(new StatsScreen(this, player.getStats()));
		}
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().gui.setScreen(this.parent);
	}
}
