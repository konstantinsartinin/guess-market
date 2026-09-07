package market.guess.service.mechanism;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import market.guess.model.event.MechanismType;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.Trade;
import market.guess.service.helpers.BigDecimalOptions;

public final class LmsrTradingMechanism implements TradingMechanism {
  private final int liquidity;
  private final int[] q;

  public LmsrTradingMechanism(int liquidity, int optionCount) {
    this.q = new int[optionCount];
    this.liquidity = liquidity;
  }

  public LmsrTradingMechanism(int liquidity, int[] q, Clock clock) {
    super();
    this.liquidity = liquidity;
    this.q = q;
  }

  public int getLiquidity() {
    return liquidity;
  }

  public int[] getQuantities() {
    return q;
  }

  @Override
  public MechanismType getType() {
    return MechanismType.LMSR;
  }

  @Override
  public List<Trade> buy(Event event, Market market, Instant at, long quantity) {
    var optionIndex = event.getMarkets().indexOf(market);
    var before = cost(q);

    var after = q.clone();
    after[optionIndex] += quantity;
    var delta = cost(after) - before;

    q[optionIndex] += quantity;

    return List.of(
        new Trade(
            0,
            at,
            null,
            market.getKey(),
            market.getName(),
            quantity,
            BigDecimalOptions.toMoney(delta),
            null));
  }

  @Override
  public List<Trade> placeOrder(
      Event event,
      Market market,
      String user,
      String side,
      Instant at,
      long quantity,
      BigDecimal price) {
    if ("SELL".equalsIgnoreCase(side)) {
      return sell(event, market, user, at, quantity);
    }
    return buy(event, market, at, quantity);
  }

  public List<Trade> sell(Event event, Market market, String user, Instant at, long quantity) {
    var optionIndex = event.getMarkets().indexOf(market);
    var before = cost(q);

    var after = q.clone();
    after[optionIndex] -= quantity;
    var delta = before - cost(after);

    q[optionIndex] -= quantity;

    return List.of(
        new Trade(
            0,
            at,
            event.getMarketMaker(),
            market.getKey(),
            market.getName(),
            quantity,
            BigDecimalOptions.toMoney(delta),
            BigDecimal.ZERO,
            user));
  }

  @Override
  public BigDecimal maxLoss() {
    return BigDecimalOptions.toMoney(cost(new int[q.length]));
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

  @Override
  public boolean cancel() {
    return false;
  }
}
