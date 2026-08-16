package market.guess.api;

import java.util.List;

public record MarketStateDTO(
    String eventKey,
    MechanismType mechanism,
    List<MarketDTO> markets,
    String accountBalance,
    String commissionCollected) {}
