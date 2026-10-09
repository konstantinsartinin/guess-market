package market.guess.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import market.guess.model.ledger.LedgerType;
import market.guess.service.catalog.infrastructure.repository.InMemoryUserRepository;
import market.guess.service.domain.User;
import market.guess.service.ledger.LedgerContext;
import market.guess.service.ledger.LocalAccountContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DepositTest {
  private InMemoryUserRepository userRepo;
  private LocalAccountContext accounts;

  @BeforeEach
  void setUp() {
    userRepo = new InMemoryUserRepository();
    userRepo.add(new User("alice", 100));
    accounts = new LocalAccountContext(userRepo, new LedgerContext(userRepo, Clock.systemUTC()));
  }

  @Test
  void depositCreditsBalanceAndRecordsEntry() {
    var res = accounts.deposit("Alice", "250.5");
    assertTrue(res.isSuccess(), res.getDetails());
    assertEquals("350.50", res.getData().balance());

    var entry = res.getData().entries().getLast();
    assertEquals(LedgerType.DEPOSIT, entry.type());
    assertEquals("250.50", entry.amount());
    assertEquals("350.50", entry.balanceAfter());
  }

  @Test
  void depositUnblocksNegativeAccount() {
    var ledger = new LedgerContext(userRepo, Clock.systemUTC());
    ledger.debit("alice", LedgerType.COMMISSION, new java.math.BigDecimal("150"), "fee");
    assertTrue(userRepo.get("alice").orElseThrow().isBlocked());

    accounts.deposit("alice", "60");
    assertFalse(userRepo.get("alice").orElseThrow().isBlocked());
  }

  @Test
  void rejectsInvalidDeposits() {
    for (var bad : new String[] {"0", "-5", "abc", "", "1.005", null}) {
      var res = accounts.deposit("alice", bad);
      assertFalse(res.isSuccess(), "should reject: " + bad);
      assertEquals("INVALID_AMOUNT", res.getMessage());
    }
    assertEquals("ACCOUNT_NOT_FOUND", accounts.deposit("nobody", "10").getMessage());
    assertEquals("100.00", accounts.getAccount("alice").getData().balance());
    assertTrue(accounts.getAccount("alice").getData().entries().isEmpty());
  }
}
