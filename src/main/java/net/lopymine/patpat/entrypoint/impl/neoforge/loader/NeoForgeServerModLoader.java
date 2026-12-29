package net.lopymine.patpat.entrypoint.impl.neoforge.loader;

//? if neoforge {
/*import com.mojang.brigadier.CommandDispatcher;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Predicate;
import lombok.Getter;
import net.lopymine.patpat.PatPat;
import net.lopymine.patpat.entrypoint.impl.neoforge.NeoForgeCommonEntrypoint;
import net.lopymine.patpat.entrypoint.loader.client.IClientModLoader.ClientPacketRegister.PatPatClientPacketHandler;
import net.lopymine.patpat.entrypoint.loader.server.IServerModLoader;
import net.lopymine.patpat.packet.*;
import net.lopymine.patpat.server.command.PatPatServerCommandManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.nodes.*;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent.Nodes;

//? if >=26.4 {
import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.MapCodec;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.neoforged.neoforge.server.permission.handler.DefaultPermissionHandler;
//?}

//? if >=1.21.10 {
import net.minecraft.server.permissions.*;
import net.minecraft.server.permissions.Permission.HasCommandLevel;
//?}

//? if >=1.21.9 {
import net.minecraft.server.players.NameAndId;
//?} else {
/^import com.mojang.authlib.GameProfile;
^///?}

@Getter
public class NeoForgeServerModLoader implements IServerModLoader {

	private final Map<String, PermissionNode<Boolean>> permissionNodes = new HashMap<>();
	private final List<PermissionNode<?>> registrationNodes = new ArrayList<>();

	private final Map<Identifier, PatPatClientPacketHandler<?>> clientHandlers = new HashMap<>();

	@Override
	public void registerServerCommands(Consumer<CommandDispatcher<CommandSourceStack>> consumer) {
		NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, (event) -> consumer.accept(event.getDispatcher()));
		NeoForge.EVENT_BUS.addListener(Nodes.class, (nodes) -> nodes.addNodes(this.registrationNodes));
	}

	@Override
	public void registerServerPlayerLogListener(ServerPlayerLogListener consumer) {
		NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> consumer.onLog(false, event.getEntity()));
		NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> consumer.onLog(true, event.getEntity()));
	}

	@Override
	public void registerOnServerStart(Runnable runnable) {
		NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, (s) -> runnable.run());
	}

	@Override
	public void registerOnServerStop(Runnable runnable) {
		NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, (s) -> runnable.run());
	}

	//? if <=1.21.4 {
	/^@SuppressWarnings("unchecked")
	 ^///?}
	@Override
	public void registerServerPackets(Consumer<ServerPacketRegister> consumer) {
		NeoForgeCommonEntrypoint.getEventBus().addListener(RegisterPayloadHandlersEvent.class, (e) -> {
			PayloadRegistrar registrar = e.registrar("1").optional();

			ServerPacketRegister register = new ServerPacketRegister() {
				@Override
				public <P extends BasePatPatPacket<P>> void register(PatPatPacketType<P> type, PacketRegistrationSide registrationSide, PatPatServerPacketHandler<P> handler) {
					IPayloadHandler<P> payloadHandler = (packet, context) -> {
						Player player = context.player();
						if (!(player instanceof ServerPlayer serverPlayer)) {
							return;
						}
						handler.handle(serverPlayer, packet);
					};

					//? if <=1.21.4 {
					/^IPayloadHandler<P> clientPayloadHandler = (packet, context) -> {
						PatPatClientPacketHandler<P> clientHandler = (PatPatClientPacketHandler<P>) NeoForgeServerModLoader.this.clientHandlers.get(packet.getPatPatType().getId());
						if (clientHandler == null) {
							return;
						}

						clientHandler.handle(packet);
					};
					^///?}

					switch (registrationSide) {
						case C2S -> registrar.playToServer(type.getPacketId(), type.getCodec(), payloadHandler);
						case S2C -> registrar.playToClient(type.getPacketId(), type.getCodec()
								//? if <=1.21.4 {
								/^, clientPayloadHandler
								 ^///?}
						);
						case BOTH -> {
							registrar.playToServer(type.getPacketId(), type.getCodec(), payloadHandler);
							registrar.playToClient(type.getPacketId(), type.getCodec(), payloadHandler);
						}
					}
				}
			};
			consumer.accept(register);
		});
	}

	@Override
	public void sendPacketToPlayer(ServerPlayer player, BasePatPatPacket<?> packet) {
		if (!player.connection.hasChannel(packet.getPatPatType().getId())) {
			return;
		}
		if (packet instanceof PongPatPacket<?> pingPong && pingPong.canPong()) {
			pingPong.pong(packet);
		} else {
			PacketDistributor.sendToPlayer(player, packet);
		}
	}

	@Override
	public void registerPermission(String permission) {
		if (permission == null || permission.isBlank()) {
			PatPatServerCommandManager.LOGGER.error("Permission is null or blank");
			return;
		}
		String permissionId = getPermissionId(permission);
		if (this.permissionNodes.get(permissionId) != null) {
			return;
		}

		String[] parts = permissionId.split("\\.", 2);
		PermissionNode<Boolean> node = new PermissionNode<>(
				parts[0],
				parts[1],
				PermissionTypes.BOOLEAN,
				(serverPlayer, uuid, something) -> serverPlayer != null && isOperator(serverPlayer)
		);

		this.permissionNodes.put(permissionId, node);
		this.registrationNodes.add(node);
	}

	@Override
	public boolean hasPermission(ServerPlayer player, String permission) {
		if (player == null) {
			return false;
		}
		PermissionNode<Boolean> node = this.permissionNodes.get(getPermissionId(permission));
		if (node == null) {
			return isOperator(player);
		}
		return PermissionAPI.getPermission(player, node);
	}

	private static String getPermissionId(String permission) {
		String id = permission.toLowerCase(Locale.ROOT);
		return id.contains(".") ? id : "%s.%s".formatted(PatPat.MOD_ID, id);
	}

	private static boolean isOperator(ServerPlayer player) {
		//? if >=1.21.10 {
		return player.permissions().hasPermission(new HasCommandLevel(PermissionLevel.GAMEMASTERS));
		//?} else {
		/^return player.hasPermissions(PermissionLevel.GAMEMASTERS);
		^///?}
	}

	@Override
	public boolean isPermissionRegistered(String permission) {
		return this.permissionNodes.containsKey(getPermissionId(permission));
	}

	@Override
	public Predicate<CommandSourceStack> hasPermission(String permission) {
		//? if >=26.4 {
		return Commands.hasPermission(new CommandPermissionCheck());
		//?} else {
        /^return context -> {
            ServerPlayer player = context.getPlayer();
            return player != null
                    ? this.hasPermission(player, permission)
                    : context.permissions().hasPermission(new HasCommandLevel(PermissionLevel.GAMEMASTERS));
        };
        ^///?}
	}

	//? if >=26.4 {
	@Override
	public Command<CommandSourceStack> withPermission(String permission, Command<CommandSourceStack> command) {
		return context -> {
			ServerPlayer player = context.getSource().getPlayer();
			if (player != null && !this.hasPermission(player, permission)) {
				throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
			}
			return command.run(context);
		};
	}

	private record CommandPermissionCheck() implements PermissionCheck {

		@Override
		public boolean check(PermissionSet permissions) {
			return CommandPermissionLevels.LEVEL_GAMEMASTERS.check(permissions)
					|| !DefaultPermissionHandler.IDENTIFIER.equals(PermissionAPI.getActivePermissionHandler());
		}

		@Override
		public MapCodec<CommandPermissionCheck> codec() {
			return MapCodec.unit(this);
		}

	}
	//?}

	@Override
	public CompletableFuture<Boolean> hasOfflinePermission(
			/^? if >=1.21.9 {^/ NameAndId /^?} else {^/ /^GameProfile ^//^?}^/ profile,
			MinecraftServer server,
			String permission
	) {
		return CompletableFuture.supplyAsync(() -> {
			PermissionNode<Boolean> node = this.permissionNodes.get(getPermissionId(permission));
			if (node == null) {
				return false;
			}
			return PermissionAPI.getOfflinePermission(
					/^? if >=1.21.9 {^/ profile.id() /^?} else {^/ /^profile.getId() ^//^?}^/,
					node
			);
		});
	}

}
*///?}
