package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import market.guess.api.LedgerType;

public final class Account {
  private final String owner;
  private final Clock clock;
  private final List<LedgerEntry> entries = new ArrayList<>();
  private BigDecimal balance;
  private AtomicInteger runningId = new AtomicInteger();

  public Account(String owner, BigDecimal initialBalance) {
    this(owner, initialBalance, Clock.systemUTC());
  }

  public Account(String owner, BigDecimal initialBalance, Clock clock) {
    super();
    this.owner = owner;
    this.balance = BigDecimalOptions.toMoney(initialBalance);
    this.clock = clock;
  }

  public String getOwner() {
    return owner;
  }

  public BigDecimal getBalance() {
    return balance;
  }

  public boolean credit(LedgerType type, BigDecimal amount, String note) {
    record(type, amount, note);
    return true;
  }

  public boolean debit(LedgerType type, BigDecimal amount, String note) {
    record(type, amount.negate(), note);
    return true;
  }

  private void record(LedgerType type, BigDecimal amount, String note) {
    entries.add(
        new LedgerEntry(runningId.incrementAndGet(), clock.instant(), type, amount, balance, note));
  }
}
