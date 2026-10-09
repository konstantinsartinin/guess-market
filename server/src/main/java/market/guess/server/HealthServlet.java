package market.guess.server;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/health")
public final class HealthServlet extends HttpServlet {
  private static final Gson GSON = new Gson();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var engine = ServerEngine.from(getServletContext());
    res.setContentType("application/json");
    res.setCharacterEncoding("UTF-8");
    if (engine == null) {
      res.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
      GSON.toJson(Map.of("status", "starting"), res.getWriter());
      return;
    }
    GSON.toJson(
        Map.of(
            "status", "ok",
            "events", engine.events().getAll().size(),
            "users", engine.users().getAll().size()),
        res.getWriter());
  }
}
