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
    var held = "GET".equals(req.getMethod()) ? lock.readLock() : lock.writeLock();
    held.lock();
    try {
      chain.doFilter(req, res);
    } finally {
      held.unlock();
    }
  }
}
