package market.guess.service.catalog.infrastructure.adapter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import market.guess.model.ledger.LedgerDTO;
import market.guess.model.ledger.LedgerEntryDTO;
import market.guess.model.ledger.LedgerType;
import market.guess.service.ledger.Ledger;
import market.guess.service.ledger.LedgerEntry;
import org.junit.Test;
import org.mapstruct.factory.Mappers;

public class LedgerMapperTest {

  private final LedgerMapper mapper = Mappers.getMapper(LedgerMapper.class);

  @Test
  public void nullLedgerMapsToNull() {
    assertNull(mapper.ledgerToLedgerDTO(null));
  }

  @Test
  public void mapsOwnerAndBalanceAsStrings() {
    Ledger ledger = new Ledger("alice", new BigDecimal("100"));

    LedgerDTO dto = mapper.ledgerToLedgerDTO(ledger);

    assertEquals("alice", dto.owner());
    assertEquals("100.00", dto.balance());
  }

  @Test
  public void emptyEntriesMapToEmptyList() {
    Ledger ledger = new Ledger("alice", new BigDecimal("0"));

    LedgerDTO dto = mapper.ledgerToLedgerDTO(ledger);

    assertTrue(dto.entries().isEmpty());
  }

  @Test
  public void mapsEntryFieldsInOrder() {
    Ledger ledger = new Ledger("bob", new BigDecimal("0"));
    ledger.record(
        new LedgerEntry(
            1,
            Instant.parse("2026-01-01T00:00:00Z"),
            LedgerType.DEPOSIT,
            new BigDecimal("50.00"),
            new BigDecimal("50.00"),
            "first"));
    ledger.record(
        new LedgerEntry(
            2,
            Instant.parse("2026-01-02T00:00:00Z"),
            LedgerType.PURCHASE,
            new BigDecimal("-20.00"),
            new BigDecimal("30.00"),
            "second"));

    List<LedgerEntryDTO> entries = mapper.ledgerToLedgerDTO(ledger).entries();

    assertEquals(2, entries.size());
    LedgerEntryDTO first = entries.get(0);
    assertEquals(LedgerType.DEPOSIT, first.type());
    assertEquals("50.00", first.amount());
    assertEquals("50.00", first.balanceAfter());
    assertEquals("first", first.note());
    LedgerEntryDTO second = entries.get(1);
    assertEquals(LedgerType.PURCHASE, second.type());
    assertEquals("-20.00", second.amount());
    assertEquals("30.00", second.balanceAfter());
    assertEquals("second", second.note());
  }

  @Test
  public void nullAmountAndBalanceAfterMapToNullStrings() {
    Ledger ledger = new Ledger("carol", new BigDecimal("0"));
    ledger.record(new LedgerEntry(1, Instant.now(), LedgerType.REFUND, null, null, null));

    LedgerEntryDTO entry = mapper.ledgerToLedgerDTO(ledger).entries().get(0);

    assertNull(entry.amount());
    assertNull(entry.balanceAfter());
  }

  /**
   * LedgerEntry.id/time and Ledger's account-blocked state have no matching AccountDTO/
   * LedgerEntryDTO source property, so MapStruct leaves them at their Java defaults. This pins that
   * known gap; once the mapper is taught to fill seq/at/blocked, update these assertions instead of
   * deleting them.
   */
  @Test
  public void unmappedTargetPropertiesFallBackToDefaults() {
    Ledger ledger = new Ledger("dave", new BigDecimal("0"));
    ledger.record(
        new LedgerEntry(
            7, Instant.now(), LedgerType.COMMISSION, BigDecimal.ONE, BigDecimal.ONE, "n"));

    LedgerDTO dto = mapper.ledgerToLedgerDTO(ledger);

    assertFalse(dto.blocked());
    LedgerEntryDTO entry = dto.entries().get(0);
    assertEquals(0L, entry.seq());
    assertNull(entry.at());
  }
}
