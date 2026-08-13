package market.guess.api;

import java.util.List;

public record MarketStateDTO(
    String eventKey,
    MechanismType mechanism,
    List<OptionStateDTO> options,
    String accountBalance,
    String commissionCollected) {}
