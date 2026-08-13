package market.guess.service.domain;

public final class Option {

  private String key;
  private String name;

  public Option(String key, String name) {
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
}
