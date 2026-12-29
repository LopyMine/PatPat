package net.lopymine.patpat.utils.mixin;

import net.minecraft.world.entity.Entity;

@SuppressWarnings("java:S100")
public interface EntityRenderStateWithParent {

	void patPat$setEntity(Entity entity);

	Entity patPat$getEntity();

	void patPat$setTickDelta(float tickDelta);

	float patPat$getTickDelta();

	void patPat$setSquish(float squish);

	float patPat$getSquish();

	void patPat$setStatsMob(boolean statsMob);

	boolean patPat$isStatsMob();
}
