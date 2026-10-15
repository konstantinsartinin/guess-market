package market.guess.server;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@WebFilter("/api/*")
public final class EngineLockFilter extends HttpFilter {
  private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

  @Override
  protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws IOException, ServletException {
    if (req.getCharacterEncoding() == null) {
      req.setCharacterEncoding("UTF-8");
    }
    var method = req.getMethod();
    var write = !"GET".equals(method) && !"HEAD".equals(method) && !"OPTIONS".equals(method);
    var held = write ? lock.writeLock() : lock.readLock();
    held.lock();
    try {
      chain.doFilter(req, res);
      if (write && !"/api/chat".equals(req.getServletPath())) {
        ServerEngine.from(getServletContext()).changed();
      }
    } finally {
      held.unlock();
    }
  }
}
