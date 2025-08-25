package io.github.miguelarmasabt.error.helper;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@RequestScoped
public class LocaleResolver {

  private final Locale defaultLocale;
  private final Set<Locale> supportedLocales;

  @Context
  HttpHeaders httpHeaders;

  @Inject
  public LocaleResolver(@ConfigProperty(name = "quarkus.default-locale", defaultValue = "en") Locale defaultLocale,
                        @ConfigProperty(name = "quarkus.locales") Set<Locale> supportedLocales) {
    this.defaultLocale = defaultLocale;
    this.supportedLocales = Set.copyOf(new HashSet<>(supportedLocales));
  }

  public Locale resolve() {
    return Optional.of(httpHeaders)
        .map(HttpHeaders::getAcceptableLanguages)
        .filter(languages -> !languages.isEmpty())
        .map(List::getFirst)
        .orElseGet(() -> Optional.ofNullable(defaultLocale)
            .filter(supportedLocales::contains)
            .orElse(defaultLocale));
  }
}
