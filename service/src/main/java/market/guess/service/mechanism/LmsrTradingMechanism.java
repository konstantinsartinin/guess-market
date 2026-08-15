package market.guess.service.mechanism;

import java.math.BigDecimal;
import java.util.Arrays;
import market.guess.api.MechanismType;
import market.guess.service.domain.BigDecimalOptions;

public final class LmsrTradingMechanism implements TradingMechanism {
  private final int liquidity;
  private final int[] q;

  public LmsrTradingMechanism(int liquidity, int optionCount) {
    this.liquidity = liquidity;
    this.q = new int[optionCount];
  }

  @Override
  public MechanismType getType() {
    return MechanismType.LMSR;
  }

  @Override
  public BigDecimal openingCost() {
    return BigDecimalOptions.toMoney(cost(new int[q.length]));
  }

  @Override
  public TradeExecution buy(int optionIndex, int quantity) {
    var before = cost(q);

    var after = q.clone();
    after[optionIndex] += quantity;
    var delta = cost(after) - before;

    q[optionIndex] += quantity;

    return new TradeExecution(quantity, BigDecimalOptions.toMoney(delta));
  }

  @Override
  public BigDecimal[] prices() {
    var max = Arrays.stream(q).mapToDouble(qi -> (double) qi / liquidity).max().orElse(0);

    var exp = new double[q.length];
    var sumExp = 0.0;
    for (var i = 0; i < q.length; i++) {
      exp[i] = Math.exp((double) q[i] / liquidity - max);
      sumExp += exp[i];
    }

    var result = new BigDecimal[q.length];
    for (var i = 0; i < q.length; i++) {
      result[i] = BigDecimalOptions.toMoney(exp[i] / sumExp);
    }
    return result;
  }

  private double cost(int[] qs) {
    var max = Arrays.stream(qs).mapToDouble(qi -> (double) qi / liquidity).max().orElse(0);

    var sumExp = 0.0;
    for (var qi : qs) {
      sumExp += Math.exp((double) qi / liquidity - max);
    }
    return liquidity * (max + Math.log(sumExp));
  }
}
