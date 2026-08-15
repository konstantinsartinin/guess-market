package market.guess.service.mechanism;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import org.junit.Test;

public class LmsrTradingMechanismTest {

  @Test
  public void openingCostMatchesLmsrFormula() {
    var mechanism = new LmsrTradingMechanism(100, 2);

    assertEquals(new BigDecimal("69.31"), mechanism.openingCost());
  }

  @Test
  public void pricesStartEven() {
    var mechanism = new LmsrTradingMechanism(100, 2);

    assertArrayEquals(
        new BigDecimal[] {new BigDecimal("0.50"), new BigDecimal("0.50")}, mechanism.prices());
  }

  @Test
  public void buyingSharesShiftsCostAndPrice() {
    var mechanism = new LmsrTradingMechanism(100, 2);

    var execution = mechanism.buy(0, 100);

    assertEquals(100, execution.filledQuantity());
    assertEquals(new BigDecimal("62.01"), execution.cost());
    assertArrayEquals(
        new BigDecimal[] {new BigDecimal("0.73"), new BigDecimal("0.27")}, mechanism.prices());
  }
}
