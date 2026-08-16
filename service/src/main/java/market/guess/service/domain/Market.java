package market.guess.service.domain;

import market.guess.api.MarketDTO;

public final class Market {
  private final String key;
  private final String name;

  private int volume;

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

  public int getVolume() {
    return volume;
  }

  public MarketDTO toMarket() {
    return new MarketDTO(key, name, "", String.valueOf(volume));
  }
}
