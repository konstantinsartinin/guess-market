package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import market.guess.api.CommissionTiming;
import market.guess.api.EventStatus;
import market.guess.api.EventSummaryDTO;
import market.guess.service.mechanism.TradingMechanism;

public final class Event {
  private final String eventKey;
  private final int displayId;
  private final String name;
  private final String description;
  private final int commissionPercent;
  private final CommissionTiming commissionTiming;
  private final TradingMechanism mechanism;
  private final List<Option> options;
  private final Account account;
  private final String marketMaker;

  private final AtomicInteger runningId = new AtomicInteger();
  private final List<Trade> trades = new ArrayList<>();
  private EventStatus status;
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
      List<Option> options,
      String marketMaker) {
    this.eventKey = eventKey;
    this.displayId = displayId;
    this.name = name;
    this.description = description;
    this.commissionPercent = commissionPercent;
    this.commissionTiming = commissionTiming;
    this.mechanism = mechanism;
    this.options = List.copyOf(options);
    this.marketMaker = marketMaker;
    this.account = new Account(eventKey, BigDecimalOptions.ZERO_MONEY);
    this.status = status;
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

  public TradingMechanism getMechanism() {
    return mechanism;
  }

  public List<Option> getOptions() {
    return options;
  }

  public List<String> getOptionsNames() {
    return options.stream().map(Option::getName).toList();
  }

  public Account getAccount() {
    return account;
  }

  public String getMarketMaker() {
    return marketMaker;
  }

  public List<Trade> getTrades() {
    return trades;
  }

  public EventStatus getStatus() {
    return status;
  }

  public void setStatus(EventStatus status) {
    this.status = status;
  }

  public String getWinningOptionKey() {
    return winningOptionKey;
  }

  public void setWinningOptionKey(String winningOptionKey) {
    this.winningOptionKey = winningOptionKey;
  }

  public Trade recordTrade(
      Instant time,
      String user,
      Option option,
      int quantity,
      BigDecimal cost,
      BigDecimal commission) {
    var trade =
        new Trade(
            runningId.incrementAndGet(),
            time,
            user,
            option.getKey(),
            option.getName(),
            quantity,
            cost,
            commission);
    trades.add(trade);

    return trade;
  }

  public BigDecimal tradeVolumeOf(String option) {
    return trades.stream()
        .filter(trade -> trade.optionKey().equalsIgnoreCase(option))
        .map(Trade::sharesCost)
        .reduce(BigDecimalOptions.ZERO_MONEY, BigDecimal::add);
  }

  public BigDecimal getCommission() {
    return trades.stream()
        .map(Trade::commission)
        .reduce(BigDecimalOptions.ZERO_MONEY, BigDecimal::add)
        .add(settlementCommission);
  }

  public EventSummaryDTO toEventSummary() {
    return new EventSummaryDTO(
        eventKey,
        displayId,
        name,
        description,
        commissionPercent,
        commissionTiming,
        mechanism.type(),
        status,
        getOptionsNames(),
        account.getBalance().toPlainString());
  }

  public Option getOption(String optionKey) {
    return options.stream()
        .filter(option -> option.getKey().equalsIgnoreCase(optionKey))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("No such option."));
  }
}
