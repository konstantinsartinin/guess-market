package market.guess.server;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.apache.tomcat.util.scan.StandardJarScanner;

public final class TestServer implements AutoCloseable {
  private final Tomcat tomcat;
  private final StandardContext ctx;
  public final String api;

  public TestServer(Path base) throws Exception {
    tomcat = new Tomcat();
    tomcat.setBaseDir(base.toString());
    tomcat.setPort(0);
    tomcat.getConnector();

    var docBase = Files.createDirectories(base.resolve("webapp"));
    ctx = (StandardContext) tomcat.addWebapp("/guess-market", docBase.toString());
    ctx.setParentClassLoader(TestServer.class.getClassLoader());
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

  Path tempDir() {
    return Path.of(ctx.getWorkPath());
  }

  public static HttpClient client() {
    return HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
  }

  HttpRequest.Builder request(String path) {
    return HttpRequest.newBuilder(URI.create(api + path));
  }

  HttpResponse<String> get(HttpClient client, String path) throws Exception {
    return client.send(request(path).build(), HttpResponse.BodyHandlers.ofString());
  }

  HttpResponse<String> post(HttpClient client, String path, String... fields) throws Exception {
    var form = new StringBuilder();
    for (var i = 0; i < fields.length; i += 2) {
      if (!form.isEmpty()) form.append('&');
      form.append(fields[i])
          .append('=')
          .append(URLEncoder.encode(fields[i + 1], StandardCharsets.UTF_8));
    }
    var req =
        request(path)
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(form.toString()))
            .build();
    return client.send(req, HttpResponse.BodyHandlers.ofString());
  }

  @Override
  public void close() throws Exception {
    tomcat.stop();
    tomcat.destroy();
  }
}
