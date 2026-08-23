package market.guess.service.domain;

import java.math.BigDecimal;
import market.guess.model.market.MarketDTO;

public final class Market {
  private final String key;
  private final String name;

  private long volume;

  public Market(String key, String name) {
    super();
    this.key = key;
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public String getKey() {
    return key;
  }

  public long getVolume() {
    return volume;
  }

  public void addVolume(long quantity) {
    volume += quantity;
  }

  public MarketDTO toMarket(BigDecimal price) {
    return new MarketDTO(key, name, price.toPlainString(), String.valueOf(volume));
  }
}
