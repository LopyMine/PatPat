package net.lopymine.patpat.mixin;

//? if fabric && >=1.21.6 && <1.21.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.*;
import net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.render.state.pip.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderer.class)
public class GuiRendererMixin {

	@Unique
	private final List<GuiEntityRenderer> patPat$statsRenderers = new ArrayList<>();

	@Unique
	private int patPat$usedStatsRenderers;

	@Inject(at = @At("HEAD"), method = "preparePictureInPicture")
	private void resetStatsRenderers(CallbackInfo ci) {
		this.patPat$usedStatsRenderers = 0;
	}

	@WrapOperation(at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"), method = "preparePictureInPictureState", require = 0)
	private Object getStatsRenderer(Map<?, ?> instance, Object key, Operation<Object> original, @Local(argsOnly = true) PictureInPictureRenderState state) {
		if (!(state instanceof GuiEntityRenderState entityState) || !((EntityRenderStateWithParent) entityState.renderState()).patPat$isStatsMob()) {
			return original.call(instance, key);
		}
		if (this.patPat$usedStatsRenderers == this.patPat$statsRenderers.size()) {
			Minecraft minecraft = Minecraft.getInstance();
			this.patPat$statsRenderers.add(new GuiEntityRenderer(minecraft.renderBuffers().bufferSource(), minecraft.getEntityRenderDispatcher()));
		}
		return this.patPat$statsRenderers.get(this.patPat$usedStatsRenderers++);
	}

	@Inject(at = @At("TAIL"), method = "close")
	private void closeStatsRenderers(CallbackInfo ci) {
		this.patPat$statsRenderers.forEach(GuiEntityRenderer::close);
		this.patPat$statsRenderers.clear();
	}
}
*///?}
