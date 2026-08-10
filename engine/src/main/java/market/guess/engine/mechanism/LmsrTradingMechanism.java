package market.guess.engine.mechanism;

import java.math.BigDecimal;
import market.guess.engine.TradingMechanism;

public class LmsrTradingMechanism implements TradingMechanism {

  @Override
  public BigDecimal initialCost() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'initialCost'");
  }

  @Override
  public void onOpen() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'onOpen'");
  }

  @Override
  public void submit() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'submit'");
  }

  @Override
  public void marketState() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'marketState'");
  }

  @Override
  public void settle() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'settle'");
  }

  private BigDecimal getCost(int yayBuys, int nayBuys) {
    return BigDecimal.valueOf(
        10.0 * Math.log(Math.pow(Math.E, yayBuys / 10.0) + Math.pow(Math.E, nayBuys / 10.0)));
  }
}
