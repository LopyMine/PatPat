package net.lopymine.patpat.tests;

import java.nio.file.*;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.lopymine.patpat.tests.PatPatTestHarness.Agent;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

@Tag("gameTest")
@Tag("commandsGameTest")
public class PatPatCommandsTest {

	private static final String SUITE = "commands";
	private static final String CONSOLE = "console";
	private static final String PLAYER = "player";
	private static final String INFO_COMMAND = "patpat info";
	private static final String INFO_PERMISSION = "patpat.command.info";
	private static final long PERMISSION_TIMEOUT_SECONDS = 15L;
	private static final List<String> COMMANDS = List.of(
			INFO_COMMAND,
			"patpat list info",
			"patpat list set whitelist",
			"patpat list add @a",
			"patpat list remove @a",
			"patpat ratelimit info",
			"patpat ratelimit enable",
			"patpat ratelimit disable",
			"patpat ratelimit set limit 10",
			"patpat ratelimit set increment 2",
			"patpat ratelimit set interval 2sec",
			"patpat reload"
	);

	@Test
	@Timeout(value = 30, unit = TimeUnit.MINUTES)
	void commandsRespectOperatorLevel() throws Exception {
		try (PatPatTestHarness harness = createHarness()) {
			Agent server = launch(harness, false);

			assertCommands(server, CONSOLE, true);
			assertCommands(server, PLAYER, false);

			server.run("RUN_COMMAND", "op @a");
			assertCommands(server, PLAYER, true);
		}
	}

	@Test
	@Timeout(value = 30, unit = TimeUnit.MINUTES)
	void commandsRespectPermissionsMod() throws Exception {
		try (PatPatTestHarness harness = createHarness()) {
			if (!harness.hasSuiteMods(SUITE)) {
				harness.log("Skipping the permissions test, suite '%s' has no mods for this version", SUITE);
				return;
			}

			Agent server = launch(harness, true);
			String player = server.run("PLAYER_NAME", "");

			assertCommands(server, CONSOLE, true);
			assertCommands(server, PLAYER, false);

			server.run("RUN_COMMAND", "lp user %s permission set %s true".formatted(player, INFO_PERMISSION));
			awaitCommand(server, true);
			assertOnlyInfoDiffers(server, true);

			server.run("RUN_COMMAND", "op @a");
			server.run("RUN_COMMAND", "lp user %s permission set %s false".formatted(player, INFO_PERMISSION));
			awaitCommand(server, false);
			assertOnlyInfoDiffers(server, false);
			assertCommands(server, CONSOLE, true);
		}
	}

	private static PatPatTestHarness createHarness() throws Exception {
		Path projectDir = Path.of("").toAbsolutePath();
		Path root = projectDir.getParent().getParent();
		assertTrue(Files.exists(root.resolve("gradlew.bat")) || Files.exists(root.resolve("gradlew")), "Project root not found at " + root);
		return new PatPatTestHarness(root, projectDir.getFileName().toString());
	}

	private static Agent launch(PatPatTestHarness harness, boolean withSuite) throws Exception {
		harness.assertServerPortIsFree();
		harness.prepareServerDirectory();
		if (withSuite) {
			harness.installServerSuiteAssets(SUITE);
		}

		Agent server = harness.launchServer();
		harness.awaitServerAcceptingConnections();

		Agent client = harness.launchClientOne();
		client.run("PREPARE", "");
		client.run("JOIN", "%s:%d".formatted(PatPatTestHarness.SERVER_HOST, harness.getServerPort()));
		server.run("WAIT_PLAYERS", "1");
		client.run("WAIT_TICKS", "20");
		return server;
	}

	private static boolean canRun(Agent server, String source, String command) throws Exception {
		return Boolean.parseBoolean(server.run("RUN_AS", source + " " + command));
	}

	private static void awaitCommand(Agent server, boolean expected) throws Exception {
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(PERMISSION_TIMEOUT_SECONDS);
		while (canRun(server, PLAYER, INFO_COMMAND) != expected) {
			assertTrue(System.nanoTime() < deadline, "Permission %s was not applied, expected %s".formatted(INFO_PERMISSION, expected));
			Thread.sleep(250L);
		}
	}

	private static void assertCommands(Agent server, String source, boolean expected) throws Exception {
		for (String command : COMMANDS) {
			assertEquals(expected, canRun(server, source, command), "Unexpected access of %s to /%s".formatted(source, command));
		}
	}

	private static void assertOnlyInfoDiffers(Agent server, boolean info) throws Exception {
		for (String command : COMMANDS) {
			boolean expected = INFO_COMMAND.equals(command) == info;
			assertEquals(expected, canRun(server, PLAYER, command), "Unexpected access of the player to /%s".formatted(command));
		}
	}
}
