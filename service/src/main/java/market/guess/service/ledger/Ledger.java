package market.guess.service.ledger;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import market.guess.service.helpers.BigDecimalOptions;

public final class Ledger {
  private final String owner;
  private BigDecimal balance;
  private boolean blocked;
  private final List<LedgerEntry> entries = new ArrayList<>();

  public Ledger(String owner, BigDecimal initialBalance) {
    super();
    this.owner = owner;
    this.balance = BigDecimalOptions.toMoney(initialBalance);
  }

  public String getOwner() {
    return owner;
  }

  public BigDecimal getBalance() {
    return balance;
  }

  public boolean isBlocked() {
    return blocked;
  }

  public List<LedgerEntry> getEntries() {
    return Collections.unmodifiableList(entries);
  }

  public void record(LedgerEntry entry) {
    entries.add(entry);
    this.balance = entry.balanceAfter();
  }
}
