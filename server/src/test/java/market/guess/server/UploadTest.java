package market.guess.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.FileSystems;
import java.nio.file.StandardWatchEventKinds;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UploadTest {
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

  private static HttpClient loggedIn(String name) throws Exception {
    var client = TestServer.client();
    assertEquals(200, server.post(client, "/login", "username", name).statusCode());
    return client;
  }

  private static HttpResponse<String> upload(HttpClient client, String fileName, byte[] content)
      throws Exception {
    var boundary = "gm-test-boundary";
    var body = new ByteArrayOutputStream();
    body.writeBytes(
        ("--"
                + boundary
                + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\""
                + fileName
                + "\"\r\nContent-Type: application/xml\r\n\r\n")
            .getBytes(StandardCharsets.UTF_8));
    body.writeBytes(content);
    body.writeBytes(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
    var req =
        server
            .request("/upload")
            .header("Content-Type", "multipart/form-data; boundary=" + boundary)
            .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
            .build();
    return client.send(req, HttpResponse.BodyHandlers.ofString());
  }

  private static byte[] sample(String name) throws Exception {
    return Files.readAllBytes(Path.of("test-data/ex-3", name));
  }


  private static int eventCount() throws Exception {
    var body = server.get(TestServer.client(), "/health").body();
    return Integer.parseInt(body.replaceAll(".*\"events\":([0-9]+).*", "$1"));
  }

  @Test
  void uploadsAccumulateWithUploaderAsMarketMaker() throws Exception {
    var startCount = eventCount();
    var dana = loggedIn("Dana");
    var first = upload(dana, "small.xml", sample("small.xml"));
    assertEquals(200, first.statusCode(), first.body());
    assertTrue(first.body().contains("\"eventsLoaded\":1"), first.body());

    var eli = loggedIn("Eli");
    var second = upload(eli, "multiple.xml", sample("multiple.xml"));
    assertEquals(200, second.statusCode(), second.body());
    assertTrue(second.body().contains("\"eventsLoaded\":3"), second.body());

    assertEquals(startCount + 4, eventCount());

    var again = upload(eli, "small.xml", sample("small.xml"));
    assertEquals(400, again.statusCode());
    assertTrue(again.body().contains("NAME_TAKEN"), again.body());
    assertTrue(again.body().contains("Mujtaba is Dead"), again.body());
  }

  @Test
  void uploadNeverTouchesTheDisk() throws Exception {
    var client = loggedIn("Fay");
    var padding = "<!--" + "x".repeat((int) UploadServlet.MAX_BYTES - 4096) + "-->";
    var xml =
        new String(sample("small.xml"), StandardCharsets.UTF_8)
            .replace("Mujtaba is Dead", "Big Upload")
            .replace("<GM-events>", padding + "<GM-events>");

    try (var watch = FileSystems.getDefault().newWatchService()) {
      server.tempDir().register(watch, StandardWatchEventKinds.ENTRY_CREATE);
      var res = upload(client, "big.xml", xml.getBytes(StandardCharsets.UTF_8));
      assertEquals(200, res.statusCode(), res.body());
      var key = watch.poll(1, TimeUnit.SECONDS);
      assertNull(key == null ? null : key.pollEvents(), "upload wrote to " + server.tempDir());
    }
  }

  @Test
  void rejectsAnonymousOversizedAndEmptyUploads() throws Exception {
    var anon = upload(TestServer.client(), "small.xml", sample("small.xml"));
    assertEquals(401, anon.statusCode());

    var client = loggedIn("Gil");
    var huge = upload(client, "huge.xml", new byte[(int) UploadServlet.MAX_BYTES + 1]);
    assertEquals(413, huge.statusCode(), huge.body());

    var notMultipart = server.post(client, "/upload", "file", "<Guess-Market/>");
    assertEquals(400, notMultipart.statusCode());
    assertTrue(notMultipart.body().contains("NOT_MULTIPART"), notMultipart.body());

    var malformed = upload(client, "bad.xml", "<Guess-Market>".getBytes(StandardCharsets.UTF_8));
    assertEquals(400, malformed.statusCode());
    assertTrue(malformed.body().contains("XML_PARSE_ERROR"), malformed.body());
  }

  @Test
  void refusesFilesNotNamedXml() throws Exception {
    var client = loggedIn("Hila");
    var before = eventCount();
    var txt = upload(client, "small.txt", sample("small.xml"));
    assertEquals(400, txt.statusCode(), txt.body());
    assertTrue(txt.body().contains("NOT_XML"), txt.body());
    assertEquals(before, eventCount());
  }
}
