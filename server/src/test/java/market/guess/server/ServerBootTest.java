package market.guess.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ServerBootTest {
  private static final String ORIGIN = "http://localhost:5173";

  @TempDir static Path base;
  private static TestServer server;

  @BeforeAll
  static void start() throws Exception {
    server = new TestServer(base);
  }

  @AfterAll
  static void stop() throws Exception {
    server.close();
  }

  private static HttpResponse<String> send(HttpRequest.Builder req) throws Exception {
    return TestServer.client().send(req.build(), HttpResponse.BodyHandlers.ofString());
  }

  @Test
  void healthReportsEmptyMarket() throws Exception {
    var res = send(server.request("/health"));
    assertEquals(200, res.statusCode());
    assertTrue(res.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
    assertTrue(res.body().contains("\"status\":\"ok\""), res.body());
    assertTrue(res.body().contains("\"events\":0"), res.body());
  }

  @Test
  void preflightAllowsCredentialedCrossOriginCalls() throws Exception {
    var res =
        send(
            server
                .request("/health")
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                .header("Origin", ORIGIN)
                .header("Access-Control-Request-Method", "POST"));
    assertEquals(204, res.statusCode());
    assertEquals(ORIGIN, res.headers().firstValue("Access-Control-Allow-Origin").orElse(null));
    assertEquals("true", res.headers().firstValue("Access-Control-Allow-Credentials").orElse(null));
    assertTrue(res.headers().firstValue("Access-Control-Allow-Methods").orElse("").contains("POST"));
  }

  @Test
  void corsHeadersOnlyForCrossOriginRequests() throws Exception {
    var cross = send(server.request("/health").header("Origin", ORIGIN));
    assertEquals(ORIGIN, cross.headers().firstValue("Access-Control-Allow-Origin").orElse(null));

    var same = send(server.request("/health"));
    assertNull(same.headers().firstValue("Access-Control-Allow-Origin").orElse(null));
    assertFalse(same.body().isEmpty());
  }
}
