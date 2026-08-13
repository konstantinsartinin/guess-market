package market.guess.service.domain;

import java.math.BigDecimal;

public final class User {
  private final String name;
  private final Account account;

  public User(String name, BigDecimal initialBalance) {
    this.name = name;
    this.account = new Account(AccountType.USER, name, initialBalance);
  }

  public String getName() {
    return name;
  }

  public Account getAccount() {
    return account;
  }
}
