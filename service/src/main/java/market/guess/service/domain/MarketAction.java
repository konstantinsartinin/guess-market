package market.guess.service.domain;

public record MarketAction(
    String kind, String at, String userName, String eventKey, String optionKey, long quantity) {

  public static final String BUY = "BUY";
  public static final String SELL = "SELL";
  public static final String CLOSE = "CLOSE";

  public static MarketAction buy(
      String at, String userName, String eventKey, String optionKey, long quantity) {
    return new MarketAction(BUY, at, userName, eventKey, optionKey, quantity);
  }

  public static MarketAction sell(
      String at, String userName, String eventKey, String optionKey, long quantity) {
    return new MarketAction(SELL, at, userName, eventKey, optionKey, quantity);
  }

  public static MarketAction close(
      String at, String userName, String eventKey, String winningOptionKey) {
    return new MarketAction(CLOSE, at, userName, eventKey, winningOptionKey, 0);
  }
}
