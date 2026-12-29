package net.lopymine.patpat.client.screen.stats;

import net.lopymine.patpat.client.render.PatGraphics;
import net.lopymine.patpat.client.screen.AbstractPatScreen;
import net.lopymine.patpat.utils.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;

public class PatStatsSelectionScreen extends AbstractPatScreen {

	public PatStatsSelectionScreen(@Nullable Screen parent) {
		super(TextUtils.translatable("gui.stats"), parent);
	}

	@Override
	protected void init() {
		int buttonWidth = 200;
		int buttonHeight = 20;
		int gap = 4;
		int x = (this.width - buttonWidth) / 2;
		int y = this.height / 2 - buttonHeight - gap / 2;
		this.addButtonWidget(GuiUtils.createButton(TextUtils.literal("Minecraft"), x, y, buttonWidth, buttonHeight, button -> this.openMinecraftStats()));
		this.addButtonWidget(GuiUtils.createButton(TextUtils.literal("PatPat"), x, y + buttonHeight + gap, buttonWidth, buttonHeight, button -> Minecraft.getInstance().setScreen(new PatStatsPodiumScreen(this))));
	}

	private void openMinecraftStats() {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			Minecraft.getInstance().setScreen(new StatsScreen(this, player.getStats()));
		}
	}

	@Override
	protected void renderBody(PatGraphics graphics, int mouseX, int mouseY) {
		graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 42, 0xFFFFFFFF);
	}
}
