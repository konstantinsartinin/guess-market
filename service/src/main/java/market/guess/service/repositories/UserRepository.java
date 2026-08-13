package market.guess.service.repositories;

import market.guess.service.domain.User;

public interface UserRepository {

  User getUser(String name);
}
