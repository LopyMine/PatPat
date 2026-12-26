package net.lopymine.patpat.modmenu.bridge;

//? if cloth-config {

import java.util.*;
import me.shedaniel.clothconfig2.gui.entries.TooltipListEntry;
import net.lopymine.patpat.modmenu.common.PatDescription;
import net.lopymine.patpat.modmenu.common.option.ActionOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

public class ClothActionEntry extends TooltipListEntry<Object> {

	private final Button button;

	public ClothActionEntry(ActionOption option) {
		super(option.getName(), () -> getTooltip(option));
		this.button = Button.builder(option.getText(), button -> option.getAction().accept(Minecraft.getInstance().gui.screen()))
				.size(150, 20)
				.build();
	}

	private static Optional<Component[]> getTooltip(ActionOption option) {
		PatDescription description = option.getDescription();
		return description == null ? Optional.empty() : Optional.of(new Component[]{description.getText()});
	}

	//? if >=26.4 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth, int entryHeight, boolean hovered) {
		super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, hovered);
		this.renderName(graphics, x, y, entryWidth);
		this.button.extractRenderState(graphics);
	}
	//?} else {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float delta) {
		super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, hovered, delta);
		this.renderName(graphics, x, y, entryWidth);
		this.button.extractRenderState(graphics, mouseX, mouseY, delta);
	}
	*///?}

	private void renderName(GuiGraphicsExtractor graphics, int x, int y, int entryWidth) {
		Font font = Minecraft.getInstance().font;
		Component name = this.getDisplayedFieldName();
		if (font.isBidirectional()) {
			graphics.text(font, name, x + entryWidth - font.width(name), y + 6, this.getPreferredTextColor());
			this.button.setPosition(x, y);
			return;
		}
		graphics.text(font, name, x, y + 6, this.getPreferredTextColor());
		this.button.setPosition(x + entryWidth - this.button.getWidth(), y);
	}

	@Override
	public Object getValue() {
		return null;
	}

	@Override
	public Optional<Object> getDefaultValue() {
		return Optional.empty();
	}

	@Override
	public List<? extends GuiEventListener> children() {
		return List.of(this.button);
	}

	@Override
	public List<? extends NarratableEntry> narratables() {
		return List.of(this.button);
	}
}
//?}
