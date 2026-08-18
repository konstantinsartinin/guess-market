package market.guess.model.event;

import java.util.List;
import market.guess.api.MarketStateDTO;
import market.guess.api.TradeRowDTO;

public record EventDetailDTO(
    EventSummaryDTO summary,
    MarketStateDTO state,
    List<TradeRowDTO> history,
    String settledMarket) {}
