package market.guess.service.ledger;

import java.util.ArrayList;
import java.util.List;
import market.guess.api.AccountContext;
import market.guess.api.Result;
import market.guess.model.ledger.LedgerDTO;
import market.guess.model.ledger.LedgerEntryDTO;
import market.guess.service.catalog.infrastructure.repository.UserRepository;
import market.guess.service.domain.User;
import market.guess.service.helpers.InstantOptions;

public final class LocalAccountContext implements AccountContext {
  private final UserRepository users;

  public LocalAccountContext(UserRepository users) {
    this.users = users;
  }

  @Override
  public Result<List<LedgerDTO>> getAllAccounts() {
    var list = users.getAll().stream().map(this::toDTO).toList();
    return Result.ok(list);
  }

  @Override
  public Result<LedgerDTO> getAccount(String owner) {
    var opt = users.get(owner);
    if (opt.isEmpty()) {
      return Result.error("Account not found: " + owner);
    }
    return Result.ok(toDTO(opt.get()));
  }

  private LedgerDTO toDTO(User user) {
    var ledger = user.getLedger();
    var entries = new ArrayList<LedgerEntryDTO>();
    for (var entry : ledger.getEntries()) {
      entries.add(
          new LedgerEntryDTO(
              entry.id(),
              InstantOptions.humanize(entry.time()),
              entry.type(),
              entry.amount().toPlainString(),
              entry.balanceAfter().toPlainString(),
              entry.note()));
    }
    boolean blocked = ledger.getBalance().signum() < 0;
    return new LedgerDTO(user.getName(), ledger.getBalance().toPlainString(), blocked, entries);
  }
}
