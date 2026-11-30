package wyo.dot.conadmin.security;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import java.util.List;
import java.util.Objects;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthSessionController {

  private static final String LOGIN_URL = "/oauth2/authorization/oidc";

  /**
   * Returns the CSRF token that the SPA sends with unsafe requests.
   *
   * @see <a
   *     href="https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html#csrf-integration-mobile">Spring
   *     Security CSRF endpoint pattern</a>
   */
  @GetMapping(value = "/csrf", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Get a CSRF token",
      description =
          "Returns the CSRF token for the current browser. Send its token value using the returned"
              + " headerName on authenticated state-changing requests.",
      operationId = "getCsrfToken")
  CsrfTokenResponse csrf(@Parameter(hidden = true) CsrfToken csrfToken) {
    return CsrfTokenResponse.from(csrfToken);
  }

  @GetMapping("/session")
  @Operation(
      summary = "Get the current authentication session",
      description =
          "Reports the browser's server-side session state. OIDC tokens are never returned.",
      operationId = "getAuthSession")
  AuthSession session(Authentication authentication) {
    if (authentication == null || !(authentication.getPrincipal() instanceof OidcUser user)) {
      return new AuthSession(false, null, List.of(), LOGIN_URL);
    }

    List<AppRole> roles =
        authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .map(AppRole::fromAuthority)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

    return new AuthSession(true, displayName(user), roles, null);
  }

  private String displayName(OidcUser user) {
    for (String claim : List.of("name", "preferred_username", "email")) {
      Object value = user.getClaim(claim);
      if (value instanceof String text && !text.isBlank()) {
        return text;
      }
    }
    return user.getName();
  }
}
