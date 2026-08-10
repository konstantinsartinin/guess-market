package market.guess.api;

public record EventDTO(
    int id,
    String name,
    String description,
    int commission,
    CommissionChargeType commissionChargeType,
    EventStatus status) {}
