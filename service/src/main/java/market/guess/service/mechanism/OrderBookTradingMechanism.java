package market.guess.service.mechanism;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import market.guess.model.event.MechanismType;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.Trade;
import market.guess.service.helpers.BigDecimalOptions;

public final class OrderBookTradingMechanism implements TradingMechanism {
  public enum Side {
    BUY,
    SELL
  }

  private static final class RestingOrder {
    private final BigDecimal price;
    private long quantity;

    private RestingOrder(BigDecimal price, long quantity) {
      this.price = price;
      this.quantity = quantity;
    }
  }

  private final boolean allowMint;
  private final int initial;
  private final int d;
  private final List<List<RestingOrder>>
      asks; // per option, ascending price (best = lowest, index 0)
  private final List<List<RestingOrder>>
      bids; // per option, descending price (best = highest, index 0)
  private final BigDecimal[] lastTradePrice;

  public OrderBookTradingMechanism(boolean allowMint, int initial, int d, int optionCount) {
    this.allowMint = allowMint;
    this.initial = initial;
    this.d = d;
    this.asks = newBooks(optionCount);
    this.bids = newBooks(optionCount);
    this.lastTradePrice = new BigDecimal[optionCount];
  }

  private static List<List<RestingOrder>> newBooks(int optionCount) {
    var books = new ArrayList<List<RestingOrder>>(optionCount);
    for (var i = 0; i < optionCount; i++) books.add(new ArrayList<>());
    return books;
  }

  @Override
  public MechanismType getType() {
    return MechanismType.ORDER_BOOK;
  }

  @Override
  public List<Trade> buy(Event event, Market market, Instant at, long quantity) {
    var optionIndex = event.getMarkets().indexOf(market);
    return List.of(match(optionIndex, Side.BUY, at, quantity, null, false));
  }

  /** Priced limit order — not on the shared interface, no engine call site yet. */
  public Trade placeOrder(int optionIndex, Side side, Instant at, long quantity, BigDecimal price) {
    if (price.signum() < 0 || price.compareTo(BigDecimal.valueOf(d)) > 0) {
      throw new IllegalArgumentException("Price must be between 0 and " + d);
    }
    return match(optionIndex, side, at, quantity, price, true);
  }

  @Override
  public BigDecimal[] prices() {
    var result = new BigDecimal[asks.size()];
    for (var i = 0; i < result.length; i++) result[i] = priceFor(i);
    return result;
  }

  private BigDecimal priceFor(int optionIndex) {
    var bestBid = bestPrice(bids.get(optionIndex));
    var bestAsk = bestPrice(asks.get(optionIndex));

    if (bestBid != null && bestAsk != null) {
      return BigDecimalOptions.toMoney(
          bestBid.add(bestAsk).divide(BigDecimal.valueOf(2), 10, RoundingMode.HALF_EVEN));
    }
    if (bestBid != null) return BigDecimalOptions.toMoney(bestBid);
    if (bestAsk != null) return BigDecimalOptions.toMoney(bestAsk);
    if (lastTradePrice[optionIndex] != null) return lastTradePrice[optionIndex];

    // No information yet: neutral 50/50 prior, same as LMSR's day-one price.
    return BigDecimalOptions.toMoney(d / 2.0);
  }

  private static BigDecimal bestPrice(List<RestingOrder> book) {
    return book.isEmpty() ? null : book.get(0).price;
  }

  private Trade match(
      int optionIndex,
      Side side,
      Instant at,
      long quantity,
      BigDecimal limitPrice,
      boolean restRemainder) {
    var opposing = side == Side.BUY ? asks.get(optionIndex) : bids.get(optionIndex);

    var filled = 0;
    var proceeds = BigDecimal.ZERO;
    while (filled < quantity
        && !opposing.isEmpty()
        && crosses(side, opposing.get(0).price, limitPrice)) {
      var top = opposing.get(0);
      var take = Math.min(quantity - filled, top.quantity);

      filled += take;
      proceeds = proceeds.add(top.price.multiply(BigDecimal.valueOf(take)));
      top.quantity -= take;
      if (top.quantity == 0) opposing.remove(0);
    }

    if (filled > 0) {
      lastTradePrice[optionIndex] =
          BigDecimalOptions.toMoney(
              proceeds.divide(BigDecimal.valueOf(filled), 10, RoundingMode.HALF_EVEN));
    }
    if (restRemainder && filled < quantity) {
      var restingBook = side == Side.BUY ? bids.get(optionIndex) : asks.get(optionIndex);
      restingBook.add(
          insertionIndex(restingBook, side, limitPrice),
          new RestingOrder(limitPrice, quantity - filled));
    }

    return new Trade(
        filled, at, null, null, null, filled, BigDecimalOptions.toMoney(proceeds), proceeds);
  }

  private static boolean crosses(Side side, BigDecimal restingPrice, BigDecimal limitPrice) {
    if (limitPrice == null) return true; // market order: any price crosses
    return side == Side.BUY
        ? restingPrice.compareTo(limitPrice) <= 0
        : restingPrice.compareTo(limitPrice) >= 0;
  }

  private static int insertionIndex(List<RestingOrder> book, Side side, BigDecimal price) {
    var i = 0;
    while (i < book.size() && betterOrEqual(side, book.get(i).price, price)) i++;
    return i;
  }

  private static boolean betterOrEqual(Side side, BigDecimal existing, BigDecimal incoming) {
    return side == Side.BUY
        ? existing.compareTo(incoming)
            >= 0 // bids: descending, ties keep earlier order first (FIFO)
        : existing.compareTo(incoming)
            <= 0; // asks: ascending, ties keep earlier order first (FIFO)
  }
}
