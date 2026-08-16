package market.guess.service.ledger;

import java.math.BigDecimal;
import java.time.Instant;
import market.guess.model.ledger.LedgerType;

public final record LedgerEntry(
    int id,
    Instant time,
    LedgerType type,
    BigDecimal amount,
    BigDecimal balanceAfter,
    String note) {}
