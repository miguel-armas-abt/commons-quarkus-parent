package io.github.miguelarmasabt.error.mapper.impl;

import io.github.miguelarmasabt.error.helper.ConfiguredMessageResolver;
import io.github.miguelarmasabt.error.mapper.ErrorResponseMapper;
import io.github.miguelarmasabt.properties.ConfigurationBaseProperties;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;

/**
 * Maps {@link IllegalArgumentException} to {@code 400 Bad Request} while generated OpenAPI resources still rely on numeric parsing failures instead of Bean Validation.
 * This mapper can be removed once the Apicurio OpenAPI Generator emits the required {@code @Valid} annotations automatically.
 */
@ApplicationScoped
@RequiredArgsConstructor
public class FallbackFormatEnumErrorResponseMapper implements ErrorResponseMapper {

  public static final String INVALID_FORMAT_ENUM = "invalid_format_enum";

  private final ConfigurationBaseProperties properties;
  private final ConfiguredMessageResolver configuredMessageResolver;

  @Override
  public boolean support(Throwable throwable) {
    if (throwable instanceof IllegalArgumentException exception) {
      return Arrays.stream(exception.getStackTrace())
          .anyMatch(traceElement -> "valueOf".equals(traceElement.getMethodName())
              && "Enum.java".equals(traceElement.getFileName()));
    }
    return Boolean.FALSE;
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
    return Optional.of(INVALID_FORMAT_ENUM);
  }

  @Override
  public Response.Status selectStatus(Throwable throwable) {
    return Response.Status.BAD_REQUEST;
  }
}
