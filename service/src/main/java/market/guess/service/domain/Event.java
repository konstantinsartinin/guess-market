package market.guess.service.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import market.guess.api.CommissionTiming;
import market.guess.api.EventStatus;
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

  private final List<Trade> trades = new ArrayList<>();
  private EventStatus status;
  private String winningOptionKey;
  private long nextTradeSeq = 1;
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
    this.account = new Account(AccountType.EVENT, eventKey, BigDecimalOptions.ZERO_MONEY);
    this.status = status;
  }
}
