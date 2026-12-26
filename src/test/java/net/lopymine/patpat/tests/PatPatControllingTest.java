package net.lopymine.patpat.tests;

import java.nio.file.*;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import net.lopymine.patpat.tests.PatPatTestHarness.Agent;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("gameTest")
@Tag("controllingGameTest")
public class PatPatControllingTest {

	private static final String SUITE = "controlling";
	private static final String COMBINATION = "CAPS_LOCK+T";
	private static final String EXPECTED_COMBINATION = "key.keyboard.caps.lock+key.keyboard.t";
	private static final String SINGLE_KEY = "LEFT_ALT";
	private static final String EXPECTED_SINGLE_KEY = "key.keyboard.left.alt+none";
	private static final Map<String, String> FABRIC_LOADERS = Map.of("26.4", "0.20.1");

	@Test
	@Timeout(value = 30, unit = TimeUnit.MINUTES)
	void keybindingIsReboundByRealInput() throws Exception {
		Path projectDir = Path.of("").toAbsolutePath();
		Path root = projectDir.getParent().getParent();
		String project = projectDir.getFileName().toString();

		assertTrue(Files.exists(root.resolve("gradlew.bat")) || Files.exists(root.resolve("gradlew")), "Project root not found at " + root);

		try (PatPatTestHarness harness = new PatPatTestHarness(root, project)) {
			if (!harness.hasSuiteMods(SUITE)) {
				harness.log("Skipping the shaders test, suite '%s' has no mods for this version", SUITE);
				return;
			}

			harness.prepareSingleplayerDirectory();
			harness.installSuiteAssets(SUITE);

			String fabricLoader = FABRIC_LOADERS.getOrDefault(harness.getVersion(), "");
			Agent client = fabricLoader.isEmpty() ? harness.launchClientOne() : harness.launchClientOne("-Pbuild.fabric_loader=" + fabricLoader);

			client.run("PREPARE", "");
			client.run("OPEN_KEY_BINDS", "");
			client.run("SCROLL_TO_KEYBINDING", "");
			client.run("CLICK_KEYBINDING", "");
			client.run("WAIT_TICKS", "10");

			Path binding = harness.collectScreenshot(client.run("SCREENSHOT", "keybinding_1"), "keybinding_1");

			client.run("PRESS_KEYS", COMBINATION);
			client.run("WAIT_TICKS", "10");

			Path bound = harness.collectScreenshot(client.run("SCREENSHOT", "keybinding_2"), "keybinding_2");

			assertEquals(EXPECTED_COMBINATION, client.run("KEYBINDING", ""), "The PatPat keybinding was not rebound to " + COMBINATION);
			assertTrue(Files.size(binding) > 0L, "Binding screenshot is empty: " + binding);
			assertTrue(Files.size(bound) > 0L, "Bound screenshot is empty: " + bound);

			client.run("CLICK_KEYBINDING", "");
			client.run("WAIT_TICKS", "10");
			client.run("PRESS_KEYS", SINGLE_KEY);
			client.run("WAIT_TICKS", "10");

			assertEquals(EXPECTED_SINGLE_KEY, client.run("KEYBINDING", ""), "The PatPat keybinding was not rebound to " + SINGLE_KEY);
		}
	}
}
