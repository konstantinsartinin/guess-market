package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.EventStatus;
import market.guess.model.event.EventSummaryDTO;
import market.guess.model.ledger.LedgerType;
import market.guess.model.market.MarketDTO;
import market.guess.model.market.MarketStateDTO;
import market.guess.model.market.TradeRowDTO;
import market.guess.service.helpers.BigDecimalOptions;
import market.guess.service.helpers.InstantOptions;
import market.guess.service.ledger.Ledger;
import market.guess.service.ledger.LedgerEntry;
import market.guess.service.mechanism.TradingMechanism;

public final class Event {
  private final String eventKey;
  private final int displayId;
  private final String name;
  private final String description;
  private final int commissionPercent;
  private final CommissionTiming commissionTiming;
  private final TradingMechanism mechanism;
  private final List<Market> markets;
  private final Ledger ledger;
  private final String marketMaker;

  private int runningId;
  private final List<Trade> trades = new ArrayList<>();
  private EventStatus state;
  private String winningOptionKey;
  private BigDecimal settlementCommission = BigDecimalOptions.ZERO_MONEY;

  public Event(
      String eventKey,
      int displayId,
      String name,
      String description,
      int commissionPercent,
      CommissionTiming commissionTiming,
      TradingMechanism mechanism,
      EventStatus status,
      List<Market> markets,
      String marketMaker) {
    this.eventKey = eventKey;
    this.displayId = displayId;
    this.name = name;
    this.description = description;
    this.commissionPercent = commissionPercent;
    this.commissionTiming = commissionTiming;
    this.mechanism = mechanism;
    this.markets = markets;
    this.marketMaker = marketMaker;
    this.ledger = new Ledger(eventKey, BigDecimalOptions.ZERO_MONEY);
    var seed = mechanism.maxLoss();
    if (seed.signum() > 0) {
      ledger.record(
          new LedgerEntry(
              0, Instant.now(), LedgerType.SUBSIDY, seed, seed, "Market maker subsidy (max loss)"));
    }
    this.state = status;
  }

  /** Reconstructs an event with its full accumulated state, e.g. from a saved snapshot. */
  public Event(
      String eventKey,
      int displayId,
      String name,
      String description,
      int commissionPercent,
      CommissionTiming commissionTiming,
      TradingMechanism mechanism,
      List<Market> markets,
      String marketMaker,
      Ledger ledger,
      int runningId,
      List<Trade> trades,
      EventStatus state,
      String winningOptionKey,
      BigDecimal settlementCommission) {
    this.eventKey = eventKey;
    this.displayId = displayId;
    this.name = name;
    this.description = description;
    this.commissionPercent = commissionPercent;
    this.commissionTiming = commissionTiming;
    this.mechanism = mechanism;
    this.markets = markets;
    this.marketMaker = marketMaker;
    this.ledger = ledger;
    this.runningId = runningId;
    this.trades.addAll(trades);
    this.state = state;
    this.winningOptionKey = winningOptionKey;
    this.settlementCommission = settlementCommission;
  }

  public TradingMechanism getMechanism() {
    return mechanism;
  }

  public String getEventKey() {
    return eventKey;
  }

  public int getDisplayId() {
    return displayId;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public int getCommissionPercent() {
    return commissionPercent;
  }

  public CommissionTiming getCommissionTiming() {
    return commissionTiming;
  }

  public List<Market> getMarkets() {
    return markets;
  }

  public List<String> getOptionsNames() {
    return markets.stream().map(Market::getName).toList();
  }

  public Ledger getLedger() {
    return ledger;
  }

  public String getMarketMaker() {
    return marketMaker;
  }

  public List<Trade> getTrades() {
    return trades;
  }

  public EventStatus getState() {
    return state;
  }

  public void setState(EventStatus status) {
    this.state = status;
  }

  public String getWinningOptionKey() {
    return winningOptionKey;
  }

  public String getWinningOptionName() {
    return winningOptionKey == null ? "" : getOption(winningOptionKey).getName();
  }

  public void setWinningOptionKey(String winningOptionKey) {
    this.winningOptionKey = winningOptionKey;
  }

  public Trade recordTrade(
      Instant time,
      String user,
      Market option,
      long quantity,
      BigDecimal cost,
      BigDecimal commission) {
    var trade =
        new Trade(
            runningId++, time, user, option.getKey(), option.getName(), quantity, cost, commission);
    trades.add(trade);

    return trade;
  }

  public BigDecimal tradeVolumeOf(String option) {
    return trades.stream()
        .filter(trade -> trade.marketKey().equalsIgnoreCase(option))
        .map(Trade::sharesCost)
        .reduce(BigDecimalOptions.ZERO_MONEY, BigDecimal::add);
  }

  public BigDecimal getCommission() {
    return trades.stream()
        .map(Trade::commission)
        .reduce(BigDecimalOptions.ZERO_MONEY, BigDecimal::add)
        .add(settlementCommission);
  }

  public List<TradeRowDTO> getHistory() {
    var history = new ArrayList<TradeRowDTO>();
    for (var trade : trades.reversed()) {
      history.add(
          new TradeRowDTO(
              InstantOptions.humanize(trade.at()),
              trade.buyerUserName(),
              trade.marketName(),
              String.valueOf(trade.quantity()),
              trade.sharesCost().toPlainString()));
    }
    return history;
  }

  public EventSummaryDTO toEventSummary() {
    return new EventSummaryDTO(
        eventKey,
        displayId,
        name,
        description,
        commissionPercent,
        commissionTiming,
        mechanism.getType(),
        state,
        getOptionsNames(),
        ledger.getBalance().toPlainString());
  }

  public MarketStateDTO toMarketState() {
    var prices = mechanism.prices();
    var marketDTOs = new ArrayList<MarketDTO>();
    for (var i = 0; i < markets.size(); i++) {
      marketDTOs.add(markets.get(i).toMarket(prices[i]));
    }

    return new MarketStateDTO(
        eventKey,
        mechanism.getType(),
        marketDTOs,
        String.valueOf(ledger.getBalance()),
        String.valueOf(getCommission()));
  }

  public Market getOption(String optionKey) {
    return markets.stream()
        .filter(option -> option.getKey().equalsIgnoreCase(optionKey))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("No such option."));
  }

  public boolean canSettle(String userName) {
    if (state != EventStatus.ACTIVE) return false;
    if (marketMaker.equalsIgnoreCase(userName)) return true;

    return false;
  }

  public void addSettlementCommission(BigDecimal amount) {
    this.settlementCommission = settlementCommission.add(amount);
  }
}
