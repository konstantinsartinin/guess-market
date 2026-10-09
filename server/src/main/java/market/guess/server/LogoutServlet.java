package market.guess.server;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/** POST /api/logout. Ending the session frees the name through {@link EngineBootstrap}. */
@WebServlet("/api/logout")
public final class LogoutServlet extends HttpServlet {
  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var session = req.getSession(false);
    if (session != null) {
      session.invalidate();
    }
    Json.send(res, HttpServletResponse.SC_OK, Map.of("loggedOut", true));
  }
}
