package market.guess.model.ledger;

public record LedgerEntryDTO(
    long seq, String at, LedgerType type, String amount, String balanceAfter, String note) {}
