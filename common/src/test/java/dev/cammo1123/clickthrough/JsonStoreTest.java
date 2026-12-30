package dev.cammo1123.clickthrough;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class JsonStoreTest {
	private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");

	@TempDir
	Path configDir;

	private Path config;
	private Path players;

	@BeforeEach
	void createFolder() throws IOException {
		Path folder = Files.createDirectories(configDir.resolve(Constants.FOLDER_NAME));
		config = folder.resolve("config.json");
		players = folder.resolve("players.json");
	}

	@Test
	void createsDefaults() {
		assertEquals(Mode.NORMAL_WHEN_SNEAKING, ClickThroughConfig.load(configDir).modeFor(ClickType.SIGNS));
		assertTrue(Files.exists(config));
		assertFalse(Files.exists(backupOf(config)));
	}

	@ParameterizedTest
	@ValueSource(strings = {"{ \"version\": 2, \"modes\": { \"SIGNS\": \"NORMAL\" ", "", "[]", "{ \"version\": 99 }"})
	void keepsUnusableConfigAsBackup(String content) throws IOException {
		Files.writeString(config, content);

		assertEquals(Mode.NORMAL_WHEN_SNEAKING, ClickThroughConfig.load(configDir).modeFor(ClickType.SIGNS));
		assertEquals(content, Files.readString(backupOf(config)));
		assertTrue(Files.readString(config).contains("\"version\": 2"));
	}

	@Test
	void keepsUnusablePlayersAsBackup() throws IOException {
		String content = "{ \"version\": 2, \"disabled\": { \"" + PLAYER + "\": true ";
		Files.writeString(players, content);

		assertTrue(new PlayerPreferences(configDir).isEnabledFor(PLAYER));
		assertEquals(content, Files.readString(backupOf(players)));
	}

	@Test
	void leavesValidConfigUntouched() throws IOException {
		String content = "{\"version\":2,\"modes\":{\"SIGNS\":\"NORMAL\"}}";
		Files.writeString(config, content);

		assertEquals(Mode.NORMAL, ClickThroughConfig.load(configDir).modeFor(ClickType.SIGNS));
		assertEquals(content, Files.readString(config));
		assertFalse(Files.exists(backupOf(config)));
	}

	@Test
	void migratesVersion1WithoutBackup() throws IOException {
		Files.writeString(config, "{\"configVersion\":1,\"signs\":\"NORMAL\"}");
		Files.writeString(players, "{\"version\":1,\"players\":{\"" + PLAYER + "\":{\"disabled\":true}}}");

		assertEquals(Mode.NORMAL, ClickThroughConfig.load(configDir).modeFor(ClickType.SIGNS));
		assertFalse(new PlayerPreferences(configDir).isEnabledFor(PLAYER));
		assertFalse(Files.exists(backupOf(config)));
		assertFalse(Files.exists(backupOf(players)));
	}

	@Test
	void remembersPlayerPreference() {
		new PlayerPreferences(configDir).setEnabled(PLAYER, false);
		assertFalse(new PlayerPreferences(configDir).isEnabledFor(PLAYER));

		new PlayerPreferences(configDir).setEnabled(PLAYER, true);
		assertTrue(new PlayerPreferences(configDir).isEnabledFor(PLAYER));
	}

	private static Path backupOf(Path file) {
		return file.resolveSibling(file.getFileName() + ".bak");
	}
}
