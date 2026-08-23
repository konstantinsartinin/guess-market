package market.guess.model.market;

public record TradeRowDTO(
    String at, String userName, String optionName, String quantity, String pricePaid) {}
