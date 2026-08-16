package market.guess.api;

import java.util.List;
import market.guess.model.ledger.LedgerEntryDTO;

public record AccountDTO(
    String owner, String balance, boolean blocked, List<LedgerEntryDTO> entries) {}
