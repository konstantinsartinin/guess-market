package market.guess.api;

public record LedgerEntryDTO(
    long seq, String at, LedgerType type, String amount, String balanceAfter, String note) {}
