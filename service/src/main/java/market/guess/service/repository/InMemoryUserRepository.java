package market.guess.service.repository;

import java.math.BigDecimal;
import market.guess.service.domain.User;

public final class InMemoryUserRepository implements UserRepository {

  @Override
  public User getUser(String name) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'getUser'");
  }

  @Override
  public void addUser(String name, BigDecimal initialBalance) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'addUser'");
  }
}
