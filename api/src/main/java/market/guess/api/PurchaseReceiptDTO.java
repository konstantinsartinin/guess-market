package market.guess.api;

public record PurchaseReceiptDTO(
    String eventKey,
    String optionName,
    long quantity,
    String sharesCost,
    String commission,
    String totalPaid,
    MarketStateDTO stateAfter) {}
