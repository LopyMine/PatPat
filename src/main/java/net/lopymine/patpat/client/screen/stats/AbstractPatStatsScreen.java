package net.lopymine.patpat.client.screen.stats;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.*;
import net.lopymine.patpat.client.stats.*;
import net.lopymine.patpat.translation.PatTranslation;
import net.lopymine.patpat.utils.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.*;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractPatStatsScreen extends Screen {

	@Nullable
	protected final Screen parent;
	protected final PatStats stats = PatStats.collect();
	private final Map<String, PatStatsMob> mobs = new HashMap<>();
	private final List<MobArea> mobAreas = new ArrayList<>();
	private final long openTime = Util.getMillis();

	protected AbstractPatStatsScreen(Component title, @Nullable Screen parent) {
		super(title);
		this.parent = parent;
	}

	@Override
	protected void init() {
		int buttonWidth = 150;
		int buttonHeight = 20;
		int y = this.height - 26;
		this.addRenderableWidget(this.createLeftButton()
				.bounds(this.width / 2 - buttonWidth - 4, y, buttonWidth, buttonHeight)
				.build());
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
				.bounds(this.width / 2 + 4, y, buttonWidth, buttonHeight)
				.build());
	}

	protected abstract Button.Builder createLeftButton();

	//? if >=26.4 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		this.render(graphics, graphics.mouseX(), graphics.mouseY());
		super.extractRenderState(graphics);
	}
	//?} else {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
		this.render(graphics, mouseX, mouseY);
		super.extractRenderState(graphics, mouseX, mouseY, tickDelta);
	}
	*///?}

	private void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		this.mobAreas.clear();
		this.renderContent(graphics, mouseX, mouseY);
		if (this.getHoveredMob(mouseX, mouseY) != null) {
			graphics.requestCursor(CursorTypes.POINTING_HAND);
		}
	}

	protected abstract void renderContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		if (event.button() != InputConstants.MOUSE_BUTTON_LEFT && event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
			return false;
		}
		PatStatsMob mob = this.getHoveredMob(event.x(), event.y());
		if (mob == null) {
			return false;
		}
		mob.pat(true);
		return true;
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().gui.setScreen(this.parent);
	}

	protected long getElapsedTime() {
		return Util.getMillis() - this.openTime;
	}

	protected float getProgress(long delay, long duration) {
		float progress = Math.clamp((float) (this.getElapsedTime() - delay) / duration, 0F, 1F);
		return (float) (1 - Math.pow(1 - progress, 3));
	}

	protected PatStatsMob getMob(PatStatsEntry entry) {
		return this.mobs.computeIfAbsent(entry.id(), id -> new PatStatsMob(entry));
	}

	protected void renderMob(GuiGraphicsExtractor graphics, PatStatsEntry entry, int x1, int y1, int x2, int y2, int mouseX, int mouseY) {
		PatStatsMob mob = this.getMob(entry);
		this.mobAreas.add(new MobArea(mob, x1, y1, x2, y2));
		mob.render(graphics, x1, y1, x2, y2, mouseX, mouseY);
	}

	@Nullable
	private PatStatsMob getHoveredMob(double mouseX, double mouseY) {
		for (MobArea area : this.mobAreas) {
			if (isHovered(area.x1(), area.y1(), area.x2(), area.y2(), mouseX, mouseY)) {
				return area.mob();
			}
		}
		return null;
	}

	protected static boolean isHovered(int x1, int y1, int x2, int y2, double mouseX, double mouseY) {
		return mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY < y2;
	}

	protected void renderEntryTooltip(GuiGraphicsExtractor graphics, PatStatsEntry entry, int mouseX, int mouseY) {
		List<Component> tooltip = new ArrayList<>();
		tooltip.add(TextUtils.literal(entry.name()));
		if (entry.isPatted()) {
			tooltip.add(PatTranslation.text("stats.pats", GuiUtils.formatNumber(entry.pats())).withStyle(ChatFormatting.GRAY));
			tooltip.add(PatTranslation.text("stats.share", entry.getShare(this.stats.totalPats())).withStyle(ChatFormatting.GRAY));
			tooltip.add(PatTranslation.text("stats.place", entry.place()).withStyle(ChatFormatting.GRAY));
		} else {
			tooltip.add(PatTranslation.text("stats.not_patted").withStyle(ChatFormatting.GRAY));
		}
		graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
	}

	private record MobArea(PatStatsMob mob, int x1, int y1, int x2, int y2) {

	}
}
