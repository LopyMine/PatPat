package net.lopymine.patpat.client.stats;

import lombok.experimental.UtilityClass;
import net.lopymine.patpat.client.render.PatGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

//? if >=1.21.6 {
import net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent;
import net.minecraft.client.renderer.entity.state.*;
import org.joml.*;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
*///?}

@UtilityClass
public class PatStatsEntityRenderer {

	//? if >=1.21.6 {
	public static void render(PatGraphics graphics, LivingEntity entity, int x1, int y1, int x2, int y2, float scale, float xAngle, float yAngle, float squish, float tickDelta) {
		EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity).createRenderState(entity, tickDelta);
		if (state instanceof LivingEntityRenderState livingState) {
			livingState.bodyRot = 180F + xAngle * 20F;
			livingState.yRot    = xAngle * 20F;
			livingState.xRot    = -yAngle * 20F;
		}
		state.nameTag = null;
		//? if >=26.1 {
		state.scoreText = null;
		//?}
		//? if >=1.21.9 {
		state.lightCoords  = 0xF000F0;
		state.outlineColor = 0;
		state.shadowPieces.clear();
		//?}
		//? if <1.21.11 {
		/*state.hitboxesRenderState = null;
		*///?}

		EntityRenderStateWithParent stateWithParent = (EntityRenderStateWithParent) state;
		stateWithParent.patPat$setEntity(null);
		stateWithParent.patPat$setSquish(squish);
		stateWithParent.patPat$setStatsMob(true);

		int sideMargin = (x2 - x1) / 4;
		int top = y1 - (y2 - y1) / 3;
		Quaternionf cameraAngle = new Quaternionf().rotateX(yAngle * 8F * Mth.DEG_TO_RAD);
		Quaternionf rotation = new Quaternionf().rotateZ(Mth.PI).mul(cameraAngle);
		Vector3f translation = new Vector3f(0F, ((y2 - top) / 2F - 2F) / scale, 0F);
		//? if >=26.1 {
		graphics.getParent().entity(state, scale, translation, rotation, cameraAngle, x1 - sideMargin, top, x2 + sideMargin, y2);
		//?} else {
		/*graphics.getParent().submitEntityRenderState(state, scale, translation, rotation, cameraAngle, x1 - sideMargin, top, x2 + sideMargin, y2);
		*///?}
	}
	//?} else {
	/*public static void render(PatGraphics graphics, LivingEntity entity, int x1, int y1, int x2, int y2, float scale, float xAngle, float yAngle, float squish, float tickDelta) {
		float bodyRot = entity.yBodyRot;
		float bodyRotO = entity.yBodyRotO;
		float headRot = entity.yHeadRot;
		float headRotO = entity.yHeadRotO;
		float xRot = getXRot(entity);
		float xRotO = entity.xRotO;

		entity.yBodyRot  = 180F + xAngle * 20F;
		entity.yBodyRotO = entity.yBodyRot;
		entity.yHeadRot  = 180F + xAngle * 40F;
		entity.yHeadRotO = entity.yHeadRot;
		entity.xRotO     = -yAngle * 20F;
		setXRot(entity, entity.xRotO);

		PoseStack poseStack = graphics.pose();
		poseStack.pushPose();
		poseStack.translate((x1 + x2) / 2F, y2 - 2F, 100F);
		//? if >=1.20.5 {
		poseStack.scale(scale, scale, -scale);
		//?} elif >=1.19.3 {
		/^poseStack.last().pose().scale(scale, scale, -scale);
		^///?}
		//? if >=1.19.3 {
		poseStack.mulPose(new org.joml.Quaternionf().rotateZ(Mth.PI).rotateX(yAngle * 8F * Mth.DEG_TO_RAD));
		//?} else {
		/^poseStack.last().pose().multiply(com.mojang.math.Matrix4f.createScaleMatrix(scale, scale, -scale));
		poseStack.mulPose(com.mojang.math.Vector3f.ZP.rotationDegrees(180F));
		poseStack.mulPose(com.mojang.math.Vector3f.XP.rotationDegrees(yAngle * 8F));
		^///?}
		poseStack.scale(1F, squish, 1F);

		EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
		dispatcher.setRenderShadow(false);
		try {
			renderEntity(graphics, dispatcher, entity, poseStack, tickDelta);
		} finally {
			dispatcher.setRenderShadow(true);
			poseStack.popPose();
			entity.yBodyRot  = bodyRot;
			entity.yBodyRotO = bodyRotO;
			entity.yHeadRot  = headRot;
			entity.yHeadRotO = headRotO;
			entity.xRotO     = xRotO;
			setXRot(entity, xRot);
		}
	}
	*///?}

	//? if >=1.21.2 && <1.21.6 {
	/*private static void renderEntity(PatGraphics graphics, EntityRenderDispatcher dispatcher, LivingEntity entity, PoseStack poseStack, float tickDelta) {
		graphics.getParent().flush();
		com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory();
		graphics.getParent().drawSpecial(source -> dispatcher.render(entity, 0D, 0D, 0D, tickDelta, poseStack, source, 0xF000F0));
		graphics.getParent().flush();
		com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
	}
	*///?} elif <1.21.2 {
	/*private static void renderEntity(PatGraphics graphics, EntityRenderDispatcher dispatcher, LivingEntity entity, PoseStack poseStack, float tickDelta) {
		//? if >=1.20 {
		graphics.getParent().flush();
		//?}
		//? if >=1.17 {
		com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory();
		//?}
		MultiBufferSource.BufferSource source = Minecraft.getInstance().renderBuffers().bufferSource();
		com.mojang.blaze3d.systems.RenderSystem.runAsFancy(() -> dispatcher.render(entity, 0D, 0D, 0D, 0F, tickDelta, poseStack, source, 0xF000F0));
		source.endBatch();
		com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
	}
	*///?}

	//? if >=1.17 && <1.21.6 {
	/*private static float getXRot(LivingEntity entity) {
		return entity.getXRot();
	}

	private static void setXRot(LivingEntity entity, float xRot) {
		entity.setXRot(xRot);
	}
	*///?} elif <1.17 {
	/*private static float getXRot(LivingEntity entity) {
		return entity.xRot;
	}

	private static void setXRot(LivingEntity entity, float xRot) {
		entity.xRot = xRot;
	}
	*///?}
}
