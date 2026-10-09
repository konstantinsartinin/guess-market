package market.guess.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoginTest {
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

  @Test
  void nameIsHeldByOneSessionUntilLogout() throws Exception {
    var alice = TestServer.client();
    var res = server.post(alice, "/login", "username", "  Ann ");
    assertEquals(200, res.statusCode(), res.body());
    assertTrue(res.body().contains("\"username\":\"Ann\""), res.body());

    var impostor = TestServer.client();
    var taken = server.post(impostor, "/login", "username", "ann");
    assertEquals(409, taken.statusCode());
    assertTrue(taken.body().contains("NAME_TAKEN"), taken.body());

    assertEquals(200, server.post(alice, "/login", "username", "Ann").statusCode());

    assertEquals(200, server.post(alice, "/logout").statusCode());
    var back = server.post(impostor, "/login", "username", "ann");
    assertEquals(200, back.statusCode(), back.body());
    assertTrue(back.body().contains("\"username\":\"Ann\""), back.body());
  }

  @Test
  void switchingNameFreesThePreviousOne() throws Exception {
    var client = TestServer.client();
    assertEquals(200, server.post(client, "/login", "username", "Ben").statusCode());
    assertEquals(200, server.post(client, "/login", "username", "Bob").statusCode());
    assertEquals(200, server.post(TestServer.client(), "/login", "username", "Ben").statusCode());
  }

  @Test
  void rejectsBlankNames() throws Exception {
    var res = server.post(TestServer.client(), "/login", "username", "   ");
    assertEquals(400, res.statusCode());
    assertTrue(res.body().contains("INVALID_USERNAME"), res.body());
    assertEquals(400, server.post(TestServer.client(), "/login").statusCode());
  }

  @Test
  void loginRegistersAnAccount() throws Exception {
    server.post(TestServer.client(), "/login", "username", "Cleo");
    var health = server.get(TestServer.client(), "/health");
    assertTrue(health.body().matches(".*\"users\":[1-9].*"), health.body());
  }

  @Test
  void logoutWithoutSessionIsHarmless() throws Exception {
    assertEquals(200, server.post(TestServer.client(), "/logout").statusCode());
  }
}
