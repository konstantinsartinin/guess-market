package market.guess.service.helpers;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class InstantOptions {
  private static final DateTimeFormatter HUMAN =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

  private InstantOptions() {}

  public static String humanize(Instant instant) {
    return HUMAN.format(instant);
  }
}
