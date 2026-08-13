package market.guess.api;

import java.util.List;

public record AccountDTO(
    String owner, String balance, boolean blocked, List<LedgerEntryDTO> entries) {}
