package market.guess.api;

import java.util.List;

public record EventDetailDTO(
    EventSummaryDTO summary,
    MarketStateDTO state,
    List<TradeRowDTO> history,
    String winningOption) {}
