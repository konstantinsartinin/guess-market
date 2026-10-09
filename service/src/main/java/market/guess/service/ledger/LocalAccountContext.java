package market.guess.service.ledger;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import market.guess.api.AccountContext;
import market.guess.api.Result;
import market.guess.model.ledger.LedgerDTO;
import market.guess.model.ledger.LedgerEntryDTO;
import market.guess.model.ledger.LedgerType;
import market.guess.service.catalog.infrastructure.repository.UserRepository;
import market.guess.service.domain.User;
import market.guess.service.helpers.BigDecimalOptions;
import market.guess.service.helpers.InstantOptions;

public final class LocalAccountContext implements AccountContext {
  private final UserRepository users;
  private final LedgerContext ledger;

  public LocalAccountContext(UserRepository users, LedgerContext ledger) {
    this.users = users;
    this.ledger = ledger;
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

  @Override
  public Result<LedgerDTO> deposit(String owner, String amount) {
    var user = users.get(owner);
    if (user.isEmpty()) {
      return Result.error("ACCOUNT_NOT_FOUND", "Account not found: " + owner);
    }

    BigDecimal value;
    try {
      value = new BigDecimal(amount.trim());
    } catch (NullPointerException | NumberFormatException e) {
      return Result.error("INVALID_AMOUNT", "Deposit amount must be a number, got: " + amount);
    }
    if (value.signum() <= 0) {
      return Result.error("INVALID_AMOUNT", "Deposit amount must be greater than 0.");
    }
    if (value.stripTrailingZeros().scale() > 2) {
      return Result.error("INVALID_AMOUNT", "Deposit amount can have at most 2 decimal places.");
    }

    ledger.credit(
        user.get().getLedger(), LedgerType.DEPOSIT, BigDecimalOptions.toMoney(value), "Deposit");
    return Result.ok(toDTO(user.get()));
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
