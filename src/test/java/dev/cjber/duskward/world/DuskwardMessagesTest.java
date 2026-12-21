package dev.cjber.duskward.world;

import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DuskwardMessagesTest {
  @Test
  void leftMessageUsesSingularOnlyForOne() {
    Assertions.assertEquals(
        Component.translatable("message.duskward.left.single"), DuskwardMessages.left(1));
    Assertions.assertEquals(
        Component.translatable("message.duskward.left", 2), DuskwardMessages.left(2));
  }

  @Test
  void huntMessageFormatsSavedTicksAsSeconds() {
    Assertions.assertEquals(
        Component.translatable("message.duskward.hunt", "1"), DuskwardMessages.hunt(20));
    Assertions.assertEquals(
        Component.translatable("message.duskward.hunt", "2"), DuskwardMessages.hunt(40));
    Assertions.assertEquals(
        Component.translatable("message.duskward.hunt", "1.5"), DuskwardMessages.hunt(30));
    Assertions.assertEquals(
        Component.translatable("message.duskward.hunt", "0.05"), DuskwardMessages.hunt(1));
  }

  @Test
  void blockedMessageUsesPortalBlockedKey() {
    Assertions.assertEquals(
        Component.translatable("message.duskward.blocked"), DuskwardMessages.blocked());
  }

  @Test
  void statusUsesDayNightAndOutsideKeys() {
    Assertions.assertEquals(
        Component.translatable("command.duskward.status.in", 3, 7, 4),
        DuskwardMessages.status(true, false, 3, 7));
    Assertions.assertEquals(
        Component.translatable("command.duskward.status.in.night", 3, 7, 4),
        DuskwardMessages.status(true, true, 3, 7));
    Assertions.assertEquals(
        Component.translatable("command.duskward.status.out", 3, 7, 4),
        DuskwardMessages.status(false, false, 3, 7));
  }
}
