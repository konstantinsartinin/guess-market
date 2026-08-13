package market.guess.service.repository;

import market.guess.service.domain.User;

public interface UserRepository {

  User getUser(String name);
}
