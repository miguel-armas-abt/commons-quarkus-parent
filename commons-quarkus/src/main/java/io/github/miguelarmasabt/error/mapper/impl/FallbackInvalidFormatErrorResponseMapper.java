package io.github.miguelarmasabt.error.mapper.impl;

import io.github.miguelarmasabt.error.helper.ConfiguredMessageResolver;
import io.github.miguelarmasabt.error.mapper.ErrorResponseMapper;
import io.github.miguelarmasabt.properties.ConfigurationBaseProperties;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/**
 * Maps {@link NumberFormatException} to {@code 400 Bad Request} while generated OpenAPI resources still rely on numeric parsing failures instead of Bean Validation.
 * This mapper can be removed once the Apicurio OpenAPI Generator emits the required {@code @Valid} annotations automatically.
 */
@ApplicationScoped
@RequiredArgsConstructor
public class FallbackInvalidFormatErrorResponseMapper implements ErrorResponseMapper {

  public static final String INVALID_FORMAT_NUMBER = "invalid_format_number";

  private final ConfigurationBaseProperties properties;
  private final ConfiguredMessageResolver configuredMessageResolver;

  @Override
  public boolean support(Throwable throwable) {
    return throwable instanceof NumberFormatException;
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
  public Optional<String> selectCode(Throwable throwable) {
    return Optional.of(INVALID_FORMAT_NUMBER);
  }

  @Override
  public Response.Status selectStatus(Throwable throwable) {
    return Response.Status.BAD_REQUEST;
  }
}
