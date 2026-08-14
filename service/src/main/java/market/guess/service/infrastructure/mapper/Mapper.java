package market.guess.service.infrastructure.mapper;

public interface Mapper<TDomain, TModel> {
  TDomain toDomain(TModel source);
}
