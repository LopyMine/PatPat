package net.lopymine.patpat.client.screen;

import net.lopymine.patpat.client.render.PatGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

//? if >=1.20 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}

public abstract class AbstractPatScreen extends Screen {

	@Nullable
	protected final Screen parent;

	protected AbstractPatScreen(Component title, @Nullable Screen parent) {
		super(title);
		this.parent = parent;
	}

	protected void addButtonWidget(Button button) {
		//? if >=1.17 {
		this.addRenderableWidget(button);
		//?} else {
		/*this.addButton(button);
		*///?}
	}

	//? if >=26.1 {
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
		super.extractBackground(graphics, mouseX, mouseY, tickDelta);
		this.renderBody(new PatGraphics(graphics), mouseX, mouseY);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
		super.extractRenderState(graphics, mouseX, mouseY, tickDelta);
		this.renderOverlay(new PatGraphics(graphics), mouseX, mouseY);
	}
	//?} elif >=1.20.2 {
	/*@Override
	public void renderBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
		super.renderBackground(graphics, mouseX, mouseY, tickDelta);
		this.renderBody(new PatGraphics(graphics), mouseX, mouseY);
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
		super.render(graphics, mouseX, mouseY, tickDelta);
		this.renderOverlay(new PatGraphics(graphics), mouseX, mouseY);
	}
	*///?} elif >=1.20 {
	/*@Override
	public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
		this.renderBackground(graphics);
		this.renderBody(new PatGraphics(graphics), mouseX, mouseY);
		super.render(graphics, mouseX, mouseY, tickDelta);
		this.renderOverlay(new PatGraphics(graphics), mouseX, mouseY);
	}
	*///?} else {
	/*@Override
	public void render(PoseStack graphics, int mouseX, int mouseY, float tickDelta) {
		this.renderBackground(graphics);
		this.renderBody(new PatGraphics(graphics), mouseX, mouseY);
		super.render(graphics, mouseX, mouseY, tickDelta);
		this.renderOverlay(new PatGraphics(graphics), mouseX, mouseY);
	}
	*///?}

	protected abstract void renderBody(PatGraphics graphics, int mouseX, int mouseY);

	protected void renderOverlay(PatGraphics graphics, int mouseX, int mouseY) {
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().setScreen(this.parent);
	}
}
