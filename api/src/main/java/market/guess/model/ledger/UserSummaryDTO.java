package market.guess.model.ledger;

public record UserSummaryDTO(
    String username, String balance, boolean marketMaker, boolean online) {}
