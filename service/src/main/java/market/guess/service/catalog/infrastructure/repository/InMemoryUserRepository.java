package market.guess.service.catalog.infrastructure.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import market.guess.service.domain.User;

public final class InMemoryUserRepository implements UserRepository {
  private final List<User> users = new ArrayList<>();

  @Override
  public User add(User element) {
    users.add(element);
    return element;
  }

  @Override
  public Optional<User> get(String id) {
    return users.stream().filter(u -> u.getName().equalsIgnoreCase(id)).findFirst();
  }

  @Override
  public List<User> getAll() {
    return Collections.unmodifiableList(users);
  }

  @Override
  public void clear() {
    users.clear();
  }
}
