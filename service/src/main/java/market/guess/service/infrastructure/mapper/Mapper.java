package market.guess.service.infrastructure.mapper;

public interface Mapper<TModel, TDomain> {
  TDomain toDomain(TModel source);
}
