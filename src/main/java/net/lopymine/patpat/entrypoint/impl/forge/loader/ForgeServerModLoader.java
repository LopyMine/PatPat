package net.lopymine.patpat.entrypoint.impl.forge.loader;

//? if forge {

/*import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import lombok.Getter;
import net.lopymine.patpat.PatPat;
import net.lopymine.patpat.entrypoint.loader.client.IClientModLoader.ClientPacketRegister.PatPatClientPacketHandler;
import net.lopymine.patpat.entrypoint.loader.server.IServerModLoader;
import net.lopymine.patpat.packet.*;
import net.lopymine.patpat.server.command.PatPatServerCommandManager;
import net.lopymine.patpat.utils.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.*;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.permission.PermissionAPI;
//? if >=1.18 {
import net.minecraftforge.server.permission.events.PermissionGatherEvent.Nodes;
import net.minecraftforge.server.permission.nodes.*;
//?} else {
/^import net.minecraftforge.server.permission.DefaultPermissionLevel;
^///?}
import org.jetbrains.annotations.Nullable;

@Getter
public class ForgeServerModLoader implements IServerModLoader {

	//? if >=1.18 {
	private final Map<String, PermissionNode<Boolean>> permissionNodes = new HashMap<>();
	private final List<PermissionNode<?>> registrationNodes = new ArrayList<>();
	//?} else {
	/^private final Set<String> permissionNodes = new HashSet<>();
	^///?}

	@Nullable
	private ForgePackerHandler packerHandler;
	@Nullable
	private ForgeServerModLoader.ForgeLazyClientPacketHandler forgeLazyClientPacketHandler;

	@Override
	public void registerServerCommands(Consumer<CommandDispatcher<CommandSourceStack>> consumer) {
		MinecraftForge.EVENT_BUS.<RegisterCommandsEvent>addListener((event) -> {
			consumer.accept(event.getDispatcher());
		});
		//? if >=1.18 {
		MinecraftForge.EVENT_BUS.<Nodes>addListener((nodes) -> {
			nodes.addNodes(this.registrationNodes);
		});
		//?}
	}

	@Override
	public void registerServerPlayerLogListener(ServerPlayerLogListener consumer) {
		//? if >=1.19 {
		MinecraftForge.EVENT_BUS.<PlayerEvent.PlayerLoggedOutEvent>addListener((event) -> consumer.onLog(false, event.getEntity()));
		MinecraftForge.EVENT_BUS.<PlayerEvent.PlayerLoggedInEvent>addListener((event) -> consumer.onLog(true, event.getEntity()));
		//?} else {
		/^MinecraftForge.EVENT_BUS.<PlayerEvent.PlayerLoggedOutEvent>addListener((event) -> consumer.onLog(false, event.getPlayer()));
		MinecraftForge.EVENT_BUS.<PlayerEvent.PlayerLoggedInEvent>addListener((event) -> consumer.onLog(true, event.getPlayer()));
		^///?}
	}

	@Override
	public void registerOnServerStart(Runnable runnable) {
		MinecraftForge.EVENT_BUS.<ServerStartedEvent>addListener((event) -> runnable.run());
	}

	@Override
	public void registerOnServerStop(Runnable runnable) {
		MinecraftForge.EVENT_BUS.<ServerStoppingEvent>addListener((event) -> runnable.run());
	}

	@Override
	public void registerServerPackets(Consumer<ServerPacketRegister> consumer) {
		if (this.packerHandler == null) {
			this.packerHandler = new ForgePackerHandler("1", "patpat_packets_channel");
		}
		if (this.forgeLazyClientPacketHandler == null) {
			this.forgeLazyClientPacketHandler = new ForgeLazyClientPacketHandler();
		}

		SimpleChannel channel = this.packerHandler.packetsChannel;
		ServerPacketRegister register = new ServerPacketRegister() {
			@Override
			public <P extends BasePatPatPacket<P>> void register(PatPatPacketType<P> type, PacketRegistrationSide registrationSide, PatPatServerPacketHandler<P> handler) {
				BiConsumer<P, Supplier<NetworkEvent.Context>> handle = (p, context) -> {
					context.get().enqueueWork(() -> {
						if (p instanceof PingPatPacket<?, ?> pingPacket) {
							pingPacket.setPacketReply((packet) -> {
								channel.reply(packet, context.get());
							});
						}

						if (registrationSide == PacketRegistrationSide.S2C || registrationSide == PacketRegistrationSide.BOTH) {
							Map<Identifier, PatPatClientPacketHandler<?>> lazyListeners = ForgeServerModLoader.this.forgeLazyClientPacketHandler.lazyListeners;
							@SuppressWarnings("unchecked")
							PatPatClientPacketHandler<P> packetHandler = (PatPatClientPacketHandler<P>) lazyListeners.get(p.getPatPatType().getId());
							if (packetHandler != null) {
								packetHandler.handle(p);
							}
						}
						if (registrationSide == PacketRegistrationSide.C2S || registrationSide == PacketRegistrationSide.BOTH) {
							ServerPlayer sender = context.get().getSender();
							if (sender != null) {
								handler.handle(sender, p);
							}
						}
					});
					context.get().setPacketHandled(true);
				};

				channel.registerMessage(ForgeServerModLoader.this.packerHandler.latestPacketId.getAndIncrement(), type.getClazz(), BasePatPatPacket::write, type.getFactory(), handle);
			}
		};

		consumer.accept(register);
	}

	@Override
	public void sendPacketToPlayer(ServerPlayer player, BasePatPatPacket<?> packet) {
		if (this.packerHandler == null) {
			return;
		}

		if (packet instanceof PongPatPacket<?> pingPong && pingPong.canPong()) {
			pingPong.pong(packet);
		} else {
			this.packerHandler.getPacketsChannel().send(PacketDistributor.PLAYER.with(() -> player), packet);
		}
	}

	@Override
	public void registerPermission(String permission) {
		if (permission == null || permission.isBlank()) {
			PatPatServerCommandManager.LOGGER.error("Permission is null or blank");
			return;
		}
		String permissionId = getPermissionId(permission);
		//? if >=1.18 {
		if (this.permissionNodes.get(permissionId) != null) {
			return;
		}

		String[] parts = permissionId.split("\\.", 2);
		PermissionNode<Boolean> node = new PermissionNode<>(
				parts[0],
				parts[1],
				PermissionTypes.BOOLEAN,
				(serverPlayer, uuid, something) ->
						serverPlayer != null && serverPlayer.hasPermissions(2)
		);

		this.permissionNodes.put(permissionId, node);
		this.registrationNodes.add(node);
		//?} else {
		/^if (!this.permissionNodes.add(permissionId)) {
			return;
		}

		PermissionAPI.registerNode(permissionId, DefaultPermissionLevel.OP, permissionId);
		^///?}
	}

	@Override
	public boolean hasPermission(ServerPlayer player, String permission) {
		if (player == null) {
			return false;
		}
		if (!this.isPermissionRegistered(permission)) {
			return player.hasPermissions(2);
		}
		//? if >=1.18 {
		return PermissionAPI.getPermission(player, this.permissionNodes.get(getPermissionId(permission)));
		//?} else {
		/^return PermissionAPI.hasPermission(player, getPermissionId(permission));
		^///?}
	}

	@Override
	public boolean isPermissionRegistered(String permission) {
		//? if >=1.18 {
		return this.permissionNodes.containsKey(getPermissionId(permission));
		//?} else {
		/^return this.permissionNodes.contains(getPermissionId(permission));
		^///?}
	}

	private static String getPermissionId(String permission) {
		String id = permission.toLowerCase(Locale.ROOT);
		return id.contains(".") ? id : "%s.%s".formatted(PatPat.MOD_ID, id);
	}

	@Override
	public CompletableFuture<Boolean> hasOfflinePermission(
			GameProfile profile,
			MinecraftServer server,
			String permission
	) {
		UUID uuid = profile.getId();
		return CompletableFuture.supplyAsync(() -> {
			//? if >=1.18 {
			PermissionNode<Boolean> node = this.permissionNodes.get(getPermissionId(permission));
			if (node == null) {
				return false;
			}
			return PermissionAPI.getOfflinePermission(uuid, node);
			//?} else {
			/^if (!this.permissionNodes.contains(getPermissionId(permission))) {
				return false;
			}
			return PermissionAPI.hasPermission(profile, getPermissionId(permission), null);
			^///?}
		});
	}

	@Getter
	public static class ForgeLazyClientPacketHandler {

		private final Map<Identifier, PatPatClientPacketHandler<?>> lazyListeners = new HashMap<>();

	}

	@Getter
	public static class ForgePackerHandler {

		private final String packetVersion;
		private final SimpleChannel packetsChannel;
		private final AtomicInteger latestPacketId = new AtomicInteger(0);

		public ForgePackerHandler(String packetVersion, String channelName) {
			this.packetVersion  = packetVersion;
			this.packetsChannel = NetworkRegistry.newSimpleChannel(
					RLUtils.modId(channelName),
					() -> packetVersion,
					NetworkRegistry.acceptMissingOr(packetVersion),
					NetworkRegistry.acceptMissingOr(packetVersion)
			);
		}
	}
}
*///?}
