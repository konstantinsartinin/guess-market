package market.guess.service.catalog.infrastructure.mapper;

public interface Mapper<TModel, TDomain> {
  TDomain toDomain(TModel source);
}
