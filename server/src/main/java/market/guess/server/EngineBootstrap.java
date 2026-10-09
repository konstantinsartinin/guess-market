package market.guess.server;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.time.Clock;

@WebListener
public final class EngineBootstrap implements ServletContextListener {
  @Override
  public void contextInitialized(ServletContextEvent sce) {
    ServerEngine.install(sce.getServletContext(), new ServerEngine(Clock.systemUTC()));
  }
}
