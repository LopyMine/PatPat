package net.lopymine.patpat.mixin.geckolib;

//? if geckolib {
import net.minecraft.client.renderer.*;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import net.lopymine.patpat.client.render.PatPatClientRenderer;
import net.minecraft.world.entity.Entity;

//? if >=1.19.3 && <=1.21.11 {
/*import software.bernie.geckolib.renderer.GeoEntityRenderer;
*///?}

//? if >=1.21.9 && <=1.21.10 {
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}

//? if =1.21.11 {
/*import software.bernie.geckolib.renderer.base.RenderPassInfo;
*///?}

//? if >=26.1 {
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
//?}

@Pseudo
@Mixin(/*? if <1.19.3 {*/ /*targets = "software.bernie.geckolib3.renderers.geo.GeoEntityRenderer" *//*?} else {*/ GeoEntityRenderer.class /*?}*/)
public abstract class GeoEntityRendererMixin {

	//? if >=1.21.11 {
	@Inject(
			at = @At(value = "HEAD"),
			//? if >=26.1 {
			method = "scaleModelForRender"
			//?} else {
			/*method = "/scaleModelForRender/ desc=/geckolib.renderer.base.RenderPassInfo;/",
			remap = false,
			require = 0
			*///?}
	)
	private void render(RenderPassInfo<?> renderPassInfo, float widthScale, float heightScale, CallbackInfo ci) {
		Object entityRenderState = renderPassInfo.renderState();
		PoseStack poseStack = renderPassInfo.poseStack();
		Entity entity = ((net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent) entityRenderState).patPat$getEntity();
		float partialTick = ((net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent) entityRenderState).patPat$getTickDelta();
		if (!(entity instanceof LivingEntity livingEntity)) {
			return;
		}
	//?} elif >=1.21.10 {
	/*@Inject(at = @At(value = "HEAD"), method = "scaleModelForRender")
	private void render(net.minecraft.client.renderer.entity.state.EntityRenderState entityRenderState, float widthScale, float heightScale, PoseStack poseStack, software.bernie.geckolib.cache.object.BakedGeoModel model, CameraRenderState cameraState, CallbackInfo ci) {
		Entity entity = ((net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent) entityRenderState).patPat$getEntity();
		float partialTick = ((net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent) entityRenderState).patPat$getTickDelta();
		if (!(entity instanceof LivingEntity livingEntity)) {
			return;
		}
	*///?} elif >=1.21.2 {
	/*@Inject(at = @At(value = "HEAD"), method = "render")
	private void render(net.minecraft.client.renderer.entity.state.EntityRenderState entityRenderState, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo ci) {
		Entity entity = ((net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent) entityRenderState).patPat$getEntity();
		float partialTick = ((net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent) entityRenderState).patPat$getTickDelta();
		if (!(entity instanceof LivingEntity livingEntity)) {
			return;
		}
	*///?} elif >=1.19.3 {
	/*@Inject(
			at = @At("HEAD"),
			//? if fabric || neoforge {
			method = "render"
			//?} elif forge {
			/^method = "m_7392_",
			remap = false
			^///?}
	)
	private void render(Entity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo ci) {
	if (!(entity instanceof LivingEntity livingEntity)) {
			return;
	}
	*///?} else {
	/*@Dynamic
	@Inject(at = @At("HEAD"), method = "render", remap = false, require = 0)
	private void render(LivingEntity livingEntity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo ci) {
	*///?}
		PatPatClientRenderer.scaleEntityIfPatted(livingEntity, poseStack, partialTick);
	}
}
//?}

