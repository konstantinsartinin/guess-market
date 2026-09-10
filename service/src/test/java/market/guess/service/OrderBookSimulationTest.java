package market.guess.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import market.guess.model.event.CommissionTiming;
import market.guess.model.event.CreateEventRequest;
import market.guess.model.event.MechanismType;
import market.guess.model.market.OrderBookDTO;
import market.guess.model.market.PurchaseReceiptDTO;
import market.guess.service.catalog.LocalCatalogContext;
import market.guess.service.catalog.infrastructure.MarketContext;
import market.guess.service.catalog.infrastructure.mapper.v2.EventMapperV2;
import market.guess.service.catalog.infrastructure.provider.v2.XMLLoaderV2;
import market.guess.service.catalog.infrastructure.provider.v2.XMLValidatorV2;
import market.guess.service.catalog.infrastructure.repository.InMemoryEventRepository;
import market.guess.service.catalog.infrastructure.repository.InMemoryUserRepository;
import market.guess.service.domain.Event;
import market.guess.service.domain.User;
import market.guess.service.fulfillment.LocalFulfillmentContext;
import market.guess.service.ledger.LedgerContext;
import market.guess.service.matching.LocalMatchingEngine;
import market.guess.service.mechanism.OrderBookTradingMechanism;
import market.guess.service.mechanism.OrderBookTradingMechanism.RestingOrder;
import market.guess.service.risk.LocalRiskEngine;
import market.guess.service.settlement.LocalSettlementContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Replays the "Will it rain tomorrow?" order-book walkthrough (clob_simulation.html) step by step,
 * once per commission timing, checking books, holdings, the pool and every trader's cash.
 */
public class OrderBookSimulationTest {
  private static final int YES = 0;
  private static final int NO = 1;

  private InMemoryEventRepository eventRepo;
  private InMemoryUserRepository userRepo;
  private LocalCatalogContext catalog;
  private LocalGuessMarketContext market;

  @BeforeEach
  public void setUp() {
    eventRepo = new InMemoryEventRepository();
    userRepo = new InMemoryUserRepository();
    var context = new MarketContext(eventRepo, userRepo);
    var loader = new XMLLoaderV2(eventRepo, userRepo, new EventMapperV2(), new XMLValidatorV2());
    catalog = new LocalCatalogContext(loader, context, eventRepo);
    var ledger = new LedgerContext(userRepo, java.time.Clock.systemUTC());
    market =
        new LocalGuessMarketContext(
            context,
            new LocalRiskEngine(eventRepo),
            new LocalMatchingEngine(java.time.Clock.systemUTC()),
            new LocalFulfillmentContext(ledger),
            new LocalSettlementContext(ledger));

    userRepo.add(new User("Zoe", 500));
    userRepo.add(new User("Alice", 200));
    userRepo.add(new User("Bob", 200));
    userRepo.add(new User("Carol", 200));
  }

