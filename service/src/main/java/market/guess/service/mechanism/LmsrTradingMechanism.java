package market.guess.service.mechanism;

import java.math.BigDecimal;
import market.guess.api.MechanismType;

public final class LmsrTradingMechanism implements TradingMechanism {
  private final int liquidity;

  public LmsrTradingMechanism(int liquidity) {
    super();
    this.liquidity = liquidity;
  }

  @Override
  public MechanismType type() {
    return MechanismType.LMSR;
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
