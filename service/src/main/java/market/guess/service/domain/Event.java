package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.EventDetailDTO;
import market.guess.model.event.EventStatus;
import market.guess.model.event.EventSummaryDTO;
import market.guess.model.event.MechanismType;
import market.guess.model.event.ParticipantDTO;
import market.guess.model.ledger.LedgerType;
import market.guess.model.market.MarketDTO;
import market.guess.model.market.MarketStateDTO;
import market.guess.model.market.OrderBookDTO;
import market.guess.model.market.TradeRowDTO;
import market.guess.service.helpers.BigDecimalOptions;
import market.guess.service.helpers.InstantOptions;
import market.guess.service.ledger.Ledger;
import market.guess.service.ledger.LedgerEntry;
import market.guess.service.mechanism.OrderBookTradingMechanism;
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
  private final Map<String, BigDecimal> cashFlow = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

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
    if (seed.signum() > 0 && status != EventStatus.DRAFT) {
      ledger.record(
          new LedgerEntry(
              0, Instant.now(), LedgerType.SUBSIDY, seed, seed, "Market maker subsidy (max loss)"));
    }
    this.state = status;
  }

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
    return recordTrade(time, user, option, quantity, cost, commission, null);
  }

  public Trade recordTrade(
      Instant time,
      String user,
      Market option,
      long quantity,
      BigDecimal cost,
      BigDecimal commission,
      String seller) {
    var trade =
        new Trade(
            runningId++,
            time,
            user,
            option.getKey(),
            option.getName(),
            quantity,
            cost,
            commission,
            seller);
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
      String user = trade.buyerUserName();
      if ((user == null
              || user.isBlank()
              || (marketMaker != null && marketMaker.equalsIgnoreCase(user)))
          && trade.sellerUserName() != null
          && !trade.sellerUserName().isBlank()) {
        user = trade.sellerUserName();
      }
      history.add(
          new TradeRowDTO(
              InstantOptions.humanize(trade.at()),
              user,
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
        ledger.getBalance().toPlainString(),
        marketMaker);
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
        .filter(
            option ->
                option.getKey().equalsIgnoreCase(optionKey)
                    || option.getName().equalsIgnoreCase(optionKey)
                    || ("YES".equalsIgnoreCase(optionKey)
                        && !markets.isEmpty()
                        && option == markets.get(0))
                    || ("NO".equalsIgnoreCase(optionKey)
                        && markets.size() > 1
                        && option == markets.get(1)))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("No such option: " + optionKey));
  }

  public boolean canSettle(String userName) {
    if (state != EventStatus.ACTIVE) return false;
    if (marketMaker == null || marketMaker.isEmpty() || marketMaker.equalsIgnoreCase(userName))
      return true;

    return false;
  }

  public void addSettlementCommission(BigDecimal amount) {
    this.settlementCommission = settlementCommission.add(amount);
  }

  public void addCashFlow(String userName, BigDecimal amount) {
    if (userName == null || userName.isBlank()) return;
    cashFlow.merge(userName, amount, BigDecimal::add);
  }

  public EventDetailDTO toEventDetail() {
    List<OrderBookDTO> obDtos = List.of();
    if (mechanism instanceof OrderBookTradingMechanism ob) {
      obDtos = ob.toOrderBookDTOs(markets);
    }
    List<ParticipantDTO> pDtos = getParticipants();
    return new EventDetailDTO(
        toEventSummary(), toMarketState(), getHistory(), getWinningOptionName(), obDtos, pDtos);
  }

  public List<ParticipantDTO> getParticipants() {
    var userSet = new LinkedHashSet<String>();
    if (marketMaker != null && !marketMaker.isBlank()) {
      userSet.add(marketMaker);
    }
    for (var t : trades) {
      if (t.buyerUserName() != null && !t.buyerUserName().isBlank()) {
        userSet.add(t.buyerUserName());
      }
      if (t.sellerUserName() != null && !t.sellerUserName().isBlank()) {
        userSet.add(t.sellerUserName());
      }
    }
    if (mechanism instanceof OrderBookTradingMechanism ob) {
      for (var book : ob.getAsks()) {
        for (var o : book) {
          if (o.getUser() != null && !o.getUser().isBlank()) userSet.add(o.getUser());
        }
      }
      for (var book : ob.getBids()) {
        for (var o : book) {
          if (o.getUser() != null && !o.getUser().isBlank()) userSet.add(o.getUser());
        }
      }
    }

    var prices = mechanism.prices();
    BigDecimal p0 = (prices != null && prices.length > 0) ? prices[0] : BigDecimal.valueOf(0.50);
    BigDecimal p1 = (prices != null && prices.length > 1) ? prices[1] : BigDecimal.valueOf(0.50);

    String opt0Key = !markets.isEmpty() ? markets.get(0).getKey() : "0";
    String opt1Key = markets.size() > 1 ? markets.get(1).getKey() : "1";

    var list = new ArrayList<ParticipantDTO>();
    for (var u : userSet) {
      boolean isMm = (marketMaker != null && marketMaker.equalsIgnoreCase(u));
      String tag = isMm ? "MM" : "";
      int yes = (int) getSharesHeldBy(u, opt0Key);
      int no = (int) getSharesHeldBy(u, opt1Key);

      BigDecimal val;
      if (state == EventStatus.SETTLED) {
        val = BigDecimal.ZERO;
      } else if (isMm && mechanism.getType() == MechanismType.LMSR && yes == 0 && no == 0) {
        val = ledger.getBalance();
      } else {
        val = p0.multiply(BigDecimal.valueOf(yes)).add(p1.multiply(BigDecimal.valueOf(no)));
      }

      BigDecimal userFees =
          trades.stream()
              .filter(t -> u.equalsIgnoreCase(t.buyerUserName()))
              .map(Trade::commission)
              .reduce(BigDecimalOptions.ZERO_MONEY, BigDecimal::add);

      String valStr = "$" + BigDecimalOptions.toMoney(val).toPlainString();
      String feeStr = "$" + BigDecimalOptions.toMoney(userFees).toPlainString();

      String pnlStr =
          "$"
              + BigDecimalOptions.toMoney(cashFlow.getOrDefault(u, BigDecimal.ZERO))
                  .toPlainString();

      list.add(new ParticipantDTO(u, tag, yes, no, valStr, feeStr, pnlStr));
    }
    return list;
  }

  public long getSharesHeldBy(String userName, String optionKey) {
    if (userName == null || optionKey == null) return 0;
    String optKey = optionKey;
    try {
      var opt = getOption(optionKey);
      if (opt != null) optKey = opt.getKey();
    } catch (Exception ignored) {
    }
    final String targetKey = optKey;
    long bought =
        trades.stream()
            .filter(
                t ->
                    (t.marketKey().equalsIgnoreCase(targetKey)
                            || t.marketName().equalsIgnoreCase(optionKey))
                        && userName.equalsIgnoreCase(t.buyerUserName()))
            .mapToLong(Trade::quantity)
            .sum();
    long sold =
        trades.stream()
            .filter(
                t ->
                    (t.marketKey().equalsIgnoreCase(targetKey)
                            || t.marketName().equalsIgnoreCase(optionKey))
                        && userName.equalsIgnoreCase(t.sellerUserName()))
            .mapToLong(Trade::quantity)
            .sum();
    long initialHeld = 0;
    if (state != EventStatus.DRAFT
        && marketMaker != null
        && marketMaker.equalsIgnoreCase(userName)) {
      if (mechanism instanceof OrderBookTradingMechanism ob) {
        initialHeld = ob.getInitialCollateral();
      }
    }
    return Math.max(0, initialHeld + bought - sold);
  }
}
