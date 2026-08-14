package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

public final class Account {

  private final AccountType accountType;
  private final String owner;
  private final Clock clock;
  private final List<LedgerEntry> entries = new ArrayList<>();
  private BigDecimal balance;

  public Account(AccountType accountType, String owner, BigDecimal initialBalance) {
    this(accountType, owner, initialBalance, Clock.systemUTC());
  }

  public Account(AccountType accountType, String owner, BigDecimal initialBalance, Clock clock) {
    super();
    this.accountType = accountType;
    this.owner = owner;
    this.balance = BigDecimalOptions.toMoney(initialBalance);
    this.clock = clock;
  }

  public BigDecimal getBalance() {
    return balance;
  }
}
