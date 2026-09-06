package market.guess.service.catalog.infrastructure.adapter;

import java.time.Instant;
import market.guess.model.ledger.LedgerDTO;
import market.guess.model.ledger.LedgerEntryDTO;
import market.guess.service.helpers.InstantOptions;
import market.guess.service.ledger.Ledger;
import market.guess.service.ledger.LedgerEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface LedgerMapper {
  LedgerDTO ledgerToLedgerDTO(Ledger ledger);

  @Mapping(target = "seq", source = "id")
  @Mapping(target = "at", source = "time")
  LedgerEntryDTO ledgerEntryToLedgerEntryDTO(LedgerEntry entry);

  default String instantToDisplay(Instant time) {
    return time == null ? null : InstantOptions.humanize(time);
  }
}
