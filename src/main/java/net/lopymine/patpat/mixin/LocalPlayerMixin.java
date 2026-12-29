package net.lopymine.patpat.mixin;

//? if >=1.21.11 {

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import java.util.function.Predicate;
import lombok.experimental.ExtensionMethod;
import net.lopymine.patpat.client.manager.PatPatClientManager;
import net.lopymine.patpat.extension.EntityExtension;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@ExtensionMethod(EntityExtension.class)
@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {

	@WrapOperation(
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/item/component/AttackRange;getClosesetHit(Lnet/minecraft/world/entity/Entity;FLjava/util/function/Predicate;)Lnet/minecraft/world/phys/HitResult;"
			),
			method = "raycastHitResult"
	)
	private HitResult makeAllMobsPattable(AttackRange instance, Entity entity, float f, Predicate<Entity> predicate, Operation<HitResult> original) {
		if (!entity.isMarked()) {
			return original.call(instance, entity, f, predicate);
		}
		return original.call(instance, entity, f, (Predicate<Entity>) PatPatClientManager::canTarget);
	}

	@WrapOperation(
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"
			),
			method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;"
	)
	private static EntityHitResult makeAllMobsPattable(Entity entity, Vec3 from, Vec3 to, AABB box, Predicate<Entity> predicate, double distance, Operation<EntityHitResult> original) {
		if (!entity.isMarked()) {
			return original.call(entity, from, to, box, predicate, distance);
		}
		return original.call(entity, from, to, box, (Predicate<Entity>) PatPatClientManager::canTarget, distance);
	}

}
//?}
