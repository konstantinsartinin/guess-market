package market.guess.service.mechanism;

import java.math.BigDecimal;
import market.guess.api.MechanismType;

public final class OrderBookTradingMechanism implements TradingMechanism {
  private final boolean allowMint;
  private final int initial;
  private final int d;

  public OrderBookTradingMechanism(boolean allowMint, int initial, int d) {
    super();
    this.allowMint = allowMint;
    this.initial = initial;
    this.d = d;
  }

  @Override
  public MechanismType type() {
    return MechanismType.ORDER_BOOK;
  }

  @Override
  public BigDecimal openingCost(int optionCount) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'openingCost'");
  }

  @Override
  public BigDecimal costOfBuying(long[] q, int optionIndex, long quantity) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'costOfBuying'");
  }

  @Override
  public double[] prices(long[] q) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'prices'");
  }
}
