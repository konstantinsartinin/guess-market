package market.guess.api;

import java.util.List;

public record EventSummaryDTO(
    String eventKey,
    int displayId,
    String name,
    String description,
    int commissionPercent,
    CommissionTiming commissionTiming,
    MechanismType mechanism,
    EventStatus status,
    List<String> optionNames,
    String accountBalance) {}
