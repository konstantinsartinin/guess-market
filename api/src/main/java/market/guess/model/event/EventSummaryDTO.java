package market.guess.model.event;

import java.util.List;

public record EventSummaryDTO(
    String key,
    int displayId,
    String name,
    String description,
    int commissionPercent,
    CommissionTiming commissionTiming,
    MechanismType mechanism,
    EventStatus status,
    List<String> optionNames,
    String accountBalance,
    String marketMaker) {}
