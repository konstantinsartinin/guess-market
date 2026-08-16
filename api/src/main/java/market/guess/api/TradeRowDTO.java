package market.guess.api;

public record TradeRowDTO(
    String at, String userName, String optionName, String quantity, String pricePaid) {}