  @ParameterizedTest(name = "commission {0}")
  @EnumSource(value = CommissionTiming.class, names = {"ON_PURCHASE", "ON_CLOSE"})
  public void willItRainTomorrow(CommissionTiming timing) {
    boolean onPurchase = timing == CommissionTiming.ON_PURCHASE;
    var created =
        catalog.createEvent(
            new CreateEventRequest(
                "Will it rain tomorrow?", "", MechanismType.ORDER_BOOK, 1, timing, "Zoe",
                null, BigDecimal.ONE, List.of("YES", "NO"), true));
    assertTrue(created.isSuccess(), created.getMessage());

    // 1. Market opens. 2. Zoe mints the first pairs: $100 into the pool, 100 YES + 100 NO, no quotes.
    assertTrue(catalog.openEvent("1").isSuccess());
    assertCash("Zoe", "400.00");
    assertPool("100.00");
    assertHolds("Zoe", 100, 100);
    assertBook(YES, List.of(), List.of());
    assertBook(NO, List.of(), List.of());

    // 3. Bob bids on YES. 4. Carol bids on YES too.
    place("Bob", "YES", "BUY", "0.50", 20);
    place("Carol", "YES", "BUY", "0.48", 15);
    // 5. Zoe quotes a YES ask. 6. Zoe adds a deeper ask.
    place("Zoe", "YES", "SELL", "0.58", 25);
    assertEquals("$0.08", orderBook(YES).spread());
    assertEquals("0.54", book().prices()[YES].toPlainString()); // mid-price
    place("Zoe", "YES", "SELL", "0.65", 15);
    assertBook(YES, List.of("Bob 20@0.50", "Carol 15@0.48"), List.of("Zoe 25@0.58", "Zoe 15@0.65"));

    // 7. Alice's order arrives. 8. Matched: a resale — Zoe is paid, the pool doesn't move.
    var receipt = place("Alice", "YES", "BUY", "0.58", 25);
    assertEquals("14.50", receipt.sharesCost());
    assertCash("Alice", onPurchase ? "185.36" : "185.50"); // 1% of 14.50 = 0.145 -> 0.14
    assertCash("Zoe", onPurchase ? "414.64" : "414.50");
    assertPool("100.00");
    assertBook(YES, List.of("Bob 20@0.50", "Carol 15@0.48"), List.of("Zoe 15@0.65"));
    assertEquals("$0.15", orderBook(YES).spread()); // the cheap level is gone, spread widens
    assertEquals("0.58", lastTrade(YES));

    // 9. Zoe quotes a NO ask. 10. Bob's order arrives. 11. Matched: a partial fill of Zoe's 50.
    place("Zoe", "NO", "SELL", "0.45", 50);
    receipt = place("Bob", "NO", "BUY", "0.45", 25);
    assertEquals("11.25", receipt.sharesCost());
    assertBook(NO, List.of(), List.of("Zoe 25@0.45"));
    assertCash("Bob", onPurchase ? "188.64" : "188.75");
    assertEquals("0.45", lastTrade(NO));

    // 12. Zoe's order arrives: sell 30 YES at 0.45 or better.
    // 13. Matched: 20 at Bob's 0.50, then 10 at Carol's 0.48. (Self-trade prevention keeps it
    // from merging against Zoe's own NO ask, which would otherwise pay 0.55.)
    receipt = place("Zoe", "YES", "SELL", "0.45", 30);
    assertEquals(2, receipt.trades().size());
    assertEquals("14.80", receipt.sharesCost());
    assertBook(YES, List.of("Carol 5@0.48"), List.of("Zoe 15@0.65"));
    assertEquals("0.48", lastTrade(YES));
    assertCash("Zoe", onPurchase ? "440.95" : "440.55");
    assertCash("Bob", onPurchase ? "178.54" : "178.75");
    assertCash("Carol", onPurchase ? "195.15" : "195.20");
    assertHolds("Zoe", 45, 75);

    // 14. Carol bids on NO below Zoe's 0.45 ask, so it rests.
    place("Carol", "NO", "BUY", "0.42", 35);
    assertBook(NO, List.of("Carol 35@0.42"), List.of("Zoe 25@0.45"));

    // 15. Alice's order arrives: buy 40 YES at 0.62. No ask is that cheap, but 0.62 + 0.42 >= $1.
    // 16. Matched: a peer-to-peer mint of min(40, 35) = 35 pairs. Carol pays her 0.42, Alice the
    // remaining 0.58, both into the pool; Alice's other 5 rest at her own price.
    receipt = place("Alice", "YES", "BUY", "0.62", 40);
    assertEquals("35.00", receipt.sharesCost());
    assertPool("135.00");
    assertBook(YES, List.of("Alice 5@0.62", "Carol 5@0.48"), List.of("Zoe 15@0.65"));
    assertBook(NO, List.of(), List.of("Zoe 25@0.45"));
    assertEquals("0.58", lastTrade(YES));
    assertEquals("0.42", lastTrade(NO));
    assertHolds("Alice", 60, 0);
    assertHolds("Carol", 10, 35);
    assertCash("Alice", onPurchase ? "164.86" : "165.20");
    assertCash("Carol", onPurchase ? "180.30" : "180.50");

    // 17. An order gets rejected before it reaches the book.
    var rejected = market.placeOrder("Bob", "1", "YES", "BUY", new BigDecimal("1.05"), 10);
    assertFalse(rejected.isSuccess());
    assertEquals("Price must be between $0.01 and $0.99.", rejected.getMessage());
    assertBook(YES, List.of("Alice 5@0.62", "Carol 5@0.48"), List.of("Zoe 15@0.65"));

    // 18. Bob asks 0.15 for his 25 NO. The walkthrough predates merging and leaves this unmatched,
    // but 0.15 + Zoe's 0.65 YES ask <= $1, so 15 pairs merge back into the pool: Zoe is paid her
    // 0.65, Bob the remaining 0.35. His other 10 NO rest, still with no buyer.
    receipt = place("Bob", "NO", "SELL", "0.15", 25);
    assertEquals("15.00", receipt.sharesCost()); // 15*0.35 + 15*0.65
    assertPool("120.00");
    assertBook(YES, List.of("Alice 5@0.62", "Carol 5@0.48"), List.of());
    assertBook(NO, List.of(), List.of("Bob 10@0.15", "Zoe 25@0.45"));
    assertHolds("Zoe", 30, 75);
    assertHolds("Bob", 20, 10);
    assertCash("Bob", onPurchase ? "183.79" : "184.00");
    assertCash("Zoe", onPurchase ? "451.05" : "450.30");

    // 19. Resolution: YES wins. Each of the 120 YES shares pays $1 (less 1% on close, to Zoe),
    // every resting order is cancelled and the pool is emptied.
    assertTrue(market.settleEvent("Zoe", "1", "YES").isSuccess());
    assertPool("0.00");
    assertBook(YES, List.of(), List.of());
    assertBook(NO, List.of(), List.of());
    assertCash("Zoe", onPurchase ? "481.05" : "481.20");
    assertCash("Alice", onPurchase ? "224.86" : "224.60");
    assertCash("Bob", onPurchase ? "203.79" : "203.80");
    assertCash("Carol", onPurchase ? "190.30" : "190.40");
    assertEquals(onPurchase ? "0.75" : "1.20", event().getCommission().toPlainString());

    // Money is conserved: commission only moves cash to Zoe sooner or later.
    var total =
        userRepo.getAll().stream()
            .map(u -> u.getLedger().getBalance())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    assertEquals("1100.00", money(total));
  }

