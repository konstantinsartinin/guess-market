package market.guess.model.event;

import java.util.List;
import market.guess.model.market.MarketStateDTO;
import market.guess.model.market.TradeRowDTO;

public record EventDetailDTO(
    EventSummaryDTO summary,
    MarketStateDTO state,
    List<TradeRowDTO> history,
    String settledMarket) {}
