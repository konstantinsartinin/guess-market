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

  public String getName() {
    return name;
  }

  public Ledger getLedger() {
    return account;
  }
}
