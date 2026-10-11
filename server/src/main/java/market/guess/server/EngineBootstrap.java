package market.guess.server;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.time.Clock;

@WebListener
public final class EngineBootstrap implements ServletContextListener, HttpSessionListener {
  @Override
  public void contextInitialized(ServletContextEvent sce) {
    ServerEngine.install(sce.getServletContext(), new ServerEngine(Clock.systemUTC()));
  }

  @Override
  public void sessionDestroyed(HttpSessionEvent se) {
    var engine = ServerEngine.from(se.getSession().getServletContext());
    if (engine != null) {
      engine.sessions().release(se.getSession());
      engine.changed(); // a timed-out user shows as offline to everyone else
    }
  }
}