  private PurchaseReceiptDTO place(String user, String option, String side, String price, long qty) {
    var res = market.placeOrder(user, "1", option, side, new BigDecimal(price), qty);
    assertTrue(res.isSuccess(), user + " " + side + " " + qty + " " + option + " @ " + price + ": " + res.getMessage());
    return res.getData();
  }

  private Event event() {
    return eventRepo.get("1").orElseThrow();
  }

  private OrderBookTradingMechanism book() {
    return (OrderBookTradingMechanism) event().getMechanism();
  }

  private OrderBookDTO orderBook(int option) {
    return catalog.getEvent("1").getData().orderBooks().get(option);
  }

  private String lastTrade(int option) {
    return book().getLastTradePrice(option).toPlainString();
  }

  private void assertBook(int option, List<String> bids, List<String> asks) {
    assertEquals(bids, levels(book().getBids().get(option)), "bids");
    assertEquals(asks, levels(book().getAsks().get(option)), "asks");
  }

  private static List<String> levels(List<RestingOrder> orders) {
    return orders.stream()
        .map(o -> o.getUser() + " " + o.getQuantity() + "@" + o.getPrice().toPlainString())
        .toList();
  }

  private void assertCash(String user, String expected) {
    assertEquals(expected, money(userRepo.get(user).orElseThrow().getLedger().getBalance()), user + " cash");
  }

  private void assertPool(String expected) {
    assertEquals(expected, money(event().getLedger().getBalance()), "pool");
  }

  private void assertHolds(String user, long yes, long no) {
    assertEquals(yes, event().getSharesHeldBy(user, "YES"), user + " YES");
    assertEquals(no, event().getSharesHeldBy(user, "NO"), user + " NO");
  }

  private static String money(BigDecimal value) {
    return value.setScale(2, RoundingMode.HALF_EVEN).toPlainString();
  }
}
