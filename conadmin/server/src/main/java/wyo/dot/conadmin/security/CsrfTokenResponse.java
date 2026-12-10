package wyo.dot.conadmin.security;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.security.web.csrf.CsrfToken;

public record CsrfTokenResponse(
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String headerName,
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String parameterName,
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String token) {

  static CsrfTokenResponse from(CsrfToken csrfToken) {
    return new CsrfTokenResponse(
        csrfToken.getHeaderName(), csrfToken.getParameterName(), csrfToken.getToken());
  }
}
