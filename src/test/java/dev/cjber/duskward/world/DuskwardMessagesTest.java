package dev.cjber.duskward.world;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DuskwardMessagesTest {
  private static final JsonObject LANG = loadLang();

  private static JsonObject loadLang() {
    String path = "/assets/duskward/lang/en_us.json";
    try (InputStream in = DuskwardMessagesTest.class.getResourceAsStream(path)) {
      Assertions.assertNotNull(in, () -> "Missing classpath resource: " + path);
      return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
          .getAsJsonObject();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static void assertMessage(Component message, String key, Object... args) {
    Assertions.assertEquals(Component.translatable(key, args), message);
    Assertions.assertTrue(LANG.has(key), () -> "Missing translation key: " + key);
    String template = LANG.get(key).getAsString();
    int placeholders = template.split("%s", -1).length - 1;
    Assertions.assertEquals(
        placeholders, args.length, () -> key + " placeholder count does not match its arguments");
  }

  @Test
  void leftMessageUsesSingularOnlyForOne() {
    assertMessage(DuskwardMessages.left(1), "message.duskward.left.single");
    assertMessage(DuskwardMessages.left(2), "message.duskward.left", 2);
  }

  @Test
  void diedMessageUsesSingularOnlyForOne() {
    assertMessage(DuskwardMessages.died(1), "message.duskward.died.single");
    assertMessage(DuskwardMessages.died(2), "message.duskward.died", 2);
  }

  @Test
  void huntMessageFormatsSavedTicksAsSeconds() {
    assertMessage(DuskwardMessages.hunt(20), "message.duskward.hunt", "1");
    assertMessage(DuskwardMessages.hunt(40), "message.duskward.hunt", "2");
    assertMessage(DuskwardMessages.hunt(30), "message.duskward.hunt", "1.5");
    assertMessage(DuskwardMessages.hunt(1), "message.duskward.hunt", "0.05");
  }

  @Test
  void blockedMessageUsesPortalBlockedKey() {
    assertMessage(DuskwardMessages.blocked(), "message.duskward.blocked");
  }

  @Test
  void idleWraithMessageUsesKey() {
    assertMessage(DuskwardMessages.idleWraith(), "message.duskward.idle_wraith");
  }

  @Test
  void noSleepMessageUsesKey() {
    assertMessage(DuskwardMessages.noSleep(), "message.duskward.no_sleep");
  }

  @Test
  void statusUsesDayNightAndOutsideKeys() {
    assertMessage(
        DuskwardMessages.status(true, false, 3, 7), "command.duskward.status.in", 3, 7, 4);
    assertMessage(
        DuskwardMessages.status(true, true, 3, 7), "command.duskward.status.in.night", 3, 7, 4);
    assertMessage(
        DuskwardMessages.status(false, false, 3, 7), "command.duskward.status.out", 3, 7, 4);
  }
}
