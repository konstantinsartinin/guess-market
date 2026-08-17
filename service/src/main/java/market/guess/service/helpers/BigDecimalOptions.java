package market.guess.service.helpers;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record BigDecimalOptions(int scale, RoundingMode roundingMode) {
  private static final BigDecimalOptions DEFAULT = new BigDecimalOptions(2, RoundingMode.HALF_EVEN);
  public static final BigDecimal ZERO_MONEY =
      BigDecimal.ZERO.setScale(DEFAULT.scale(), DEFAULT.roundingMode());

  public static BigDecimal toMoney(BigDecimal value) {
    return value.setScale(DEFAULT.scale(), DEFAULT.roundingMode());
  }

  public static BigDecimal toMoney(int value) {
    return BigDecimal.valueOf(value).setScale(DEFAULT.scale(), DEFAULT.roundingMode());
  }

  public static BigDecimal toMoney(double value) {
    return BigDecimal.valueOf(value).setScale(DEFAULT.scale(), DEFAULT.roundingMode());
  }
}
