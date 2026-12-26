package dev.cjber.duskward.world;

import dev.cjber.duskward.logic.Escalation;
import java.math.BigDecimal;
import net.minecraft.network.chat.Component;

/** Selects and formats the Duskward's player-facing messages. */
public final class DuskwardMessages {
  private DuskwardMessages() {}

  static Component left(int lost) {
    return lost == 1
        ? Component.translatable("message.duskward.left.single")
        : Component.translatable("message.duskward.left", lost);
  }

  static Component died(int lost) {
    return lost == 1
        ? Component.translatable("message.duskward.died.single")
        : Component.translatable("message.duskward.died", lost);
  }

  static Component hunt(int savedTicks) {
    String seconds =
        BigDecimal.valueOf(savedTicks)
            .divide(BigDecimal.valueOf(20))
            .stripTrailingZeros()
            .toPlainString();
    return Component.translatable("message.duskward.hunt", seconds);
  }

  static Component blocked() {
    return Component.translatable("message.duskward.blocked");
  }

  static Component frame(int minWidth, int maxWidth, int minHeight, int maxHeight) {
    return Component.translatable(
        "message.duskward.frame", minWidth, maxWidth, minHeight, maxHeight);
  }

  static Component idleWraith() {
    return Component.translatable("message.duskward.idle_wraith");
  }

  static Component noSleep() {
    return Component.translatable("message.duskward.no_sleep");
  }

  public static Component status(boolean inside, boolean activeNight, int nights, int best) {
    String key;
    if (inside) {
      key = activeNight ? "command.duskward.status.in.night" : "command.duskward.status.in";
    } else {
      key = "command.duskward.status.out";
    }
    return Component.translatable(key, nights, best, Escalation.nightNumber(nights));
  }
}
