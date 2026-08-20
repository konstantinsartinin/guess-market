package market.guess.service.catalog.infrastructure.mapper.v2;

import market.guess.api.AccountDTO;
import market.guess.service.ledger.Ledger;
import org.mapstruct.Mapper;

@Mapper
public interface LedgerMapper {

  AccountDTO ledgerToLedgerDTO(Ledger account);
}
