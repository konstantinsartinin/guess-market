package market.guess.ui.desktop.model;

import java.util.ArrayList;
import java.util.List;

public final class OrderBook {
  public final String optionName;
  public final boolean yesOption;
  public String last, bid, ask, mid, spread;
  public final List<BookRow> rows = new ArrayList<>();

  public OrderBook(String optionName, boolean yesOption) {
    this.optionName = optionName;
    this.yesOption = yesOption;
  }
}
