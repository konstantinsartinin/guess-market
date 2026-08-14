package market.guess.service.repository;

import java.math.BigDecimal;
import market.guess.service.domain.User;

public interface UserRepository {

  User getUser(String name);

  void addUser(String name, BigDecimal initialBalance);
}
