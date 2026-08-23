package market.guess.model.market;

import java.util.List;
import market.guess.model.event.MechanismType;

public record MarketStateDTO(
    String eventKey,
    MechanismType mechanism,
    List<MarketDTO> markets,
    String accountBalance,
    String commissionCollected) {}
