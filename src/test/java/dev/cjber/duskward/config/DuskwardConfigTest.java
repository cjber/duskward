package dev.cjber.duskward.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DuskwardConfigTest {
  @Test
  void legacyConfigIsMovedWhenNewOneIsMissing(@TempDir Path dir) throws IOException {
    Files.writeString(dir.resolve("nightward.json"), "{\"baseSpawnCap\": 3}");
    DuskwardConfig.migrateLegacyFile(dir);
    Assertions.assertFalse(Files.exists(dir.resolve("nightward.json")));
    Assertions.assertEquals(
        "{\"baseSpawnCap\": 3}", Files.readString(dir.resolve("duskward.json")));
  }

  @Test
  void existingConfigIsNotOverwritten(@TempDir Path dir) throws IOException {
    Files.writeString(dir.resolve("nightward.json"), "old");
    Files.writeString(dir.resolve("duskward.json"), "new");
    DuskwardConfig.migrateLegacyFile(dir);
    Assertions.assertEquals("new", Files.readString(dir.resolve("duskward.json")));
    Assertions.assertTrue(Files.exists(dir.resolve("nightward.json")));
  }
}
