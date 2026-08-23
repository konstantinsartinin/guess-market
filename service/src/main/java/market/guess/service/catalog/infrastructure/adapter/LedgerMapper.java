package market.guess.service.catalog.infrastructure.adapter;

import market.guess.model.ledger.LedgerDTO;
import market.guess.service.ledger.Ledger;
import org.mapstruct.Mapper;

@Mapper
public interface LedgerMapper {
  LedgerDTO ledgerToLedgerDTO(Ledger ledger);
}
