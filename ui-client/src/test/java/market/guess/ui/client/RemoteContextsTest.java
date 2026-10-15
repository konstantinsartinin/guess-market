package market.guess.ui.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import market.guess.model.event.EventStatus;
import market.guess.server.TestServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RemoteContextsTest {
  @TempDir static Path base;
  static TestServer server;

  @BeforeAll
  static void start() throws Exception {
    server = new TestServer(base);
  }

  @AfterAll
  static void stop() throws Exception {
    server.close();
  }

  @Test
  void twoClientsShareOneMarket() throws Exception {
    try (var maya = new ServerClient(server.api);
        var tom = new ServerClient(server.api);
        var impostor = new ServerClient(server.api)) {
      assertEquals("Maya", maya.login("Maya").getData());
      assertEquals("Tom", tom.login("Tom").getData());
      var taken = impostor.login("maya");
      assertFalse(taken.isSuccess());
      assertTrue(taken.getMessage().contains("already in use"), taken.getMessage());

      var catalog = new RemoteCatalogContext(maya);
      var accounts = new RemoteAccountContext(maya);

      var loaded = catalog.loadEvents(Path.of("test-data/ex-3/small.xml"));
      assertTrue(loaded.isSuccess(), loaded.getMessage());
      assertEquals(1, loaded.getData().eventsLoaded());
      var event = catalog.getAllEvents().getData().get(0);
      assertEquals("Mujtaba is Dead", event.name());
      assertEquals("Maya", event.marketMaker());
      assertTrue(catalog.getEvent(event.key()).isSuccess());

      var broke = catalog.openEvent(event.key());
      assertFalse(broke.isSuccess());
      assertFalse(catalog.loadEvents(Path.of("test-data/ex-3/small.xml")).isSuccess());

      assertTrue(accounts.deposit("Maya", "1000").isSuccess());
      assertEquals("Maya", accounts.getAllAccounts().getData().get(0).owner());
      var opened = catalog.openEvent(event.key());
      assertTrue(opened.isSuccess(), opened.getMessage());
      assertEquals(EventStatus.ACTIVE, catalog.getEvent(event.key()).getData().summary().status());

      assertTrue(tom.pull());
      assertFalse(tom.pull());
      var tomMarket = new RemoteGuessMarketContext(tom);
      assertTrue(new RemoteAccountContext(tom).deposit("Tom", "500").isSuccess());

      maya.pull();
      var heard = new CountDownLatch(1);
      maya.startPolling(heard::countDown, said -> {});
      var bought =
          tomMarket.placeOrder("Tom", event.key(), event.key() + ":0", "BUY", BigDecimal.ONE, 10);
      assertTrue(bought.isSuccess(), bought.getMessage());
      assertTrue(heard.await(5, TimeUnit.SECONDS), "the poller should report the change");
      assertFalse(catalog.getEvent(event.key()).getData().history().isEmpty());

      var tomAsMayaSeesHim = accounts.getAccount("Tom").getData();
      assertTrue(tomAsMayaSeesHim.entries().isEmpty());

      maya.logout();
      assertTrue(impostor.login("maya").isSuccess());
    }
  }

  @Test
  void aWholeEventLifecycleConservesMoney() throws Exception {
    var traders = List.of("Uri", "Vered", "Wim", "Xena");
    var clients = new ArrayList<ServerClient>();
    try (var ora = new ServerClient(server.api)) {
      ora.login("Ora");
      var catalog = new RemoteCatalogContext(ora);
      var loaded = catalog.loadEvents(Path.of("test-data/ex-3/multiple.xml"));
      assertEquals(3, loaded.getData().eventsLoaded());
      var key =
          catalog.getAllEvents().getData().stream()
              .filter(e -> e.name().equals("Will it rain tomorrow ?"))
              .findFirst()
              .orElseThrow()
              .key();
      new RemoteAccountContext(ora).deposit("Ora", "1000");
      assertTrue(catalog.openEvent(key).isSuccess());

      for (var name : traders) {
        var c = new ServerClient(server.api);
        clients.add(c);
        c.login(name);
        new RemoteAccountContext(c).deposit(name, "100");
      }
      var pool = Executors.newFixedThreadPool(traders.size());
      var orders = new ArrayList<Future<Boolean>>();
      for (var c : clients) {
        orders.add(
            pool.submit(
                () ->
                    new RemoteGuessMarketContext(c)
                        .placeOrder("", key, key + ":0", "BUY", BigDecimal.ONE, 5)
                        .isSuccess()));
      }
      for (var order : orders) {
        assertTrue(order.get(10, TimeUnit.SECONDS));
      }
      pool.shutdown();

      var beforePayout = balance(clients.get(0), "Uri");
      var settled = new RemoteGuessMarketContext(ora).settleEvent("Ora", key, key + ":0");
      assertTrue(settled.isSuccess(), settled.getMessage());
      assertEquals(EventStatus.SETTLED, catalog.getEvent(key).getData().summary().status());
      assertEquals("0.00", catalog.getEvent(key).getData().summary().accountBalance());

      assertEquals(new BigDecimal("4.50"), balance(clients.get(0), "Uri").subtract(beforePayout));

      var total = balance(ora, "Ora");
      for (var i = 0; i < traders.size(); i++) {
        total = total.add(balance(clients.get(i), traders.get(i)));
      }
      assertEquals(new BigDecimal("1400.00"), total);
    } finally {
      clients.forEach(ServerClient::close);
    }
  }

  private static BigDecimal balance(ServerClient client, String name) {
    client.pull();
    return new BigDecimal(new RemoteAccountContext(client).getAccount(name).getData().balance());
  }

  @Test
  void chatReachesEveryoneOnceAndLeavesTheMarketAlone() {
    try (var yael = new ServerClient(server.api);
        var zohar = new ServerClient(server.api)) {
      yael.login("Yael");
      zohar.login("Zohar");
      zohar.pullChat(); // whatever other tests said
      zohar.pull();

      var hello = "שלום, anyone trading?";
      assertTrue(yael.say(hello).isSuccess());
      assertFalse(yael.say("   ").isSuccess());

      var heard = zohar.pullChat();
      assertEquals(1, heard.size());
      assertEquals("Yael", heard.get(0).sender());
      assertEquals(hello, heard.get(0).text());
      assertTrue(zohar.pullChat().isEmpty(), "a message is delivered once");
      assertFalse(zohar.pull(), "chat must not look like a market change");
    }
  }

  @Test
  void anUnreachableServerIsAFailedResultNotAnException() {
    try (var nobody = new ServerClient("http://localhost:1/api")) {
      assertFalse(nobody.login("Zed").isSuccess());
      assertFalse(nobody.pull());
    }
  }
}
