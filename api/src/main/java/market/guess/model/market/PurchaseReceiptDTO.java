package market.guess.model.market;

import java.util.List;

public record PurchaseReceiptDTO(
    List<TradeRowDTO> trades,
    String sharesCost,
    String commissionPaid,
    String totalPaid,
    MarketStateDTO stateAfter) {}
