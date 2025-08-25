package io.github.miguelarmasabt.error.mapper.impl;

import io.github.miguelarmasabt.error.helper.ConfiguredMessageResolver;
import io.github.miguelarmasabt.error.mapper.ErrorResponseMapper;
import io.github.miguelarmasabt.properties.ConfigurationBaseProperties;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import static io.github.miguelarmasabt.constants.Strings.COLON;
import static io.github.miguelarmasabt.constants.Strings.SEMI_COLON;
import static io.github.miguelarmasabt.constants.Strings.SPACE;

@ApplicationScoped
@RequiredArgsConstructor
public class InvalidFieldErrorResponseMapper implements ErrorResponseMapper {

  public static final String INVALID_FIELD = "invalid_field";

  private final ConfigurationBaseProperties properties;
  private final ConfiguredMessageResolver configuredMessageResolver;

  @Override
  public boolean support(Throwable throwable) {
    return throwable instanceof ConstraintViolationException;
  }

  @Override
  public ConfigurationBaseProperties properties() {
    return properties;
  }

  @Override
  public ConfiguredMessageResolver configuredMessageResolver() {
    return configuredMessageResolver;
  }

  @Override
  public Response.Status selectStatus(Throwable throwable) {
    return Response.Status.BAD_REQUEST;
  }

  @Override
  public Optional<String> selectCode(Throwable throwable) {
    return Optional.of(INVALID_FIELD);
  }

  @Override
  public Optional<String> selectMessage(Throwable throwable, Locale locale) {
    ConstraintViolationException exception = (ConstraintViolationException) throwable;

    return Optional.of(exception.getConstraintViolations().stream()
            .map(this::formatViolation)
            .sorted(Comparator.naturalOrder())
            .collect(Collectors.joining(SEMI_COLON + SPACE)))
        .filter(message -> !message.isBlank())
        .or(() -> configuredMessageResolver.resolve(INVALID_FIELD, locale))
        .map(selectedMessage -> this.mapMessage(selectedMessage, true, locale));
  }

  private String formatViolation(ConstraintViolation<?> violation) {
    return fieldName(violation)
        .map(fieldName -> fieldName + COLON + SPACE + violation.getMessage())
        .orElseGet(violation::getMessage);
  }

  private Optional<String> fieldName(ConstraintViolation<?> violation) {
    List<Path.Node> nodes = new ArrayList<>();
    violation.getPropertyPath().forEach(nodes::add);

    if (nodes.isEmpty())
      return Optional.empty();

    for (int index = nodes.size() - 1; index >= 0; index--) {
      Path.Node node = nodes.get(index);
      if (isDisplayable(node)) {
        return Optional.of(node.getName());
      }
    }

    return Optional.empty();
  }

  private boolean isDisplayable(Path.Node node) {
    if (isTechnicalNode(node.getKind()))
      return false;

    return Optional.ofNullable(node.getName())
        .map(String::trim)
        .filter(name -> !name.isBlank())
        .filter(name -> !name.startsWith("<"))
        .isPresent();
  }

  private boolean isTechnicalNode(ElementKind kind) {
    return ElementKind.METHOD.equals(kind)
        || ElementKind.CONSTRUCTOR.equals(kind)
        || ElementKind.RETURN_VALUE.equals(kind)
        || ElementKind.CROSS_PARAMETER.equals(kind);
  }
}
