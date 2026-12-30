package net.lopymine.patpat.client.stats;

import lombok.Getter;
import net.lopymine.patpat.client.PatPatClient;
import net.lopymine.patpat.client.config.PatPatClientConfig;
import net.lopymine.patpat.client.config.resourcepack.*;
import net.lopymine.patpat.utils.GuiUtils;
import net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.*;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jetbrains.annotations.Nullable;
import org.joml.*;
import java.lang.Math;

public class PatStatsMob {

	@Getter
	private final PatStatsEntry entry;
	@Nullable
	private final LivingEntity entity;
	private final CustomAnimationSettingsConfig animation;
	private long patTime = -1L;

	public PatStatsMob(PatStatsEntry entry) {
		this.entry     = entry;
		this.entity    = createEntity(entry);
		this.animation = this.entity == null ? CustomAnimationSettingsConfig.DEFAULT_PATPAT_ANIMATION : CustomAnimationSettingsConfig.of(this.entity, PlayerConfig.currentSession());
	}

	@Nullable
	private static LivingEntity createEntity(PatStatsEntry entry) {
		Minecraft minecraft = Minecraft.getInstance();
		if (entry.type() == null || minecraft.level == null) {
			return null;
		}
		if (entry.isPlayer()) {
			return minecraft.player;
		}
		try {
			if (!(entry.type().create(minecraft.level, EntitySpawnReason.LOAD) instanceof LivingEntity livingEntity)) {
				return null;
			}
			livingEntity.setId(-1);
			resetRotation(livingEntity);
			return livingEntity;
		} catch (Exception e) {
			PatPatClient.LOGGER.warn("Failed to create {} for stats screen:", entry.id(), e);
			return null;
		}
	}

	private static void resetRotation(LivingEntity entity) {
		float rotation = 180F;
		entity.setYRot(rotation);
		entity.yRotO     = rotation;
		entity.yBodyRot  = rotation;
		entity.yBodyRotO = rotation;
		entity.yHeadRot  = rotation;
		entity.yHeadRotO = rotation;
	}

	public static void renderIcon(GuiGraphicsExtractor graphics, PatStatsEntry entry, int x, int y, int width, int height, int color) {
		if (entry.isPlayer()) {
			Minecraft minecraft = Minecraft.getInstance();
			renderFace(graphics, minecraft.player == null ? DefaultPlayerSkin.get(minecraft.getGameProfile()) : minecraft.player.getSkin(), x, y, width, height, color);
			return;
		}
		if (entry.isMannequin()) {
			renderFace(graphics, DefaultPlayerSkin.getDefaultSkin(), x, y, width, height, color);
			return;
		}
		if (entry.icon() != null) {
			GuiUtils.drawTexture(graphics, entry.icon(), x, y, 0F, 0F, width, height, 16, 16, 16, 16, color);
			return;
		}
		GuiUtils.drawTexture(graphics, CustomAnimationSettingsConfig.DEFAULT_PATPAT_ANIMATION.getTexture(), x, y, 0F, 0F, width, height, 112, 112, 560, 112, color);
	}

	private static void renderFace(GuiGraphicsExtractor graphics, PlayerSkin skin, int x, int y, int width, int height, int color) {
		Identifier texture = skin.body().texturePath();
		GuiUtils.drawTexture(graphics, texture, x, y, 8F, 8F, width, height, 8, 8, 64, 64, color);
		GuiUtils.drawTexture(graphics, texture, x, y, 40F, 8F, width, height, 8, 8, 64, 64, color);
	}

	public void pat() {
		this.patTime = Util.getMillis();
		PatPatClientConfig config = PatPatClientConfig.getInstance();
		SoundConfig sound = this.animation.getSoundConfig();
		if (sound == null || !config.getSoundsConfig().isSoundsEnabled()) {
			return;
		}
		float pitch = Mth.lerp((float) Math.random(), sound.minPitch(), sound.maxPitch());
		GuiUtils.playSound(sound.sound(), pitch, sound.volume() * config.getSoundsConfig().getSoundsVolume());
	}

	public void render(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int mouseX, int mouseY) {
		float progress = this.getPatProgress();
		int modelHeight = (int) ((y2 - y1) * 0.8F);
		int top = this.entity == null ?
				this.renderFlat(graphics, x1, x2, y2, modelHeight, progress)
				:
				this.renderEntity(graphics, this.entity, x1, y1, x2, y2, modelHeight, mouseX, mouseY, progress);
		if (progress >= 0F) {
			this.renderHand(graphics, (x1 + x2) / 2, top, (int) ((x2 - x1) * 0.55F), progress);
		}
	}

