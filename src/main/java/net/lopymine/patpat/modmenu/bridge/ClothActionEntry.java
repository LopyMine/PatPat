package net.lopymine.patpat.modmenu.bridge;

//? if cloth-config {

/*import java.util.*;
import me.shedaniel.clothconfig2.gui.entries.TooltipListEntry;
import net.lopymine.patpat.client.render.PatGraphics;
import net.lopymine.patpat.modmenu.common.PatDescription;
import net.lopymine.patpat.modmenu.common.option.ActionOption;
import net.lopymine.patpat.utils.GuiUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;

//? if >=1.20 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/^import com.mojang.blaze3d.vertex.PoseStack;
^///?}

//? if >=1.17 {
import net.minecraft.client.gui.narration.NarratableEntry;
//?}

public class ClothActionEntry extends TooltipListEntry<Object> {

	private final Button button;

	public ClothActionEntry(ActionOption option) {
		super(option.getName(), () -> getTooltip(option));
		this.button = GuiUtils.createButton(option.getText(), 0, 0, 150, 20, button -> option.getAction().accept(Minecraft.getInstance().screen));
	}

	private static Optional<Component[]> getTooltip(ActionOption option) {
		PatDescription description = option.getDescription();
		return description == null ? Optional.empty() : Optional.of(new Component[]{description.getText()});
	}

	//? if >=26.1 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float delta) {
		super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, hovered, delta);
		this.renderName(new PatGraphics(graphics), x, y, entryWidth);
		this.button.extractRenderState(graphics, mouseX, mouseY, delta);
	}
	//?} elif >=1.20 {
	/^@Override
	public void render(GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float delta) {
		super.render(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, hovered, delta);
		this.renderName(new PatGraphics(graphics), x, y, entryWidth);
		this.button.render(graphics, mouseX, mouseY, delta);
	}
	^///?} else {
	/^@Override
	public void render(PoseStack graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float delta) {
		super.render(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, hovered, delta);
		this.renderName(new PatGraphics(graphics), x, y, entryWidth);
		this.button.render(graphics, mouseX, mouseY, delta);
	}
	^///?}

	private void renderName(PatGraphics graphics, int x, int y, int entryWidth) {
		Font font = Minecraft.getInstance().font;
		Component name = this.getDisplayedFieldName();
		boolean bidirectional = font.isBidirectional();
		int nameX = bidirectional ? x + entryWidth - font.width(name) : x;
		int buttonX = bidirectional ? x : x + entryWidth - this.button.getWidth();
		graphics.text(font, name.getVisualOrderText(), nameX, y + 6, this.getPreferredTextColor(), true);
		GuiUtils.setPosition(this.button, buttonX, y);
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
	public void save() {
	}

	@Override
	public List<? extends GuiEventListener> children() {
		return List.of(this.button);
	}

	//? if >=1.17 {
	@Override
	public List<? extends NarratableEntry> narratables() {
		return List.of(this.button);
	}
	//?}
}
*///?}
