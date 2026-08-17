package market.guess.service.catalog.infrastructure.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T> {
  T add(T element);

  Optional<T> get(String id);

  List<T> getAll();

  void clear();
}
