package net.lopymine.patpat.client.screen.stats;

import java.util.*;
import net.lopymine.patpat.client.render.PatGraphics;
import net.lopymine.patpat.client.screen.AbstractPatScreen;
import net.lopymine.patpat.client.stats.*;
import net.lopymine.patpat.translation.PatTranslation;
import net.lopymine.patpat.utils.*;
import net.minecraft.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.*;
import net.minecraft.util.*;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public abstract class AbstractPatStatsScreen extends AbstractPatScreen {

	protected final PatStats stats = PatStats.collect();
	private final Map<String, PatStatsMob> mobs = new HashMap<>();
	private final List<MobArea> mobAreas = new ArrayList<>();
	private final long openTime = Util.getMillis();
	@Nullable
	private PatStatsEntry tooltipEntry;

	protected AbstractPatStatsScreen(Component title, @Nullable Screen parent) {
		super(title, parent);
	}

	@Override
	protected void init() {
		int buttonWidth = 150;
		int buttonHeight = 20;
		int y = this.height - 26;
		this.addButtonWidget(this.createLeftButton(this.width / 2 - buttonWidth - 4, y, buttonWidth, buttonHeight));
		this.addButtonWidget(GuiUtils.createButton(CommonComponents.GUI_DONE, this.width / 2 + 4, y, buttonWidth, buttonHeight, button -> this.onClose()));
	}

	protected abstract Button createLeftButton(int x, int y, int width, int height);

	@Override
	protected void renderBody(PatGraphics graphics, int mouseX, int mouseY) {
		this.mobAreas.clear();
		this.tooltipEntry = null;
		this.renderContent(graphics, mouseX, mouseY);
		if (this.getHoveredMob(mouseX, mouseY) != null) {
			graphics.requestPointingCursor();
		}
	}

	protected abstract void renderContent(PatGraphics graphics, int mouseX, int mouseY);

	@Override
	public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean bl) {
		//? if >=1.21.9 {
		return this.onClick(event.x(), event.y(), event.button()) || super.mouseClicked(event, bl);
		//?} else {
		/*return this.onClick(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
		*///?}
	}

	protected boolean onClick(double x, double y, int button) {
		if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT && button != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
			return false;
		}
		PatStatsMob mob = this.getHoveredMob(x, y);
		if (mob == null) {
			return false;
		}
		mob.pat();
		return true;
	}

	//? if >=1.20.2 {
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		this.onScroll(scrollY == 0 ? scrollX : scrollY);
		return true;
	}
	//?} else {
	/*@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
		this.onScroll(amount);
		return true;
	}
	*///?}

	protected abstract void onScroll(double amount);

	protected long getElapsedTime() {
		return Util.getMillis() - this.openTime;
	}

	protected float getProgress(long delay, long duration) {
		float progress = Mth.clamp((float) (this.getElapsedTime() - delay) / duration, 0F, 1F);
		return (float) (1 - Math.pow(1 - progress, 3));
	}

	protected PatStatsMob getMob(PatStatsEntry entry) {
		return this.mobs.computeIfAbsent(entry.id(), id -> new PatStatsMob(entry));
	}

	protected void renderMob(PatGraphics graphics, PatStatsEntry entry, int x1, int y1, int x2, int y2, int mouseX, int mouseY) {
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

	protected void requestTooltip(PatStatsEntry entry) {
		this.tooltipEntry = entry;
	}

	@Override
	protected void renderOverlay(PatGraphics graphics, int mouseX, int mouseY) {
		PatStatsEntry entry = this.tooltipEntry;
		if (entry == null) {
			return;
		}
		List<Component> tooltip = new ArrayList<>();
		tooltip.add(TextUtils.literal(entry.name()));
		if (entry.isPatted()) {
			tooltip.add(PatTranslation.text("stats.pats", GuiUtils.formatNumber(entry.pats())).withStyle(ChatFormatting.GRAY));
			tooltip.add(PatTranslation.text("stats.share", entry.getShare(this.stats.totalPats())).withStyle(ChatFormatting.GRAY));
			tooltip.add(PatTranslation.text("stats.place", entry.place()).withStyle(ChatFormatting.GRAY));
		} else {
			tooltip.add(PatTranslation.text("stats.not_patted").withStyle(ChatFormatting.GRAY));
		}
		graphics.tooltip(this, this.font, tooltip, mouseX, mouseY);
	}

	private record MobArea(PatStatsMob mob, int x1, int y1, int x2, int y2) {

	}
}
