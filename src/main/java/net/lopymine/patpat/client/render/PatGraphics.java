package net.lopymine.patpat.client.render;

import java.util.List;
import net.lopymine.patpat.utils.TextUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

//? if >=1.20 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
*///?}

//? if <1.21.2 {
/*import com.mojang.blaze3d.systems.RenderSystem;
*///?}

public class PatGraphics /*? if <1.20 {*//*extends GuiComponent *//*?}*/ {

	//? if >=1.20 {
	private final GuiGraphicsExtractor graphics;

	public PatGraphics(GuiGraphicsExtractor graphics) {
		this.graphics = graphics;
	}

	public GuiGraphicsExtractor getParent() {
		return this.graphics;
	}
	//?} else {
	/*private final PoseStack poseStack;

	public PatGraphics(PoseStack poseStack) {
		this.poseStack = poseStack;
	}

	public PoseStack pose() {
		return this.poseStack;
	}
	*///?}

	//? if >=1.20 && <1.21.6 {
	/*public com.mojang.blaze3d.vertex.PoseStack pose() {
		return this.graphics.pose();
	}
	*///?}

	public void push() {
		//? if >=1.21.6 {
		this.graphics.pose().pushMatrix();
		//?} else {
		/*this.pose().pushPose();
		*///?}
	}

	public void pushForeground() {
		this.push();
		//? if <1.21.6 {
		/*this.pose().translate(0F, 0F, 250F);
		*///?}
	}

	public void pop() {
		//? if >=1.21.6 {
		this.graphics.pose().popMatrix();
		//?} else {
		/*this.pose().popPose();
		*///?}
	}

	public void translate(float x, float y) {
		//? if >=1.21.6 {
		this.graphics.pose().translate(x, y);
		//?} else {
		/*this.pose().translate(x, y, 0F);
		*///?}
	}

	public void scale(float scale) {
		//? if >=1.21.6 {
		this.graphics.pose().scale(scale, scale);
		//?} else {
		/*this.pose().scale(scale, scale, 1F);
		*///?}
	}

	public void fill(int x1, int y1, int x2, int y2, int color) {
		//? if >=1.20 {
		this.graphics.fill(x1, y1, x2, y2, color);
		//?} else {
		/*GuiComponent.fill(this.poseStack, x1, y1, x2, y2, color);
		*///?}
	}

	public void gradient(int x1, int y1, int x2, int y2, int topColor, int bottomColor) {
		//? if >=1.20 {
		this.graphics.fillGradient(x1, y1, x2, y2, topColor, bottomColor);
		//?} else {
		/*this.fillGradient(this.poseStack, x1, y1, x2, y2, topColor, bottomColor);
		*///?}
	}

	public void outline(int x1, int y1, int x2, int y2, int color) {
		this.fill(x1, y1, x2, y1 + 1, color);
		this.fill(x1, y2 - 1, x2, y2, color);
		this.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
		this.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
	}

	public void text(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
		//? if >=26.1 {
		this.graphics.text(font, text, x, y, color, shadow);
		//?} elif >=1.20 {
		/*this.graphics.drawString(font, text, x, y, color, shadow);
		*///?} else {
		/*if (shadow) {
			font.drawShadow(this.poseStack, text, x, y, color);
		} else {
			font.draw(this.poseStack, text, x, y, color);
		}
		*///?}
	}

	public void centeredText(Font font, FormattedCharSequence text, int centerX, int y, int color) {
		this.text(font, text, centerX - font.width(text) / 2, y, color, true);
	}

	public void centeredText(Font font, Component text, int centerX, int y, int color) {
		this.centeredText(font, text.getVisualOrderText(), centerX, y, color);
	}

	public void centeredText(Font font, String text, int centerX, int y, int color) {
		this.centeredText(font, TextUtils.literal(text), centerX, y, color);
	}

	public void centeredText(Font font, String text, float centerX, float y, float scale, int color, boolean shadow) {
		FormattedCharSequence sequence = TextUtils.literal(text).getVisualOrderText();
		this.push();
		this.translate(centerX, y);
		this.scale(scale);
		this.text(font, sequence, -font.width(sequence) / 2, 0, color, shadow);
		this.pop();
	}

	public void texture(Identifier texture, int x, int y, float u, float v, int width, int height, int regionWidth, int regionHeight, int textureWidth, int textureHeight, int color) {
		//? if >=1.21.6 {
		this.graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, color);
		//?} elif >=1.21.2 {
		/*this.graphics.blit(net.minecraft.client.renderer.RenderTypes::guiTextured, texture, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, color);
		*///?} else {
		/*float alpha = (color >>> 24) / 255F;
		float red = (color >> 16 & 255) / 255F;
		float green = (color >> 8 & 255) / 255F;
		float blue = (color & 255) / 255F;
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		//? if >=1.20 {
		this.graphics.setColor(red, green, blue, alpha);
		this.graphics.blit(texture, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
		this.graphics.setColor(1F, 1F, 1F, 1F);
		//?} elif >=1.17 {
		/^RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexShader);
		RenderSystem.setShaderTexture(0, texture);
		RenderSystem.setShaderColor(red, green, blue, alpha);
		GuiComponent.blit(this.poseStack, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
		RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
		^///?} else {
		/^Minecraft.getInstance().getTextureManager().bind(texture);
		RenderSystem.color4f(red, green, blue, alpha);
		GuiComponent.blit(this.poseStack, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
		RenderSystem.color4f(1F, 1F, 1F, 1F);
		^///?}
		*///?}
	}

	public void startScissor(int x1, int y1, int x2, int y2) {
		//? if >=1.20 {
		this.graphics.enableScissor(x1, y1, x2, y2);
		//?} else {
		/*Window window = Minecraft.getInstance().getWindow();
		double scale = window.getGuiScale();
		int width = Math.max(0, (int) ((x2 - x1) * scale));
		int height = Math.max(0, (int) ((y2 - y1) * scale));
		RenderSystem.enableScissor((int) (x1 * scale), (int) (window.getHeight() - y2 * scale), width, height);
		*///?}
	}

	public void endScissor() {
		//? if >=1.20 {
		this.graphics.disableScissor();
		//?} else {
		/*RenderSystem.disableScissor();
		*///?}
	}

	public void tooltip(Screen screen, Font font, List<Component> tooltip, int x, int y) {
		//? if >=1.21.6 {
		this.graphics.setComponentTooltipForNextFrame(font, tooltip, x, y);
		//?} elif >=1.20 {
		/*this.graphics.renderComponentTooltip(font, tooltip, x, y);
		*///?} else {
		/*screen.renderComponentTooltip(this.poseStack, tooltip, x, y);
		*///?}
	}

	public void requestPointingCursor() {
		//? if >=1.21.9 {
		this.graphics.requestCursor(com.mojang.blaze3d.platform.cursor.CursorTypes.POINTING_HAND);
		//?}
	}
}
