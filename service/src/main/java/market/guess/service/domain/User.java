package market.guess.service.domain;

import java.math.BigDecimal;
import market.guess.service.helpers.BigDecimalOptions;
import market.guess.service.ledger.Ledger;

public final class User {
  private final String name;
  private final Ledger account;

  public User(String name, int initialBalance) {
    this(name, BigDecimalOptions.toMoney(initialBalance));
  }

  public User(String name, BigDecimal initialBalance) {
    this.name = name;
    this.account = new Ledger(name, initialBalance);
  }

  /** Reconstructs a user with its full accumulated ledger, e.g. from a saved snapshot. */
  public User(String name, Ledger account) {
    this.name = name;
    this.account = account;
  }

  public String getName() {
    return name;
  }

  public Ledger getLedger() {
    return account;
  }

  public boolean isBlocked() {
    return account.getBalance().signum() < 0;
  }
}
