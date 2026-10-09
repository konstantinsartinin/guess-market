package market.guess.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.apache.tomcat.util.scan.StandardJarScanner;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ServerBootTest {
  private static final String ORIGIN = "http://localhost:5173";
  private static final HttpClient HTTP = HttpClient.newHttpClient();

  @TempDir static Path base;
  private static Tomcat tomcat;
  private static String api;

  @BeforeAll
  static void start() throws Exception {
    tomcat = new Tomcat();
    tomcat.setBaseDir(base.toString());
    tomcat.setPort(0);
    tomcat.getConnector();

    var docBase = Files.createDirectories(base.resolve("webapp"));
    var ctx = tomcat.addWebapp("/guess-market", docBase.toString());
    ctx.setParentClassLoader(ServerBootTest.class.getClassLoader());
    ((StandardJarScanner) ctx.getJarScanner()).setScanClassPath(false);
    var resources = new StandardRoot(ctx);
    resources.addPreResources(
        new DirResourceSet(
            resources,
            "/WEB-INF/classes",
            Path.of("build/classes/server").toAbsolutePath().toString(),
            "/"));
    ctx.setResources(resources);

    tomcat.start();
    api = "http://localhost:" + tomcat.getConnector().getLocalPort() + "/guess-market/api";
  }

  @AfterAll
  static void stop() throws Exception {
    tomcat.stop();
    tomcat.destroy();
  }

  private static HttpResponse<String> send(HttpRequest.Builder req) throws Exception {
    return HTTP.send(req.build(), HttpResponse.BodyHandlers.ofString());
  }

  @Test
  void healthReportsEmptyMarket() throws Exception {
    var res = send(HttpRequest.newBuilder(URI.create(api + "/health")));
    assertEquals(200, res.statusCode());
    assertTrue(res.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
    assertTrue(res.body().contains("\"status\":\"ok\""), res.body());
    assertTrue(res.body().contains("\"events\":0"), res.body());
  }

  @Test
  void preflightAllowsCredentialedCrossOriginCalls() throws Exception {
    var res =
        send(
            HttpRequest.newBuilder(URI.create(api + "/health"))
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
    var cross = send(HttpRequest.newBuilder(URI.create(api + "/health")).header("Origin", ORIGIN));
    assertEquals(ORIGIN, cross.headers().firstValue("Access-Control-Allow-Origin").orElse(null));

    var same = send(HttpRequest.newBuilder(URI.create(api + "/health")));
    assertNull(same.headers().firstValue("Access-Control-Allow-Origin").orElse(null));
    assertFalse(same.body().isEmpty());
  }
}
