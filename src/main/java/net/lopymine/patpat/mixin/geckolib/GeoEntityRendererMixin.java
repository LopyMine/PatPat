package net.lopymine.patpat.mixin.geckolib;

//? if geckolib {

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import net.lopymine.patpat.client.render.PatPatClientRenderer;
import net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent;
import net.minecraft.world.entity.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GeoEntityRenderer.class)
public abstract class GeoEntityRendererMixin {

	@Inject(at = @At(value = "HEAD"), method = "scaleModelForRender")
	private void render(RenderPassInfo<?> renderPassInfo, float widthScale, float heightScale, CallbackInfo ci) {
		EntityRenderStateWithParent stateWithParent = (EntityRenderStateWithParent) (Object) renderPassInfo.renderState();
		Entity entity = stateWithParent.patPat$getEntity();
		float partialTick = stateWithParent.patPat$getTickDelta();
		if (!(entity instanceof LivingEntity livingEntity)) {
			return;
		}
		PatPatClientRenderer.scaleEntityIfPatted(livingEntity, renderPassInfo.poseStack(), partialTick);
	}

}
//?}

