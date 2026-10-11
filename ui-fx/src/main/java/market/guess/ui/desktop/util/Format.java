package market.guess.ui.desktop.util;

import java.math.BigDecimal;

/** Pure formatting helpers for monetary amounts and probabilities. */
public final class Format {
  private Format() {}

  public static String money(BigDecimal n) {
    if (n == null) return "$0.00";
    return (n.signum() < 0 ? "-$" : "$") + String.format("%.2f", n.abs());
  }

  public static String money(double n) {
    return money(BigDecimal.valueOf(n));
  }

  public static String prob(double n) {
    return String.format("%.2f", n);
  }
}
