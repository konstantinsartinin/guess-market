package market.guess.model.event;

import java.math.BigDecimal;
import java.util.List;

public record CreateEventRequest(
    String name,
    String description,
    MechanismType mechanism,
    int commissionPercent,
    CommissionTiming commissionTiming,
    String mmUserName,
    Integer liquidityB,
    BigDecimal baseValueD,
    List<String> options,
    boolean allowMinting) {}
