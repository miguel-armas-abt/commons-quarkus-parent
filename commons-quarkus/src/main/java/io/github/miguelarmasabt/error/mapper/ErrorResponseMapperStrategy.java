package io.github.miguelarmasabt.error.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ErrorResponseMapperStrategy {

  private final List<ErrorResponseMapper> strategies;

  public ErrorResponseMapperStrategy(Instance<ErrorResponseMapper> strategyInstances) {
    this.strategies = strategyInstances.stream().toList();
  }

  public Optional<ErrorResponseMapper> selectStrategy(Throwable throwable) {
    return strategies.stream()
        .filter(strategy -> strategy.support(throwable))
        .findFirst();
  }
}
