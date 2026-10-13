package market.guess.ui.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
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
      maya.startPolling(heard::countDown);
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
  void anUnreachableServerIsAFailedResultNotAnException() {
    try (var nobody = new ServerClient("http://localhost:1/api")) {
      assertFalse(nobody.login("Zed").isSuccess());
      assertFalse(nobody.pull());
    }
  }
}
