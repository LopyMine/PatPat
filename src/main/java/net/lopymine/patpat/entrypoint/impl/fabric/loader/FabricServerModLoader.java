package net.lopymine.patpat.entrypoint.impl.fabric.loader;

//? if fabric {
import com.mojang.brigadier.CommandDispatcher;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.lopymine.patpat.entrypoint.loader.server.IServerModLoader;
import net.lopymine.patpat.packet.*;
import net.lopymine.patpat.server.command.PatPatServerCommandManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.players.NameAndId;

//? if >=26.4 {
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

//?} else {
/*import me.lucko.fabric.api.permissions.v0.Permissions;
*///?}

@SuppressWarnings("UnstableApiUsage")
public class FabricServerModLoader implements IServerModLoader {

	//? if >=26.4 {
	private static final Map<String, Identifier> PERMISSIONS = new HashMap<>();
	//?}

	@Override
	public void registerServerCommands(Consumer<CommandDispatcher<CommandSourceStack>> consumer) {
		CommandRegistrationCallback.EVENT.register(((dispatcher, registryAccess, environment) -> {
			consumer.accept(dispatcher);
		}));
	}

	@Override
	public void registerServerPlayerLogListener(ServerPlayerLogListener consumer) {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> { ServerPlayer player =  handler.getPlayer() ;
			consumer.onLog(true, player);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> { ServerPlayer player =  handler.getPlayer() ;
			consumer.onLog(false, player);
		});
	}

	@Override
	public void registerOnServerStart(Runnable runnable) {
		ServerLifecycleEvents.SERVER_STARTED.register((server) -> runnable.run());
	}

	@Override
	public void registerOnServerStop(Runnable runnable) {
		ServerLifecycleEvents.SERVER_STOPPING.register((server) -> runnable.run());
	}

	@Override
	public void registerServerPackets(Consumer<ServerPacketRegister> consumer) {
		consumer.accept(new FabricServerPacketRegister());
	}

	public static class FabricServerPacketRegister implements ServerPacketRegister {

		@Override
		public <P extends BasePatPatPacket<P>> void register(PatPatPacketType<P> type, PacketRegistrationSide registrationSide, PatPatServerPacketHandler<P> handler) {
			if (registrationSide == PacketRegistrationSide.C2S || registrationSide == PacketRegistrationSide.BOTH) {
				var play = PayloadTypeRegistry.serverboundPlay();
				play.register(type.getPacketId(), type.getCodec());
			}
			if (registrationSide == PacketRegistrationSide.S2C || registrationSide == PacketRegistrationSide.BOTH) {
				var play = PayloadTypeRegistry.clientboundPlay();
				play.register(type.getPacketId(), type.getCodec());
			}

			if (registrationSide != PacketRegistrationSide.C2S && registrationSide != PacketRegistrationSide.BOTH) {
				return;
			}

			ServerPlayNetworking.registerGlobalReceiver( type.getPacketId(),
				(packet, context) -> { ServerPlayer sender = context.player(); PacketSender responseSender = context.responseSender();
					if (packet instanceof PingPatPacket<?, ?> pingPacket) {
						pingPacket.setPacketReply(responseSender::sendPacket);
					}
					handler.handle(sender, packet);
				});
		}
	}

	@Override
	public void sendPacketToPlayer(ServerPlayer player, BasePatPatPacket<?> packet) {
		if (packet instanceof PongPatPacket<?> pingPong && pingPong.canPong()) {
			pingPong.pong(packet);
		} else {
			ServerPlayNetworking.send(player, packet);
		}
	}

	@Override
	public boolean hasPermission(ServerPlayer player, String permission) {
		if (player == null) {
			return false;
		}
		//? if >=26.4 {
		Identifier identifier = getPermission(permission);
		if(identifier == null) {
			PatPatServerCommandManager.LOGGER.error("Permission \"{}\" cannot be converted to an Identifier", permission);
			return false;
		}
		return player.checkPermission(identifier, PermissionLevel.GAMEMASTERS);
		//?} else {
		/*return Permissions.check(player, permission, PermissionLevel.GAMEMASTERS);
		 *///?}
	}


	@Override
	public Predicate<CommandSourceStack> hasPermission(String permission) {
		//? if >=26.4 {
		return PermissionPredicates.require(
				getPermission(permission),
				PermissionLevel.GAMEMASTERS
		);
		//?} else {
		/*return Permissions.require(permission, PermissionLevel.GAMEMASTERS);
		*///?}
	}


	@Override
	public CompletableFuture<Boolean> hasOfflinePermission(
			NameAndId  profile,
			MinecraftServer server,
			String permission
	) {
		//? if >=26.4 {
		Identifier identifier = getPermission(permission);
		if(identifier == null) {
			return CompletableFuture.completedFuture(false);
		}
		return PermissionContext
				.offlinePlayer(profile, server)
				.thenApplyAsync(
						context -> context.checkPermission(identifier, PermissionLevel.GAMEMASTERS)
				);
		//?} else {
		/*return Permissions.check(profile, permission, PermissionLevel.GAMEMASTERS, server);
		 *///?}

	}

	@Override
	public void registerPermission(String permission) {
		// NO-OP
	}

	//? if >=26.4 {
	@Nullable
	public Identifier getPermission(String permission) {
		if (permission == null || permission.isBlank()) {
			PatPatServerCommandManager.LOGGER.error("Permission is null or blank");
			return null;
		}
		permission = permission.toLowerCase(Locale.ROOT);
		Identifier result = PERMISSIONS.computeIfAbsent(permission, k -> {
			String[] perm = k.split("\\.", 2);
			if (perm.length == 1) {
				return Identifier.tryBuild("patpat", perm[0]);
			}
			return Identifier.tryBuild(perm[0], perm[1]);
		});
		if (result == null) {
			PatPatServerCommandManager.LOGGER.error("Permission \"{}\" cannot be converted to an Identifier", permission);
		}
		return result;
	}
	//?}

}

//?}
