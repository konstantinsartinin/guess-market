package market.guess.model.market;

public record BookOrderDTO(
    String side,
    String user,
    long quantity,
    String price,
    boolean isBid) {}
