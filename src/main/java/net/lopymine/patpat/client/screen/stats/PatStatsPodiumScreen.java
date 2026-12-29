package net.lopymine.patpat.client.screen.stats;

import java.util.*;
import net.lopymine.patpat.client.render.PatGraphics;
import net.lopymine.patpat.client.stats.*;
import net.lopymine.patpat.translation.PatTranslation;
import net.lopymine.patpat.utils.GuiUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class PatStatsPodiumScreen extends AbstractPatStatsScreen {

	private int scroll;

	public PatStatsPodiumScreen(@Nullable Screen parent) {
		super(PatTranslation.text("stats.podium.title"), parent);
	}

	@Override
	protected Button createLeftButton(int x, int y, int width, int height) {
		return GuiUtils.createButton(PatTranslation.text("stats.details"), x, y, width, height, button -> Minecraft.getInstance().setScreen(new PatStatsAlbumScreen(this)));
	}

	@Override
	protected void renderContent(PatGraphics graphics, int mouseX, int mouseY) {
		int centerX = this.width / 2;
		graphics.centeredText(this.font, this.title, centerX, 8, 0xFFFFFFFF);
		long pats = Math.round(this.stats.totalPats() * (double) this.getProgress(0, 1_200));
		graphics.centeredText(this.font, GuiUtils.formatNumber(pats), centerX, 20, 2F, 0xFFFFD75E, true);
		graphics.centeredText(this.font, this.getSubtitle(), centerX, 40, 0xFFAAAAAA);

		int stageBottom = this.height - 66;
		int stageTop = 52;
		int pedestalWidth = Mth.clamp(this.width / 5, 62, 100);
		int maxPedestalHeight = Mth.clamp((this.height - 130) / 3, 54, 80);

		this.renderPedestal(graphics, 1, centerX - pedestalWidth * 3 / 2 - 2, stageTop, stageBottom, pedestalWidth, maxPedestalHeight * 4 / 5, 0xFFC9D3DD, 200, mouseX, mouseY);
		this.renderPedestal(graphics, 2, centerX + pedestalWidth / 2 + 2, stageTop, stageBottom, pedestalWidth, maxPedestalHeight * 3 / 5, 0xFFC77B45, 0, mouseX, mouseY);
		this.renderPedestal(graphics, 0, centerX - pedestalWidth / 2, stageTop, stageBottom, pedestalWidth, maxPedestalHeight, 0xFFFFC83D, 400, mouseX, mouseY);
		this.renderOthers(graphics, stageBottom + 5, mouseX, mouseY);
		this.renderConfetti(graphics);
	}

	private String getSubtitle() {
		if (this.stats.isEmpty()) {
			return PatTranslation.text("stats.empty").getString();
		}
		PatRank next = this.stats.getRank().next();
		String rank = this.stats.getRank().getText().getString();
		if (next == null) {
			return rank;
		}
		return PatTranslation.text("stats.rank.progress", rank, GuiUtils.formatNumber(next.getRequiredPats() - this.stats.totalPats())).getString();
	}

	private void renderPedestal(PatGraphics graphics, int index, int x, int stageTop, int stageBottom, int width, int height, int color, int delay, int mouseX, int mouseY) {
		int capHeight = 12;
		int mobHeight = Math.min(110, stageBottom - height - stageTop);
		int top = stageBottom - Math.round(height * this.getProgress(delay, 600));
		int centerX = x + width / 2;

		graphics.startScissor(x - 2, stageTop, x + width + 2, stageBottom);
		graphics.gradient(x, top, x + width, stageBottom, GuiUtils.scaleColor(color, 0.6F), GuiUtils.scaleColor(color, 0.25F));
		graphics.fill(x - 2, top, x + width + 2, top + capHeight, color);
		graphics.fill(x - 2, top + capHeight - 2, x + width + 2, top + capHeight, GuiUtils.scaleColor(color, 0.7F));
		graphics.centeredText(this.font, String.valueOf(index + 1), centerX, top + 2, 1F, 0xFF2B2118, false);

		PatStatsEntry entry = index < this.stats.entries().size() ? this.stats.entries().get(index) : null;
		if (entry == null) {
			graphics.centeredText(this.font, "?", centerX, top - 34, 3F, 0x80FFFFFF, false);
			graphics.endScissor();
			return;
		}
		graphics.centeredText(this.font, GuiUtils.trim(this.font, entry.name(), width - 4), centerX, top + capHeight + 2, 0xFFFFFFFF);
		graphics.centeredText(this.font, GuiUtils.formatNumber(entry.pats()), centerX, top + capHeight + 11, 0xFFFFE9A8);
		graphics.endScissor();

		this.renderMob(graphics, entry, x, top - mobHeight, x + width, top, mouseX, mouseY);
		if (isHovered(x, top, x + width, stageBottom, mouseX, mouseY)) {
			this.requestTooltip(entry);
		}
	}

	private void renderOthers(PatGraphics graphics, int y, int mouseX, int mouseY) {
		if (this.stats.entries().size() <= 3) {
			return;
		}
		int cardWidth = 28;
		int cardHeight = 28;
		List<PatStatsEntry> others = this.stats.entries().subList(3, this.stats.entries().size());
		int contentWidth = others.size() * cardWidth;
		int viewWidth = Math.min(this.width - 40, contentWidth);
		int left = (this.width - viewWidth) / 2;
		this.scroll = Mth.clamp(this.scroll, 0, contentWidth - viewWidth);

		graphics.startScissor(left, y, left + viewWidth, y + cardHeight);
		for (int i = 0; i < others.size(); i++) {
			PatStatsEntry entry = others.get(i);
			int x = left + i * cardWidth - this.scroll;
			if (x + cardWidth <= left || x >= left + viewWidth) {
				continue;
			}
			boolean hovered = isHovered(Math.max(x, left), y, Math.min(x + cardWidth, left + viewWidth), y + cardHeight, mouseX, mouseY);
			graphics.fill(x + 1, y, x + cardWidth - 1, y + cardHeight, hovered ? 0x60FFFFFF : 0x50000000);
			PatStatsMob.renderIcon(graphics, entry, x + (cardWidth - 16) / 2, y + 1, 16, 16, -1);
			graphics.centeredText(this.font, GuiUtils.formatCompactNumber(entry.pats()), x + cardWidth / 2, y + 18, 0xFFDDDDDD);
			if (hovered) {
				this.requestTooltip(entry);
			}
		}
		graphics.endScissor();
		if (this.scroll > 0) {
			graphics.centeredText(this.font, "<", left - 8, y + 10, 0xFFFFFFFF);
		}
		if (this.scroll < contentWidth - viewWidth) {
			graphics.centeredText(this.font, ">", left + viewWidth + 8, y + 10, 0xFFFFFFFF);
		}
	}

	private void renderConfetti(PatGraphics graphics) {
		long time = this.getElapsedTime() - 900;
		if (this.stats.isEmpty() || time < 0 || time > 7_000) {
			return;
		}
		int[] colors = {0xFFFF6B6B, 0xFFFFD75E, 0xFF6BCB77, 0xFF4D96FF, 0xFFE27BFF};
		Random random = new Random(this.stats.totalPats());
		graphics.pushForeground();
		for (int i = 0; i < 80; i++) {
			float speed = 0.05F + random.nextFloat() * 0.06F;
			float sway = random.nextFloat() * 6F;
			int x = Math.round(random.nextFloat() * this.width + (float) Math.sin(time / 250F + i) * sway);
			int y = Math.round(-10F - random.nextFloat() * 120F + time * speed);
			boolean flipped = (time / 150 + i) % 2 == 0;
			graphics.fill(x, y, x + (flipped ? 3 : 2), y + (flipped ? 2 : 3), colors[i % colors.length]);
		}
		graphics.pop();
	}

	@Override
	protected void onScroll(double amount) {
		this.scroll -= (int) Math.round(amount * 28);
	}
}