	private float getPatProgress() {
		if (this.patTime < 0L) {
			return -1F;
		}
		float progress = (float) (Util.getMillis() - this.patTime) / this.animation.getDuration();
		if (progress >= 1F) {
			this.patTime = -1L;
			return -1F;
		}
		return (float) (1 - Math.pow(1 - progress, 2));
	}

	private float getSquish(float progress, float height) {
		if (progress < 0F) {
			return 1F;
		}
		float range = Math.min(PatPatClientConfig.getInstance().getVisualConfig().getPatWeight() / height, 0.9F);
		return (float) (1 - range * Math.sin(progress * Math.PI));
	}

	private int renderFlat(GuiGraphicsExtractor graphics, int x1, int x2, int bottom, int maxHeight, float progress) {
		int size = Math.min(48, Math.min(x2 - x1, maxHeight) / 16 * 16);
		int height = (int) (size * this.getSquish(progress, 1F));
		renderIcon(graphics, this.entry, (x1 + x2 - size) / 2, bottom - height, size, height, -1);
		return bottom - height;
	}

	private int renderEntity(GuiGraphicsExtractor graphics, LivingEntity entity, int x1, int y1, int x2, int y2, int maxHeight, int mouseX, int mouseY, float progress) {
		Minecraft minecraft = Minecraft.getInstance();
		long millis = Util.getMillis();
		boolean fake = entity != minecraft.player;
		if (fake) {
			entity.tickCount = (int) (millis / 50L % 72_000L);
		}

		EntityRenderState state = minecraft.getEntityRenderDispatcher().extractEntity(entity, fake ? millis % 50L / 50F : 1F);
		float xAngle = (float) Math.atan(((x1 + x2) / 2F - mouseX) / 40F);
		float yAngle = (float) Math.atan(((y1 + y2) / 2F - mouseY) / 40F);
		if (state instanceof LivingEntityRenderState livingState) {
			livingState.bodyRot = 180F + xAngle * 20F;
			livingState.yRot    = xAngle * 20F;
			livingState.xRot    = -yAngle * 20F;
			livingState.boundingBoxWidth /= livingState.scale;
			livingState.boundingBoxHeight /= livingState.scale;
			livingState.scale = 1F;
		}
		state.nameTag      = null;
		state.scoreText    = null;
		state.lightCoords  = 0xF000F0;
		state.outlineColor = 0;
		state.shadowPieces.clear();

		float height = Math.max(state.boundingBoxHeight, 0.3F);
		float width = Math.max(state.boundingBoxWidth, 0.3F);
		float squish = this.getSquish(progress, height);
		float scale = Math.min((x2 - x1) / (width * 1.6F), maxHeight / (height * 1.05F));

		EntityRenderStateWithParent stateWithParent = (EntityRenderStateWithParent) state;
		stateWithParent.patPat$setEntity(null);
		stateWithParent.patPat$setSquish(squish);

		Quaternionf cameraAngle = new Quaternionf().rotateX(yAngle * 8F * Mth.DEG_TO_RAD);
		Quaternionf rotation = new Quaternionf().rotateZ(Mth.PI).mul(cameraAngle);
		int sideMargin = (x2 - x1) / 4;
		int top = y1 - (y2 - y1) / 3;
		Vector3f translation = new Vector3f(0F, ((y2 - top) / 2F - 2F) / scale, 0F);
		graphics.entity(state, scale, translation, rotation, cameraAngle, x1 - sideMargin, top, x2 + sideMargin, y2);
		return (int) (y2 - 2 - height * scale * squish);
	}

	private void renderHand(GuiGraphicsExtractor graphics, int centerX, int top, int size, float progress) {
		FrameConfig frameConfig = this.animation.getFrameConfig();
		int textureWidth = this.animation.getTextureWidth();
		int textureHeight = this.animation.getTextureHeight();
		if (textureWidth <= 0 || textureHeight <= 0) {
			return;
		}
		int frameWidth = textureWidth / frameConfig.totalFrames();
		int frame = Math.clamp((int) (frameConfig.totalFrames() * progress), 0, frameConfig.totalFrames() - 1);
		float ratio = (float) size / Math.max(frameWidth, textureHeight);
		int width = Math.round(frameWidth * ratio);
		int height = Math.round(textureHeight * ratio);
		GuiUtils.drawTexture(graphics, this.animation.getTexture(), centerX - width / 2, top - height * 6 / 10, frame * frameWidth, 0F, width, height, frameWidth, textureHeight, textureWidth, textureHeight, -1);
	}
}
