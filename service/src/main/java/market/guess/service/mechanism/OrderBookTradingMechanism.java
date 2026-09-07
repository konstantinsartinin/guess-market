package market.guess.service.mechanism;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import market.guess.model.event.MechanismType;
import market.guess.model.market.BookOrderDTO;
import market.guess.model.market.OrderBookDTO;
import market.guess.service.domain.Event;
import market.guess.service.domain.Market;
import market.guess.service.domain.Trade;
import market.guess.service.helpers.BigDecimalOptions;

public final class OrderBookTradingMechanism implements TradingMechanism {
  public enum Side {
    BUY,
    SELL
  }

  public static final class RestingOrder {
    private final String user;
    private final BigDecimal price;
    private long quantity;
    private final Side side;

    public RestingOrder(String user, BigDecimal price, long quantity, Side side) {
      this.user = user != null ? user : "Unknown";
      this.price = price;
      this.quantity = quantity;
      this.side = side;
    }

    public String getUser() {
      return user;
    }

    public BigDecimal getPrice() {
      return price;
    }

    public long getQuantity() {
      return quantity;
    }

    public Side getSide() {
      return side;
    }
  }

  private final boolean allowMint;
  private final int initial;
  private final int d;
  private final List<List<RestingOrder>> asks; // per option, ascending price (best = lowest, index 0)
  private final List<List<RestingOrder>> bids; // per option, descending price (best = highest, index 0)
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
    return placeOrder(event, market, null, "BUY", at, quantity, null);
  }

  @Override
  public synchronized List<Trade> placeOrder(
      Event event,
      Market market,
      String user,
      String side,
      Instant at,
      long quantity,
      BigDecimal price) {
    var optionIndex = event != null && event.getMarkets() != null ? event.getMarkets().indexOf(market) : 0;
    if (optionIndex < 0) {
      optionIndex = 0;
    }
    Side s = "SELL".equalsIgnoreCase(side) ? Side.SELL : Side.BUY;
    if (quantity <= 0) {
      throw new IllegalArgumentException("Quantity must be positive");
    }
    if (price == null) {
      price = priceFor(optionIndex);
    }
    var error = priceError(price);
    if (error != null) {
      throw new IllegalArgumentException(error);
    }
    return match(optionIndex, s, user, at, quantity, price, event, market);
  }

  /** A share pays out at most d, so a price of 0 or d (or beyond) is never a real trade. */
  public String priceError(BigDecimal price) {
    if (price == null || (price.signum() > 0 && price.compareTo(BigDecimal.valueOf(d)) < 0)) {
      return null;
    }
    var max = BigDecimal.valueOf(d).subtract(new BigDecimal("0.01"));
    return "Price must be between $0.01 and $" + BigDecimalOptions.toMoney(max).toPlainString() + ".";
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

    // Neutral 50/50 prior
    return BigDecimalOptions.toMoney(d / 2.0);
  }

  private static BigDecimal bestPrice(List<RestingOrder> book) {
    return book.isEmpty() ? null : book.get(0).price;
  }

  public synchronized BigDecimal getLastTradePrice(int optionIndex) {
    return lastTradePrice[optionIndex];
  }

  /** Shares this user already promised in resting asks on one option. */
  public synchronized long restingAskQuantity(String user, int optionIndex) {
    return asks.get(optionIndex).stream()
        .filter(o -> o.user.equalsIgnoreCase(user))
        .mapToLong(o -> o.quantity)
        .sum();
  }

  /** Cash this user already promised in resting bids on every option, before commission. */
  public synchronized BigDecimal restingBidValue(String user) {
    return bids.stream()
        .flatMap(List::stream)
        .filter(o -> o.user.equalsIgnoreCase(user))
        .map(o -> o.price.multiply(BigDecimal.valueOf(o.quantity)))
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  private List<Trade> match(
      int optionIndex,
      Side side,
      String user,
      Instant at,
      long quantity,
      BigDecimal limitPrice,
      Event event,
      Market market) {
    var direct = side == Side.BUY ? asks.get(optionIndex) : bids.get(optionIndex);
    // In a binary market the other option's book is a counterparty too, since a YES and a NO
    // together are worth exactly d: a bid there can mint a new pair with a buy, and an ask there
    // can merge a pair back into the pool with a sell.
    // ponytail: binary only; N-option markets would need an order on every other option.
    int other = 1 - optionIndex;
    var complement =
        allowMint && asks.size() == 2
            ? (side == Side.BUY ? bids.get(other) : asks.get(other))
            : List.<RestingOrder>of();
    var dValue = BigDecimal.valueOf(d);
    var trades = new ArrayList<Trade>();

    long filled = 0;
    while (filled < quantity) {
      int di = firstCounterparty(direct, user);
      int ci = firstCounterparty(complement, user);
      var directPrice = di < 0 ? null : direct.get(di).price;
      var pairPrice = ci < 0 ? null : dValue.subtract(complement.get(ci).price);
      boolean useDirect = directPrice != null && crosses(side, directPrice, limitPrice);
      boolean usePair = pairPrice != null && crosses(side, pairPrice, limitPrice);
      if (useDirect && usePair) {
        // Better price for the taker first; a plain resale wins ties.
        int cmp = directPrice.compareTo(pairPrice);
        useDirect = side == Side.BUY ? cmp <= 0 : cmp >= 0;
        usePair = !useDirect;
      }
      if (!useDirect && !usePair) break;

      var book = useDirect ? direct : complement;
      int index = useDirect ? di : ci;
      var top = book.get(index);
      long take = Math.min(quantity - filled, top.quantity);
      filled += take;
      top.quantity -= take;
      if (top.quantity == 0) book.remove(index);

      if (useDirect) {
        String buyer = side == Side.BUY ? user : top.user;
        String seller = side == Side.BUY ? top.user : user;
        trades.add(trade(at, event, market, optionIndex, buyer, take, top.price, seller));
        lastTradePrice[optionIndex] = top.price;
        continue;
      }
      // The resting price is honored; the taker gets the rest of d.
      if (side == Side.BUY) {
        // Mint: no seller, both payments go into the pool as collateral.
        trades.add(trade(at, event, market, optionIndex, user, take, pairPrice, null));
        trades.add(trade(at, event, null, other, top.user, take, top.price, null));
      } else {
        // Merge: no buyer, the pool pays both sellers out of the pair's collateral.
        trades.add(trade(at, event, market, optionIndex, null, take, pairPrice, user));
        trades.add(trade(at, event, null, other, null, take, top.price, top.user));
      }
      lastTradePrice[optionIndex] = BigDecimalOptions.toMoney(pairPrice);
      lastTradePrice[other] = top.price;
    }

    if (filled < quantity) {
      var restingBook = side == Side.BUY ? bids.get(optionIndex) : asks.get(optionIndex);
      restingBook.add(
          insertionIndex(restingBook, side, limitPrice),
          new RestingOrder(user, limitPrice, quantity - filled, side));
    }

    return trades;
  }

  /** Self-trade prevention: a user's own resting orders are skipped, never matched. */
  private static int firstCounterparty(List<RestingOrder> book, String user) {
    for (var i = 0; i < book.size(); i++) {
      if (user == null || !book.get(i).user.equalsIgnoreCase(user)) return i;
    }
    return -1;
  }

  private static Trade trade(
      Instant at,
      Event event,
      Market market,
      int optionIndex,
      String buyer,
      long qty,
      BigDecimal unitPrice,
      String seller) {
    if (market == null
        && event != null
        && event.getMarkets() != null
        && optionIndex < event.getMarkets().size()) {
      market = event.getMarkets().get(optionIndex);
    }
    return new Trade(
        0,
        at,
        buyer,
        market != null ? market.getKey() : String.valueOf(optionIndex),
        market != null ? market.getName() : "Option " + optionIndex,
        qty,
        BigDecimalOptions.toMoney(unitPrice.multiply(BigDecimal.valueOf(qty))),
        BigDecimal.ZERO,
        seller);
  }

  private static boolean crosses(Side side, BigDecimal restingPrice, BigDecimal limitPrice) {
    if (limitPrice == null) return true;
    return side == Side.BUY
        ? restingPrice.compareTo(limitPrice) <= 0
        : restingPrice.compareTo(limitPrice) >= 0;
  }

  public boolean canMint() {
    return this.allowMint;
  }

  public int getInitialCollateral() {
    return this.initial;
  }

  public int getD() {
    return this.d;
  }

  private static int insertionIndex(List<RestingOrder> book, Side side, BigDecimal price) {
    var i = 0;
    while (i < book.size() && betterOrEqual(side, book.get(i).price, price)) i++;
    return i;
  }

  private static boolean betterOrEqual(Side side, BigDecimal existing, BigDecimal incoming) {
    return side == Side.BUY
        ? existing.compareTo(incoming) >= 0 // bids: descending, FIFO for ties
        : existing.compareTo(incoming) <= 0; // asks: ascending, FIFO for ties
  }

  public List<OrderBookDTO> toOrderBookDTOs(List<Market> markets) {
    var dtos = new ArrayList<OrderBookDTO>();
    for (int i = 0; i < asks.size(); i++) {
      String key = (markets != null && i < markets.size()) ? markets.get(i).getKey() : String.valueOf(i);
      String name = (markets != null && i < markets.size()) ? markets.get(i).getName() : "Option " + i;

      var bestBid = bestPrice(bids.get(i));
      var bestAsk = bestPrice(asks.get(i));
      String bidStr = bestBid != null ? "$" + bestBid.toPlainString() : null;
      String askStr = bestAsk != null ? "$" + bestAsk.toPlainString() : null;
      String spreadStr = (bestBid != null && bestAsk != null)
          ? "$" + BigDecimalOptions.toMoney(bestAsk.subtract(bestBid)).toPlainString()
          : null;

      var rows = new ArrayList<BookOrderDTO>();
      for (var o : asks.get(i)) {
        rows.add(new BookOrderDTO("ASK", o.getUser(), o.getQuantity(), "$" + o.getPrice().toPlainString(), false));
      }
      for (var o : bids.get(i)) {
        rows.add(new BookOrderDTO("BID", o.getUser(), o.getQuantity(), "$" + o.getPrice().toPlainString(), true));
      }

      dtos.add(new OrderBookDTO(key, name, bidStr, askStr, spreadStr, rows));
    }
    return dtos;
  }

  public List<List<RestingOrder>> getAsks() {
    return asks;
  }

  public List<List<RestingOrder>> getBids() {
    return bids;
  }

  @Override
  public boolean cancel() {
    return true;
  }

  /** At resolution every unmatched order is simply dropped. */
  public synchronized void cancelAll() {
    asks.forEach(List::clear);
    bids.forEach(List::clear);
  }
}
