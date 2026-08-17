package market.guess.service.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Order(Instant at, Event event, Market market, BigDecimal price, long quantity) {}
