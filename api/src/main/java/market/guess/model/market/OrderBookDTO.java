package market.guess.model.market;

import java.util.List;

public record OrderBookDTO(
    String optionKey,
    String optionName,
    String bestBid,
    String bestAsk,
    String spread,
    List<BookOrderDTO> orders) {}
