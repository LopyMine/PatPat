package net.lopymine.patpat.client.manager;

import java.util.*;
import lombok.*;
import lombok.experimental.ExtensionMethod;
import net.lopymine.patpat.client.PatPatClient;
import net.lopymine.patpat.client.config.PatPatClientConfig;
import net.lopymine.patpat.client.config.list.PatPatClientIgnoreMobListConfig;
import net.lopymine.patpat.client.config.resourcepack.*;
import net.lopymine.patpat.client.keybinding.PatPatClientKeybindingManager;
import net.lopymine.patpat.client.render.PatPatClientRenderer;
import net.lopymine.patpat.client.render.PatPatClientRenderer.PacketPat;
import net.lopymine.patpat.entity.PatEntity;
import net.lopymine.patpat.extension.*;
import net.lopymine.patpat.logger.PatLogger;
import net.lopymine.patpat.tests.PatPatTestMode;
import net.lopymine.patpat.utils.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import org.jetbrains.annotations.*;

//? if >=26.3 {
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
//?} else {
/*import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.world.InteractionHand;
*///?}

@ExtensionMethod(value = {EntityExtension.class, GameProfileExtension.class})
public class PatPatClientManager {

	// TODO: сделать либо отдельный метод с immutable мапой, либо плдучение по UUID для GameTest
	public static final Map<UUID, PatEntity> PAT_ENTITIES = new HashMap<>();

	public static final PatLogger LOGGER = PatPatClient.LOGGER.extend("PatManager");

	@Setter
	@Getter
	private static int patCooldown = 0;

	private PatPatClientManager() {
		throw new IllegalStateException("Manager class");
	}

	@Nullable
	public static PatEntity getPatEntity(@NotNull LivingEntity entity) {
		return PAT_ENTITIES.getOrDefault(entity.getUUID(), null);
	}

	public static void tickEntities() {
		PAT_ENTITIES.values().removeIf((patEntity) -> {
			patEntity.tick();
			return PatPatClientManager.expired(patEntity, 0.0F);
		});
	}

	public static void removePatEntity(@NotNull LivingEntity entity) {
		PAT_ENTITIES.remove(entity.getUUID());
	}

	public static void removePatEntity(@NotNull PatEntity patEntity) {
		LivingEntity entity = patEntity.getEntity();
		if (entity != null) {
			PatPatClientManager.removePatEntity(entity);
		}
	}

	public static PatEntity pat(@NotNull LivingEntity entity, @NotNull PlayerConfig whoPatted) {
		LOGGER.debug("{} just patted {}", whoPatted.name(), entity.getName().getString());

		UUID uuid = entity.getUUID();
		PatEntity patEntity = PAT_ENTITIES.get(uuid);
		if (patEntity == null) {
			patEntity = new PatEntity(entity, whoPatted);
			PAT_ENTITIES.put(uuid, patEntity);
		} else {
			patEntity.resetAnimation();
		}
		return patEntity;
	}

	public static boolean expired(PatEntity patEntity, float tickDelta) {
		if (PatPatTestMode.isEnabled()) {
			return false;
		}
		CustomAnimationSettingsConfig animationConfig = patEntity.getAnimation();
		int duration = animationConfig.getDuration();
		return patEntity.getProgress(tickDelta) > duration;
	}

	public static float getAnimationProgress(PatEntity patEntity, float tickDelta) {
		CustomAnimationSettingsConfig animationConfig = patEntity.getAnimation();
		int duration = animationConfig.getDuration();

		float animationProgress = patEntity.getProgress(tickDelta) / duration;
		animationProgress = (float) (1 - Math.pow(1 - animationProgress, 2));
		int totalFrames = animationConfig.getFrameConfig().totalFrames();

		int frame = Math.clamp((int) Math.floor(totalFrames * animationProgress), 0, totalFrames - 1);
		patEntity.setCurrentFrame(frame);

		float range = PatPatClientConfig.getInstance().getVisualConfig().getPatWeight() / patEntity.getEntity().getBbHeight();
		return ((float) ((1 - range) + range * (1 - Math.sin(animationProgress * Math.PI))));
	}

	public static void clearPatEntities() {
		PAT_ENTITIES.clear();
	}

