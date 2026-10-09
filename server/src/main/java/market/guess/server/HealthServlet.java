package market.guess.server;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/health")
public final class HealthServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var engine = ServerEngine.from(getServletContext());
    if (engine == null) {
      Json.send(res, HttpServletResponse.SC_SERVICE_UNAVAILABLE, Map.of("status", "starting"));
      return;
    }
    Json.send(
        res,
        HttpServletResponse.SC_OK,
        Map.of(
            "status", "ok",
            "events", engine.events().getAll().size(),
            "users", engine.users().getAll().size()));
  }
}
