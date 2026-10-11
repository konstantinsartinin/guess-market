package market.guess.server;

import static market.guess.server.EventsTest.loggedIn;
import static market.guess.server.EventsTest.upload;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SyncTest {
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

  private static JsonObject sync(HttpClient client, long since) throws Exception {
    var res = server.get(client, "/sync?since=" + since);
    assertEquals(200, res.statusCode(), res.body());
    return JsonParser.parseString(res.body()).getAsJsonObject();
  }

  @Test
  void pollsAreCheapUntilSomethingChanges() throws Exception {
    var pia = loggedIn(server, "Pia");
    var first = sync(pia, -1);
    assertTrue(first.get("changed").getAsBoolean());
    assertTrue(first.has("events") && first.has("users"), first.toString());
    assertEquals("Pia", first.getAsJsonObject("account").get("owner").getAsString());
    var version = first.get("version").getAsLong();

    var idle = sync(pia, version);
    assertFalse(idle.get("changed").getAsBoolean());
    assertFalse(idle.has("events"), "an unchanged poll should not carry data");

    var quinn = loggedIn(server, "Quinn");
    server.post(quinn, "/user/deposit", "amount", "42");
    assertEquals(200, upload(server, quinn, "small.xml").statusCode());

    var after = sync(pia, version);
    assertTrue(after.get("changed").getAsBoolean());
    assertNotEquals(version, after.get("version").getAsLong());
    assertTrue(after.toString().contains("Mujtaba is Dead"), after.toString());
    assertTrue(after.toString().contains("\"balance\":\"42.00\""), after.toString());
  }

  @Test
  void preflightsDoNotBumpTheVersion() throws Exception {
    var client = loggedIn(server, "Ray");
    var version = sync(client, -1).get("version").getAsLong();
    client.send(
        server
            .request("/sync")
            .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
            .header("Origin", "http://localhost:5173")
            .build(),
        HttpResponse.BodyHandlers.discarding());
    assertFalse(sync(client, version).get("changed").getAsBoolean());
  }

  @Test
  void requiresLogin() throws Exception {
    assertEquals(401, server.get(TestServer.client(), "/sync?since=0").statusCode());
  }
}
