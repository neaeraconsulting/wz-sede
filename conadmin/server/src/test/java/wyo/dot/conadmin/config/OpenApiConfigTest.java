package wyo.dot.conadmin.config;

import static org.assertj.core.api.Assertions.assertThat;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OpenApiConfigTest {

  @Test
  void documentsSecurityFromTheApiAuthorizationPolicy() {
    Operation publicRead = new Operation();
    Operation protectedWrite = new Operation();
    Operation nonApiWrite = new Operation();
    OpenAPI openApi =
        new OpenAPI()
            .paths(
                new Paths()
                    .addPathItem(
                        "/api/projects", new PathItem().get(publicRead).post(protectedWrite))
                    .addPathItem("/health-action", new PathItem().post(nonApiWrite)));

    new OpenApiConfig().springSecurityLogoutEndpoint().customise(openApi);

    assertThat(publicRead.getSecurity()).isNullOrEmpty();
    assertThat(protectedWrite.getSecurity()).hasSize(1);
    assertThat(protectedWrite.getSecurity().getFirst().keySet())
        .isEqualTo(
            Set.of(
                OpenApiConfig.EDITOR_SESSION_SECURITY_SCHEME,
                OpenApiConfig.CSRF_TOKEN_SECURITY_SCHEME));
    assertThat(nonApiWrite.getSecurity().getFirst().keySet())
        .containsExactly(OpenApiConfig.CSRF_TOKEN_SECURITY_SCHEME);
    assertThat(openApi.getPaths().get("/logout").getPost().getSecurity().getFirst().keySet())
        .containsExactly(OpenApiConfig.CSRF_TOKEN_SECURITY_SCHEME);
  }
}
