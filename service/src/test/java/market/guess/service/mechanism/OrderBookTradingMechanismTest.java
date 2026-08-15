package market.guess.service.mechanism;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import market.guess.service.mechanism.OrderBookTradingMechanism.Side;
import org.junit.Test;

public class OrderBookTradingMechanismTest {

  @Test
  public void limitBuyConsumesRestingAsksInFifoOrderAndLeavesRemainder() {
    var mechanism = new OrderBookTradingMechanism(false, 100, 1, 2);
    var price = new BigDecimal("0.60");

    mechanism.placeOrder(0, Side.SELL, 20, price);
    mechanism.placeOrder(0, Side.SELL, 40, price);

    var execution = mechanism.placeOrder(0, Side.BUY, 50, price);

    assertEquals(50, execution.filledQuantity());
    assertEquals(new BigDecimal("30.00"), execution.cost());

    var followUp = mechanism.buy(0, 100);
    assertEquals(10, followUp.filledQuantity());
  }

  @Test
  public void marketBuySweepsMultiplePriceLevelsAndPartiallyFillsWhenBookRunsOut() {
    var mechanism = new OrderBookTradingMechanism(false, 100, 1, 2);
    mechanism.placeOrder(0, Side.SELL, 10, new BigDecimal("0.50"));
    mechanism.placeOrder(0, Side.SELL, 10, new BigDecimal("0.70"));

    var execution = mechanism.buy(0, 15);

    assertEquals(15, execution.filledQuantity());
    assertEquals(new BigDecimal("8.50"), execution.cost());

    var exhausted = mechanism.buy(0, 100);
    assertEquals(5, exhausted.filledQuantity());
  }

  @Test
  public void pricesReflectMidpointOfBestBidAndAsk() {
    var mechanism = new OrderBookTradingMechanism(false, 100, 1, 2);
    mechanism.placeOrder(0, Side.BUY, 10, new BigDecimal("0.40"));
    mechanism.placeOrder(0, Side.SELL, 10, new BigDecimal("0.60"));

    assertEquals(new BigDecimal("0.50"), mechanism.prices()[0]);
  }
}
