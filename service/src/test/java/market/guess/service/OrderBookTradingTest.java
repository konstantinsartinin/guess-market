package market.guess.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.nio.file.Path;
import market.guess.service.catalog.LocalCatalogContext;
import market.guess.service.catalog.infrastructure.MarketContext;
import market.guess.service.catalog.infrastructure.mapper.v2.EventMapperV2;
import market.guess.service.catalog.infrastructure.provider.v2.XMLLoaderV2;
import market.guess.service.catalog.infrastructure.provider.v2.XMLValidatorV2;
import market.guess.service.catalog.infrastructure.repository.InMemoryEventRepository;
import market.guess.service.catalog.infrastructure.repository.InMemoryUserRepository;
import market.guess.service.fulfillment.LocalFulfillmentContext;
import market.guess.service.ledger.LedgerContext;
import market.guess.service.matching.LocalMatchingEngine;
import market.guess.service.mechanism.OrderBookTradingMechanism;
import market.guess.service.risk.LocalRiskEngine;
import market.guess.service.settlement.LocalSettlementContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class OrderBookTradingTest {

  private InMemoryEventRepository eventRepo;
  private InMemoryUserRepository userRepo;
  private MarketContext marketContext;
  private LocalCatalogContext catalog;
  private LocalGuessMarketContext guessMarket;
  private LedgerContext ledgerContext;

  @BeforeEach
  public void setUp() {
    eventRepo = new InMemoryEventRepository();
    userRepo = new InMemoryUserRepository();
    marketContext = new MarketContext(eventRepo, userRepo);
    var loader = new XMLLoaderV2(eventRepo, userRepo, new EventMapperV2(), new XMLValidatorV2());
    catalog = new LocalCatalogContext(loader, marketContext, eventRepo);
    ledgerContext = new LedgerContext(userRepo, java.time.Clock.systemUTC());
    var settlementContext = new LocalSettlementContext(ledgerContext);
    guessMarket =
        new LocalGuessMarketContext(
            marketContext,
            new LocalRiskEngine(eventRepo),
            new LocalMatchingEngine(java.time.Clock.systemUTC()),
            new LocalFulfillmentContext(ledgerContext),
            settlementContext);

    // Load small.xml from ex-2
    var loadRes = catalog.loadEvents(Path.of("test-data/ex-2/small.xml"));
    assertTrue(loadRes.isSuccess(), "Loading small.xml should succeed");
  }

  /** LMSR: the subsidy is paid once, and closing empties the contract back into user accounts. */
  @Test
  public void testLmsrSettlementConservesMoney() {
    var totalBefore = totalUserCash();

    assertTrue(catalog.openEvent("1").isSuccess());
    var contract = eventRepo.get("1").orElseThrow().getLedger();
    var tikva = userRepo.get("Tikva").orElseThrow().getLedger();
    // Contract holds exactly what Tikva paid, not a second, self-seeded copy.
    assertEquals(0, new BigDecimal("10000").subtract(tikva.getBalance()).compareTo(contract.getBalance()));

    var buy = guessMarket.placeOrder("Menash", "1", "1:0", null, 10);
    assertTrue(buy.isSuccess(), buy.getMessage());
    assertEquals(0, totalBefore.compareTo(totalUserCash().add(contract.getBalance())));

    assertTrue(guessMarket.settleEvent("Tikva", "1", "1:0").isSuccess());
    assertEquals(0, contract.getBalance().signum(), "contract must be empty after close");
    assertEquals(0, totalBefore.compareTo(totalUserCash()), "no money created or lost");
  }

  private BigDecimal totalUserCash() {
    var total = BigDecimal.ZERO;
    for (var u : userRepo.getAll()) total = total.add(u.getLedger().getBalance());
    return total;
  }

  /** Avrum (the MM) quotes his minted Argentina shares, which opening the event no longer does. */
  private void avrumAsks100At50() {
    var res = guessMarket.placeOrder("Avrum", "2", "2:0", "SELL", new BigDecimal("0.50"), 100);
    assertTrue(res.isSuccess(), res.getMessage());
  }

  @Test
  public void testOpeningMintsWithoutQuoting() {
    var avrum = userRepo.get("Avrum").orElseThrow();
    var before = avrum.getLedger().getBalance();

    var openRes = catalog.openEvent("2");
    assertTrue(openRes.isSuccess());

    // $100 in, 100 pairs out, nothing on the books until Avrum quotes.
    assertEquals(0, before.subtract(new BigDecimal("100")).compareTo(avrum.getLedger().getBalance()));
    var event = eventRepo.get("2").orElseThrow();
    assertEquals(100, event.getSharesHeldBy("Avrum", "2:0"));
    assertEquals(100, event.getSharesHeldBy("Avrum", "2:1"));

    var detail = catalog.getEvent("2").getData();
    assertEquals(2, detail.orderBooks().size());
    var obArg = detail.orderBooks().get(0);
    assertEquals("2:0", obArg.optionKey());
    assertEquals("Argentina", obArg.optionName());
    assertNull(obArg.bestBid());
    assertNull(obArg.bestAsk());
    assertTrue(obArg.orders().isEmpty());
  }

  @Test
  public void testBuyMatchingRestingAsk() {
    catalog.openEvent("2");
    avrumAsks100At50();

    var menash = userRepo.get("Menash").orElseThrow();
    var avrum = userRepo.get("Avrum").orElseThrow();
    var initialMenashBal = menash.getLedger().getBalance();
    var initialAvrumBal = avrum.getLedger().getBalance();

    // Menash buys 10 shares of Argentina @ 0.50
    var buyRes =
        guessMarket.placeOrder(
            "Menash", "2", "2:0", "BUY", new BigDecimal("0.50"), 10);
    assertTrue(buyRes.isSuccess(), "Buy order should succeed: " + buyRes.getMessage());

    var receipt = buyRes.getData();
    assertEquals(1, receipt.trades().size());
    assertEquals("5.00", receipt.sharesCost());

    // Menash paid $5.00, Avrum received $5.00
    assertEquals(0, initialMenashBal.subtract(new BigDecimal("5.00")).compareTo(menash.getLedger().getBalance()));
    assertEquals(0, initialAvrumBal.add(new BigDecimal("5.00")).compareTo(avrum.getLedger().getBalance()));

    // Order book remaining ask should now be 90 shares @ 0.50
    var detail = catalog.getEvent("2").getData();
    var obArg = detail.orderBooks().get(0);
    assertEquals(1, obArg.orders().size());
    assertEquals(90, obArg.orders().get(0).quantity());
  }

  @Test
  public void testBuyRestingInLadderWhenNoMatchingAsk() {
    catalog.openEvent("2");
    avrumAsks100At50();

    // Menash places BUY order at 0.40 (below MM ask of 0.50)
    var buyRes =
        guessMarket.placeOrder(
            "Menash", "2", "2:0", "BUY", new BigDecimal("0.40"), 20);
    assertTrue(buyRes.isSuccess());

    var receipt = buyRes.getData();
    // No immediate trades executed
    assertEquals(0, receipt.trades().size());

    // Order book should now have a BID and an ASK
    var detail = catalog.getEvent("2").getData();
    var obArg = detail.orderBooks().get(0);
    assertEquals("$0.40", obArg.bestBid());
    assertEquals("$0.50", obArg.bestAsk());
    assertEquals("$0.10", obArg.spread());
    assertEquals(2, obArg.orders().size());

    var bidOrder = obArg.orders().stream().filter(o -> "BID".equals(o.side())).findFirst().orElseThrow();
    assertEquals("Menash", bidOrder.user());
    assertEquals(20, bidOrder.quantity());
    assertEquals("$0.40", bidOrder.price());
  }

  @Test
  public void testSellMatchingRestingBid() {
    catalog.openEvent("2");

    // 1. Menash places a resting bid: BUY 15 @ 0.45
    var bidRes =
        guessMarket.placeOrder(
            "Menash", "2", "2:0", "BUY", new BigDecimal("0.45"), 15);
    assertTrue(bidRes.isSuccess());

    // 2. Avrum (who holds initial 100 shares of Argentina) sells 10 shares @ 0.45
    var initialAvrumBal = userRepo.get("Avrum").orElseThrow().getLedger().getBalance();
    var initialMenashBal = userRepo.get("Menash").orElseThrow().getLedger().getBalance();

    var sellRes =
        guessMarket.placeOrder(
            "Avrum", "2", "2:0", "SELL", new BigDecimal("0.45"), 10);
    assertTrue(sellRes.isSuccess(), "Sell order should succeed: " + sellRes.getMessage());

    var receipt = sellRes.getData();
    assertEquals(1, receipt.trades().size());
    // 10 shares @ 0.45 = 4.50
    assertEquals("4.50", receipt.sharesCost());

    // Avrum received 4.50, Menash paid 4.50
    var currentAvrumBal = userRepo.get("Avrum").orElseThrow().getLedger().getBalance();
    var currentMenashBal = userRepo.get("Menash").orElseThrow().getLedger().getBalance();
    assertEquals(0, initialAvrumBal.add(new BigDecimal("4.50")).compareTo(currentAvrumBal));
    assertEquals(0, initialMenashBal.subtract(new BigDecimal("4.50")).compareTo(currentMenashBal));

    // Remaining resting bid should have 5 shares left
    var detail = catalog.getEvent("2").getData();
    var obArg = detail.orderBooks().get(0);
    var remainingBid = obArg.orders().stream().filter(o -> "BID".equals(o.side())).findFirst().orElseThrow();
    assertEquals(5, remainingBid.quantity());
  }

  @Test
  public void testSellRestingInLadder() {
    catalog.openEvent("2");
    avrumAsks100At50();

    // Menash first buys 10 shares @ 0.50 from Avrum
    guessMarket.placeOrder("Menash", "2", "2:0", "BUY", new BigDecimal("0.50"), 10);

    // Menash now owns 10 shares. Menash places a SELL order for 5 shares @ 0.60 (higher than existing ask 0.50)
    var sellRes =
        guessMarket.placeOrder(
            "Menash", "2", "2:0", "SELL", new BigDecimal("0.60"), 5);
    assertTrue(sellRes.isSuccess());

    var detail = catalog.getEvent("2").getData();
    var obArg = detail.orderBooks().get(0);

    // The asks should contain Avrum's 90 @ 0.50 and Menash's 5 @ 0.60
    var menashAsk =
        obArg.orders().stream()
            .filter(o -> "Menash".equals(o.user()) && "ASK".equals(o.side()))
            .findFirst()
            .orElse(null);
    assertNotNull(menashAsk);
    assertEquals(5, menashAsk.quantity());
    assertEquals("$0.60", menashAsk.price());
  }

  @Test
  public void testRiskEngineBlocksUnauthorizedSell() {
    catalog.openEvent("2");

    // Menash currently holds 0 shares of Argentina. Attempting to sell must be rejected by risk engine.
    var sellRes =
        guessMarket.placeOrder(
            "Menash", "2", "2:0", "SELL", new BigDecimal("0.50"), 5);
    assertFalse(sellRes.isSuccess(), "Sell should be rejected when user holds insufficient shares");
    assertTrue(sellRes.getMessage().contains("Insufficient shares"));
  }

  @Test
  public void testRiskEngineBlocksInsufficientFundsBuy() {
    catalog.openEvent("2");

    // Menash initial cash is 100. Attempting to buy 500 shares @ 0.50 ($250) must fail.
    var buyRes =
        guessMarket.placeOrder(
            "Menash", "2", "2:0", "BUY", new BigDecimal("0.50"), 500);
    assertFalse(buyRes.isSuccess(), "Buy should be rejected when user has insufficient funds");
    assertTrue(buyRes.getMessage().contains("Insufficient balance"));
  }

  @Test
  public void testRestingOrdersReserveCashAndShares() {
    catalog.openEvent("2");

    // Menash has $100: a resting $90 bid leaves only $10 for anything else.
    assertTrue(guessMarket.placeOrder("Menash", "2", "2:0", "BUY", new BigDecimal("0.60"), 150).isSuccess());
    var overBudget = guessMarket.placeOrder("Menash", "2", "2:1", "BUY", new BigDecimal("0.60"), 20);
    assertFalse(overBudget.isSuccess());
    assertTrue(overBudget.getMessage().contains("Insufficient balance"));

    // Avrum holds 100 Argentina: 60 already offered leaves 40 to offer again.
    assertTrue(guessMarket.placeOrder("Avrum", "2", "2:0", "SELL", new BigDecimal("0.70"), 60).isSuccess());
    var overSold = guessMarket.placeOrder("Avrum", "2", "2:0", "SELL", new BigDecimal("0.80"), 50);
    assertFalse(overSold.isSuccess());
    assertTrue(overSold.getMessage().contains("Insufficient shares"));
  }

  @Test
  public void testNoSelfTrade() {
    catalog.openEvent("2");
    assertTrue(guessMarket.placeOrder("Avrum", "2", "2:0", "SELL", new BigDecimal("0.55"), 10).isSuccess());
    var res = guessMarket.placeOrder("Avrum", "2", "2:0", "BUY", new BigDecimal("0.60"), 10);
    assertTrue(res.isSuccess());
    assertEquals(0, res.getData().trades().size());
    assertEquals(2, catalog.getEvent("2").getData().orderBooks().get(0).orders().size());
  }

  @Test
  public void testOrderBookParticipantsUpdatingOnTrades() {
    // 1. Initial draft: participants contains Avrum with 0 shares, $0.00 value
    var draftDetail = catalog.getEvent("2").getData();
    assertNotNull(draftDetail.participants());
    assertEquals(1, draftDetail.participants().size());
    var draftAvrum = draftDetail.participants().get(0);
    assertEquals("Avrum", draftAvrum.user());
    assertEquals("MM", draftAvrum.tag());
    assertEquals(0, draftAvrum.yes());
    assertEquals(0, draftAvrum.no());
    assertEquals("$0.00", draftAvrum.value());

    // 2. Open event: Avrum minted 100 YES, 100 NO, value $100.00 (100*0.50 + 100*0.50)
    catalog.openEvent("2");
    var openDetail = catalog.getEvent("2").getData();
    assertEquals(1, openDetail.participants().size());
    var openAvrum = openDetail.participants().get(0);
    assertEquals("Avrum", openAvrum.user());
    assertEquals("MM", openAvrum.tag());
    assertEquals(100, openAvrum.yes());
    assertEquals(100, openAvrum.no());
    assertEquals("$100.00", openAvrum.value());

    // 3. Avrum quotes, Menash buys 10 YES shares (Argentina) @ 0.50
    avrumAsks100At50();
    var buyRes =
        guessMarket.placeOrder("Menash", "2", "2:0", "BUY", new BigDecimal("0.50"), 10);
    assertTrue(buyRes.isSuccess());

    var afterBuyDetail = catalog.getEvent("2").getData();
    assertEquals(2, afterBuyDetail.participants().size());

    var avrumAfterBuy =
        afterBuyDetail.participants().stream()
            .filter(p -> "Avrum".equals(p.user()))
            .findFirst()
            .orElseThrow();
    assertEquals("MM", avrumAfterBuy.tag());
    assertEquals(90, avrumAfterBuy.yes());
    assertEquals(100, avrumAfterBuy.no());
    assertEquals("$95.00", avrumAfterBuy.value());

    var menashAfterBuy =
        afterBuyDetail.participants().stream()
            .filter(p -> "Menash".equals(p.user()))
            .findFirst()
            .orElseThrow();
    assertEquals("", menashAfterBuy.tag());
    assertEquals(10, menashAfterBuy.yes());
    assertEquals(0, menashAfterBuy.no());
    assertEquals("$5.00", menashAfterBuy.value());

    // 4. Avrum places a resting BID for 10 @ 0.40 (below 0.50 ask), and Menash sells 4 YES shares @ 0.40
    var avrumBid =
        guessMarket.placeOrder("Avrum", "2", "2:0", "BUY", new BigDecimal("0.40"), 10);
    assertTrue(avrumBid.isSuccess());
    var menashSell =
        guessMarket.placeOrder("Menash", "2", "2:0", "SELL", new BigDecimal("0.40"), 4);
    assertTrue(menashSell.isSuccess());

    var afterSellDetail = catalog.getEvent("2").getData();
    var avrumAfterSell =
        afterSellDetail.participants().stream()
            .filter(p -> "Avrum".equals(p.user()))
            .findFirst()
            .orElseThrow();
    assertEquals(94, avrumAfterSell.yes());
    assertEquals(100, avrumAfterSell.no());
    assertEquals("$92.30", avrumAfterSell.value());

    var menashAfterSell =
        afterSellDetail.participants().stream()
            .filter(p -> "Menash".equals(p.user()))
            .findFirst()
            .orElseThrow();
    assertEquals(6, menashAfterSell.yes());
    assertEquals(0, menashAfterSell.no());
    assertEquals("$2.70", menashAfterSell.value());
  }

  @Test
  public void testSellWalksBidsAndLastTradeIsLastFill() {
    catalog.openEvent("2");
    avrumAsks100At50();
    guessMarket.placeOrder("Tikva", "2", "2:0", "BUY", new BigDecimal("0.50"), 100); // Tikva owns the YES
    guessMarket.placeOrder("Menash", "2", "2:0", "BUY", new BigDecimal("0.45"), 20);
    guessMarket.placeOrder("Avrum", "2", "2:0", "BUY", new BigDecimal("0.44"), 15);

    var res = guessMarket.placeOrder("Tikva", "2", "2:0", "SELL", new BigDecimal("0.40"), 30);
    assertTrue(res.isSuccess(), res.getMessage());
    assertEquals(2, res.getData().trades().size());
    assertEquals("13.40", res.getData().sharesCost()); // 20*0.45 + 10*0.44

    var ob = (OrderBookTradingMechanism) eventRepo.get("2").orElseThrow().getMechanism();
    assertEquals(5, ob.getBids().get(0).get(0).getQuantity());
    assertEquals("0.44", ob.getLastTradePrice(0).toPlainString()); // last fill, not the 0.4467 average
  }

  @Test
  public void testPriceMustBeStrictlyInsideZeroAndD() {
    catalog.openEvent("2");
    for (var price : new String[] {"1.00", "0.00"}) {
      var res = guessMarket.placeOrder("Menash", "2", "2:0", "BUY", new BigDecimal(price), 1);
      assertFalse(res.isSuccess());
      assertEquals("Price must be between $0.01 and $0.99.", res.getMessage());
    }
  }

  @Test
  public void testResolutionCancelsRestingOrdersAndPaysHolders() {
    catalog.openEvent("2");
    avrumAsks100At50();
    guessMarket.placeOrder("Menash", "2", "2:0", "BUY", new BigDecimal("0.50"), 20);
    guessMarket.placeOrder("Tikva", "2", "2:0", "BUY", new BigDecimal("0.40"), 10);
    // Menash resells 5 to Tikva: only Tikva should be paid for those.
    guessMarket.placeOrder("Menash", "2", "2:0", "SELL", new BigDecimal("0.40"), 5);

    var menash = userRepo.get("Menash").orElseThrow();
    var menashBal = menash.getLedger().getBalance();
    assertTrue(guessMarket.settleEvent("Avrum", "2", "2:0").isSuccess());

    for (var book : catalog.getEvent("2").getData().orderBooks()) {
      assertTrue(book.orders().isEmpty());
    }
    // 15 shares held * $1, less 15% on-close commission.
    assertEquals(0, menashBal.add(new BigDecimal("12.75")).compareTo(menash.getLedger().getBalance()));
    // Pool held exactly the 100 minted pairs, and all 100 winning shares were paid out.
    assertEquals(0, eventRepo.get("2").orElseThrow().getLedger().getBalance().signum());
  }
}
