package net.lopymine.patpat.mixin;

//? >=1.21.2 {
import net.lopymine.patpat.utils.mixin.EntityRenderStateWithParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements EntityRenderStateWithParent {

	@Unique
	private Entity patPat$entity;

	@Unique
	private float patPat$tickDelta;

	@Unique
	private float patPat$squish = 1F;

	@Unique
	private boolean patPat$statsMob;

	@Override
	public void patPat$setEntity(Entity entity) {
		this.patPat$entity = entity;
	}

	@Override
	public Entity patPat$getEntity() {
		return this.patPat$entity;
	}

	@Override
	public void patPat$setTickDelta(float tickDelta) {
		this.patPat$tickDelta = tickDelta;
	}

	@Override
	public float patPat$getTickDelta() {
		return this.patPat$tickDelta;
	}

	@Override
	public void patPat$setSquish(float squish) {
		this.patPat$squish = squish;
	}

	@Override
	public float patPat$getSquish() {
		return this.patPat$squish;
	}

	@Override
	public void patPat$setStatsMob(boolean statsMob) {
		this.patPat$statsMob = statsMob;
	}

	@Override
	public boolean patPat$isStatsMob() {
		return this.patPat$statsMob;
	}
}
//?}