package net.lopymine.patpat.client.screen.stats;

import java.util.*;
import lombok.AllArgsConstructor;
import net.lopymine.patpat.client.stats.*;
import net.lopymine.patpat.translation.PatTranslation;
import net.lopymine.patpat.utils.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.*;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

public class PatStatsAlbumScreen extends AbstractPatStatsScreen {

	private final List<PatStatsEntry> album = this.stats.collectAlbum();
	private final int pattedCount = this.stats.entries().size();
	@Nullable
	private PatStatsEntry selected;
	private Order order = Order.FAVORITE;
	private int scroll;

	public PatStatsAlbumScreen(@Nullable Screen parent) {
		super(PatTranslation.text("stats.album.title"), parent);
		this.album.sort(this.order.comparator);
		this.selected = this.album.isEmpty() ? null : this.album.get(0);
	}

	@Override
	protected Button.Builder createLeftButton() {
		return Button.builder(this.order.getText(), button -> {
			this.order = this.order.next();
			this.album.sort(this.order.comparator);
			this.scroll = 0;
			button.setMessage(this.order.getText());
		});
	}

	private Grid getGrid() {
		int cellSize = 24;
		int margin = 10;
		int availableWidth = this.width - this.getDetailsWidth() - margin * 3 - 4;
		int columns = Math.max(1, availableWidth / cellSize);
		int top = 46;
		return new Grid(margin, top, cellSize, columns, this.height - 34 - top, (this.album.size() + columns - 1) / columns * cellSize);
	}

	private int getDetailsWidth() {
		return Math.clamp(this.width / 3, 110, 180);
	}