	public static void requestPat() {
		PatPatClientConfig config = PatPatClientConfig.getInstance();
		if (!config.getMainConfig().isModEnabled()) {
			return;
		}

		if (!PatPatClientKeybindingManager.getPatKeybinding().isDown()) {
			return;
		}

		if (patCooldown != 0) {
			LOGGER.debug("Pat rejected: Cooldown");
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;

		if (player == null) {
			LOGGER.debug("Pat rejected: Player is null");
			return;
		}

		if (player.isDeadOrDying()) {
			LOGGER.debug("Pat rejected: Player is dead");
			return;
		}

		LivingEntity pattedEntity = PatPatClientManager.getPatEntityFromHitResult();
		if (pattedEntity == null) {
			LOGGER.debug("Pat rejected: Patted entity is null");
			return;
		}

		PatPatClientRenderer.registerClientPacket(new PacketPat(pattedEntity, PlayerConfig.currentSession(), player, false));
		sendServerSwing(config, player);

		PatPatClientManager.patCooldown = 4;
		Minecraft.getInstance().options.keyUse.setDown(false);
		Minecraft.getInstance().options.keyUse.clickCount = 0;
	}

	// Must be sent before the player's movement packet, like vanilla swings.
	// Anti-cheats kick players for a swing sent between the movement packet and the end of the tick.
	private static void sendServerSwing(PatPatClientConfig config, LocalPlayer player) {
		if (!config.getVisualConfig().isServerSwingHandEnabled() || player.isSpectator()) {
			return;
		}
		//? if >=26.3 {
		player.connection.send(ServerboundPunchPacket.INSTANCE);
		//?} else {
		/*player.connection.send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
		*///?}
	}

	public static boolean canPat() {
		PatPatClientConfig config = PatPatClientConfig.getInstance();
		if (!config.getMainConfig().isModEnabled()) {
			return false;
		}
		if (!PatPatClientKeybindingManager.getPatKeybinding().isDown()) {
			return false;
		}
		return getPatEntityFromHitResult() != null;
	}

	public static boolean canTarget(Entity entity) {
		return EntitySelector.NO_SPECTATORS.test(entity) && (entity instanceof LivingEntity || entity.isPickable());
	}

	@Nullable
	public static LivingEntity getPatEntityFromHitResult() {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.level == null || player.isDeadOrDying()) {
			return null;
		}

		if (!player.getMainHandItem().isEmpty()) {
			LOGGER.debug("Pat rejected: Main hand is not empty");
			return null;
		}

		Entity cameraEntity = minecraft.getCameraEntity();
		if (cameraEntity == null) {
			LOGGER.debug("Pat rejected: Camera entity is null");
			return null;
		}

		ProfilerUtils.push("patpat$pick");

		float tickDelta = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);

		cameraEntity.mark(true);
		HitResult result = player.raycastHitResult(tickDelta, cameraEntity);
		cameraEntity.mark(false);
		ProfilerUtils.pop();

		if (!(result instanceof EntityHitResult hitResult)) {
			LOGGER.debug("Pat rejected: No entity in crosshair");
			return null;
		}

		if (hasActiveLeash(player)) {
			LOGGER.debug("Pat rejected: Player has lead");
			return null;
		}

		if (!(hitResult.getEntity() instanceof LivingEntity pattedEntity)) {
			LOGGER.debug("Pat rejected: Entity is not LivingEntity");
			return null;
		}

		if (pattedEntity.isInvisible()) {
			LOGGER.debug("Pat rejected: Patted entity is invisible");
			return null;
		}

		if (PatPatClientIgnoreMobListConfig.getInstance().isIgnored(pattedEntity.getType())) {
			LOGGER.debug("Pat rejected: Entity type in IgnoreMobList");
			return null;
		}

		return pattedEntity;
	}


	private static boolean hasActiveLeash(Player player) {
		double d = 32.0F;
		AABB aABB = VersionedThings.getAABBFromPosition(player.getPosition(0), d, d, d);

		for (Entity entity : VersionedThings.getLevel(player).getEntitiesOfClass(Entity.class, aABB)) {
			if (!(entity instanceof Leashable leashable)) {
				continue;
			}
			if (leashable.getLeashHolder() == player) {
				return true;
			}
		}
		return false;
	}
}
