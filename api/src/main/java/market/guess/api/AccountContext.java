package market.guess.api;

import java.util.List;
import market.guess.model.ledger.LedgerDTO;

public interface AccountContext {
  Result<List<LedgerDTO>> getAllAccounts();

  Result<LedgerDTO> getAccount(String owner);

  /** Credits a positive amount (decimal string, e.g. "250.00") to the owner's account. */
  Result<LedgerDTO> deposit(String owner, String amount);
}
