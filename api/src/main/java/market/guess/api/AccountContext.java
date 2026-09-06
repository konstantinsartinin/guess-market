package market.guess.api;

import java.util.List;
import market.guess.model.ledger.LedgerDTO;

public interface AccountContext {
  Result<List<LedgerDTO>> getAllAccounts();

  Result<LedgerDTO> getAccount(String owner);
}
