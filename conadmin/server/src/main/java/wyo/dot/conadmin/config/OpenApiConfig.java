package wyo.dot.conadmin.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import java.util.ArrayList;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import wyo.dot.conadmin.security.ApiAuthorizationRules;

@Configuration(proxyBeanMethods = false)
@OpenAPIDefinition(
    info =
        @Info(
            title = "ConAdmin API",
            version = "v1",
            description =
                "Manages construction projects for the Wyoming Department of Transportation."),
    servers = @Server(url = "/", description = "The server hosting this API"))
@SecurityScheme(
    name = OpenApiConfig.EDITOR_SESSION_SECURITY_SCHEME,
    type = SecuritySchemeType.APIKEY,
    in = SecuritySchemeIn.COOKIE,
    paramName = "JSESSIONID",
    description =
        "Server-side session established by OIDC login. Protected operations require the EDITOR "
            + "role. Before an unsafe request, obtain a CSRF token from /api/auth/csrf and "
            + "send its token value using the returned headerName.")
@SecurityScheme(
    name = OpenApiConfig.CSRF_TOKEN_SECURITY_SCHEME,
    type = SecuritySchemeType.APIKEY,
    in = SecuritySchemeIn.HEADER,
    paramName = "X-CSRF-TOKEN",
    description = "CSRF token obtained from /api/auth/csrf. Required for state changing requests")
public class OpenApiConfig {

  public static final String EDITOR_SESSION_SECURITY_SCHEME = "editorSession";
  public static final String CSRF_TOKEN_SECURITY_SCHEME = "csrfToken";

  /**
   * Documents the logout endpoint supplied by Spring Security's {@code LogoutFilter}. Springdoc
   * cannot discover filter-provided endpoints by scanning MVC controllers.
   *
   * @see <a
   *     href="https://docs.spring.io/spring-security/reference/servlet/authentication/logout.html">Spring
   *     Security logout documentation</a>
   */
  @Bean
  OpenApiCustomizer springSecurityLogoutEndpoint() {
    return openApi -> {
      openApi.path(
          "/logout",
          new PathItem()
              .post(
                  new Operation()
                      .operationId("logout")
                      .summary("Log out of the current session")
                      .description(
                          "Ends the current server-side session. The generated client supplies "
                              + "the CSRF token through its request middleware.")
                      .tags(List.of("auth-session-controller"))
                      .responses(
                          new ApiResponses()
                              .addApiResponse(
                                  "204", new ApiResponse().description("Logged out")))));

      openApi
          .getPaths()
          .forEach(
              (path, pathItem) ->
                  pathItem
                      .readOperationsMap()
                      .forEach(
                          (method, operation) -> {
                            if (ApiAuthorizationRules.requiresEditorRole(
                                HttpMethod.valueOf(method.name()), path)) {
                              requireSecurityScheme(operation, EDITOR_SESSION_SECURITY_SCHEME);
                            }
                            if (requiresCsrf(method)) {
                              requireSecurityScheme(operation, CSRF_TOKEN_SECURITY_SCHEME);
                            }
                          }));
    };
  }

  private static boolean requiresCsrf(PathItem.HttpMethod method) {
    return switch (method) {
      case POST, PUT, PATCH, DELETE -> true;
      default -> false;
    };
  }

  private static void requireSecurityScheme(Operation operation, String securityScheme) {
    List<SecurityRequirement> requirements = operation.getSecurity();
    if (requirements == null || requirements.isEmpty()) {
      operation.setSecurity(
          new ArrayList<>(List.of(new SecurityRequirement().addList(securityScheme))));
      return;
    }

    requirements.forEach(requirement -> requirement.addList(securityScheme));
  }
}