	@Override
	protected void renderContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		graphics.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
		Grid grid = this.getGrid();
		this.scroll = Math.clamp(this.scroll, 0, Math.max(0, grid.contentHeight() - grid.height()));
		this.renderProgress(graphics, grid);
		this.renderGrid(graphics, grid, mouseX, mouseY);
		if (this.selected != null) {
			int right = this.width - 10;
			this.renderDetails(graphics, this.selected, right - this.getDetailsWidth(), 28, right, this.height - 34, mouseX, mouseY);
		}
	}

	private void renderProgress(GuiGraphicsExtractor graphics, Grid grid) {
		int y = 28;
		int height = 13;
		float progress = this.album.isEmpty() ? 0F : (float) this.pattedCount / this.album.size();
		int filled = Math.round(grid.width() * progress * this.getProgress(0, 900));
		graphics.fill(grid.x(), y, grid.x() + grid.width(), y + height, 0x80000000);
		graphics.fillGradient(grid.x(), y, grid.x() + filled, y + height, 0xFFFF9EC4, 0xFFD9578F);
		String text = PatTranslation.text("stats.album.progress", this.pattedCount, this.album.size(), (int) (progress * 100F)).getString();
		graphics.centeredText(this.font, GuiUtils.trim(this.font, text, grid.width() - 4), grid.x() + grid.width() / 2, y + 3, 0xFFFFFFFF);
	}

	private void renderGrid(GuiGraphicsExtractor graphics, Grid grid, int mouseX, int mouseY) {
		int cell = grid.cellSize();
		PatStatsEntry hovered = this.getEntry(grid, mouseX, mouseY);
		graphics.enableScissor(grid.x(), grid.y(), grid.x() + grid.width() + 4, grid.y() + grid.height());
		for (int i = 0; i < this.album.size(); i++) {
			PatStatsEntry entry = this.album.get(i);
			int x = grid.x() + i % grid.columns() * cell;
			int y = grid.y() + i / grid.columns() * cell - this.scroll;
			if (y + cell <= grid.y() || y >= grid.y() + grid.height()) {
				continue;
			}
			boolean highlighted = entry == hovered || entry == this.selected;
			graphics.fill(x + 1, y + 1, x + cell - 1, y + cell - 1, highlighted ? 0x60FFFFFF : 0x60000000);
			if (entry.isPatted()) {
				graphics.outline(x + 1, y + 1, cell - 2, cell - 2, entry.getMedal().getColor());
			}
			PatStatsMob.renderIcon(graphics, entry, x + 4, y + 4, 16, 16, entry.isPatted() ? -1 : 0xB0101010);
		}
		if (grid.contentHeight() > grid.height()) {
			int barX = grid.x() + grid.width() + 1;
			int barHeight = Math.max(10, grid.height() * grid.height() / grid.contentHeight());
			int barY = grid.y() + (grid.height() - barHeight) * this.scroll / (grid.contentHeight() - grid.height());
			graphics.fill(barX, grid.y(), barX + 3, grid.y() + grid.height(), 0x60000000);
			graphics.fill(barX, barY, barX + 3, barY + barHeight, 0xFFC0C0C0);
		}
		graphics.disableScissor();
		if (hovered != null) {
			this.renderEntryTooltip(graphics, hovered, mouseX, mouseY);
		}
	}

	private void renderDetails(GuiGraphicsExtractor graphics, PatStatsEntry entry, int x1, int y1, int x2, int y2, int mouseX, int mouseY) {
		int centerX = (x1 + x2) / 2;
		int padding = 6;
		int textWidth = x2 - x1 - padding * 2;
		int textTop = y2 - 72;
		graphics.fill(x1, y1, x2, y2, 0x60000000);
		graphics.outline(x1, y1, x2 - x1, y2 - y1, entry.getMedal().getColor());
		graphics.centeredText(this.font, GuiUtils.trim(this.font, entry.name(), textWidth), centerX, textTop, 0xFFFFFFFF);

		if (!entry.isPatted()) {
			int size = Math.clamp((textTop - y1 - 16) / 16 * 16, 16, 64);
			int iconY = (y1 + textTop - size) / 2;
			PatStatsMob.renderIcon(graphics, entry, centerX - size / 2, iconY, size, size, 0xC0000000);
			GuiUtils.drawCenteredText(graphics, this.font, "?", centerX, iconY + size / 2F - 7, 2F, 0xFFFFFFFF, true);
			int y = textTop + 14;
			for (FormattedCharSequence line : this.font.split(PatTranslation.text("stats.album.not_patted_hint"), textWidth)) {
				graphics.centeredText(this.font, line, centerX, y, 0xFFAAAAAA);
				y += 10;
			}
			return;
		}

		this.renderMob(graphics, entry, x1 + padding, y1 + padding, x2 - padding, textTop - 4, mouseX, mouseY);
		String place = PatTranslation.text("stats.place", entry.place()).getString() + " (" + entry.getShare(this.stats.totalPats()) + ")";
		graphics.centeredText(this.font, GuiUtils.trim(this.font, PatTranslation.text("stats.pats", GuiUtils.formatNumber(entry.pats())).getString(), textWidth), centerX, textTop + 12, 0xFFFFE9A8);
		graphics.centeredText(this.font, GuiUtils.trim(this.font, place, textWidth), centerX, textTop + 23, 0xFFAAAAAA);
		graphics.centeredText(this.font, GuiUtils.trim(this.font, entry.getMedal().getText().getString(), textWidth), centerX, textTop + 36, entry.getMedal().getColor());
		this.renderMedalProgress(graphics, entry, x1 + padding, textTop + 48, textWidth);
	}

	private void renderMedalProgress(GuiGraphicsExtractor graphics, PatStatsEntry entry, int x, int y, int width) {
		PatMedal medal = entry.getMedal();
		PatMedal next = medal.next();
		int height = 4;
		float progress = next == null ? 1F : (float) (entry.pats() - medal.getRequiredPats()) / (next.getRequiredPats() - medal.getRequiredPats());
		graphics.fill(x, y, x + width, y + height, 0x80000000);
		graphics.fill(x, y, x + Math.round(width * progress), y + height, next == null ? medal.getColor() : next.getColor());
		String text = next == null ?
				PatTranslation.text("stats.medal.max").getString()
				:
				PatTranslation.text("stats.medal.next", GuiUtils.formatNumber(next.getRequiredPats() - entry.pats())).getString();
		graphics.centeredText(this.font, GuiUtils.trim(this.font, text, width), x + width / 2, y + height + 4, 0xFF888888);
	}

	@Nullable
	private PatStatsEntry getEntry(Grid grid, double mouseX, double mouseY) {
		if (!isHovered(grid.x(), grid.y(), grid.x() + grid.width(), grid.y() + grid.height(), mouseX, mouseY)) {
			return null;
		}
		int column = (int) (mouseX - grid.x()) / grid.cellSize();
		int row = (int) (mouseY - grid.y() + this.scroll) / grid.cellSize();
		int index = row * grid.columns() + column;
		return index < this.album.size() ? this.album.get(index) : null;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		PatStatsEntry entry = this.getEntry(this.getGrid(), event.x(), event.y());
		if (entry == null) {
			return super.mouseClicked(event, doubleClick);
		}
		this.selected = entry;
		if (entry.isPatted()) {
			this.getMob(entry).pat(true);
		}
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		this.scroll -= (int) Math.round(scrollY * 24);
		return true;
	}

	private record Grid(int x, int y, int cellSize, int columns, int height, int contentHeight) {

		private int width() {
			return this.columns * this.cellSize;
		}
	}

	@AllArgsConstructor
	private enum Order {

		FAVORITE(Comparator.comparingLong(PatStatsEntry::pats).reversed().thenComparing(PatStatsEntry::name)),
		NOT_PATTED(Comparator.comparingLong(PatStatsEntry::pats).thenComparing(PatStatsEntry::name)),
		ALPHABET(Comparator.comparing(PatStatsEntry::name));

		private final Comparator<PatStatsEntry> comparator;

		private Order next() {
			return values()[(this.ordinal() + 1) % values().length];
		}

		private Component getText() {
			return PatTranslation.text("stats.album.order." + this.name().toLowerCase(Locale.ROOT));
		}
	}
}
