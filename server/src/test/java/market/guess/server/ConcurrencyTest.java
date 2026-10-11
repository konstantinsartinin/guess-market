package market.guess.server;

import static market.guess.server.EventsTest.loggedIn;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConcurrencyTest {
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
  void concurrentDepositsAndPollsLoseNothing() throws Exception {
    var owner = loggedIn(server, "Rich");
    var poller = loggedIn(server, "Polly");
    int writers = 8, depositsEach = 25;

    var jobs = new ArrayList<Callable<Integer>>();
    for (int w = 0; w < writers; w++) {
      jobs.add(
          () -> {
            for (int i = 0; i < depositsEach; i++) {
              var res = server.post(owner, "/user/deposit", "amount", "1");
              if (res.statusCode() != 200) return res.statusCode();
            }
            return 200;
          });
      jobs.add(
          () -> {
            for (int i = 0; i < depositsEach; i++) {
              for (var path : new String[] {"/users", "/events", "/user/account"}) {
                var res = server.get(poller, path);
                if (res.statusCode() != 200) return res.statusCode();
              }
              var newcomer = TestServer.client();
              var res = server.post(newcomer, "/login", "username", "u-" + UUID.randomUUID());
              if (res.statusCode() != 200) return res.statusCode();
            }
            return 200;
          });
    }

    try (var pool = Executors.newFixedThreadPool(jobs.size())) {
      for (var done : pool.invokeAll(jobs)) {
        assertEquals(200, done.get(), "a concurrent request failed");
      }
    }

    var account = JsonParser.parseString(server.get(owner, "/user/account").body());
    var balance = new BigDecimal(account.getAsJsonObject().get("balance").getAsString());
    assertEquals(new BigDecimal(writers * depositsEach).setScale(2), balance);
    assertEquals(
        writers * depositsEach, account.getAsJsonObject().get("entries").getAsJsonArray().size());
  }
}
