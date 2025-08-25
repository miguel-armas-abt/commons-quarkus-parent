package io.github.miguelarmasabt.validations;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@ApplicationScoped
@RequiredArgsConstructor
public class BodyConstraintValidator {

  private final Validator validator;

  public <T> Uni<T> validateAndGet(T body) {
    Set<ConstraintViolation<T>> violations = validator.validate(body);
    if (!violations.isEmpty()) {
      return Uni.createFrom().failure(new ConstraintViolationException(violations));
    }
    return Uni.createFrom().item(body);
  }

  public <T> boolean isValid(T body) {
    return validator.validate(body).isEmpty();
  }
}
