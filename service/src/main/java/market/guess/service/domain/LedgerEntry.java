package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Instant;
import market.guess.api.LedgerType;

public record LedgerEntry(
    Instant time, LedgerType type, BigDecimal amount, BigDecimal balanceAfter, String note) {}
