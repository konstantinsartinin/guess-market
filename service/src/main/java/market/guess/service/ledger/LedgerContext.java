package market.guess.service.ledger;

import java.math.BigDecimal;
import java.time.Clock;
import market.guess.model.ledger.LedgerType;
import market.guess.service.catalog.infrastructure.repository.UserRepository;

public final class LedgerContext {
  private final Clock clock;
  private final UserRepository users;

  private int runningId;

  public LedgerContext(UserRepository users, Clock clock) {
    super();
    this.clock = clock;
    this.users = users;
  }

  public boolean credit(String name, LedgerType type, BigDecimal amount, String note) {
    record(name, type, amount, note);
    return true;
  }

  public boolean debit(String name, LedgerType type, BigDecimal amount, String note) {
    record(name, type, amount.negate(), note);
    return true;
  }

  public boolean credit(Ledger ledger, LedgerType type, BigDecimal amount, String note) {
    record(ledger, type, amount, note);
    return true;
  }

  public boolean debit(Ledger ledger, LedgerType type, BigDecimal amount, String note) {
    record(ledger, type, amount.negate(), note);
    return true;
  }

  private void record(String name, LedgerType type, BigDecimal amount, String note) {
    users.get(name).ifPresent(u -> record(u.getLedger(), type, amount, note));
  }

  private void record(Ledger ledger, LedgerType type, BigDecimal amount, String note) {
    ledger.record(
        new LedgerEntry(
            runningId++, clock.instant(), type, amount, ledger.getBalance().add(amount), note));
  }
}
