package market.guess.service.domain;

import java.math.BigDecimal;

public record Settlement(
    String winningOption, BigDecimal commission, BigDecimal paidOutToHolders) {}
