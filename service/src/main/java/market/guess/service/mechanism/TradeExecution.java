package market.guess.service.mechanism;

import java.math.BigDecimal;

public record TradeExecution(int filledQuantity, BigDecimal cost) {}
