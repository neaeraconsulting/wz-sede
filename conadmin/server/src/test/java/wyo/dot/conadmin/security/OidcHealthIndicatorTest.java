package wyo.dot.conadmin.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class OidcHealthIndicatorTest {
  private static final URI ISSUER_URI = URI.create("https://issuer.test/realms/conadmin/");
  private static final String DISCOVERY_URI =
      "https://issuer.test/realms/conadmin/.well-known/openid-configuration";

  private MockRestServiceServer server;
  private OidcHealthIndicator indicator;

  @BeforeEach
  void setUp() {
    var restClientBuilder = RestClient.builder();
    server = MockRestServiceServer.bindTo(restClientBuilder).build();
    indicator = new OidcHealthIndicator(ISSUER_URI, restClientBuilder.build());
  }

  @Test
  void reportsUpWhenOidcDiscoveryIsAvailable() {
    server
        .expect(requestTo(DISCOVERY_URI))
        .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

    var health = indicator.health();

    assertThat(health.getStatus()).isEqualTo(Status.UP);
    assertThat(health.getDetails()).containsEntry("issuer", ISSUER_URI);
    server.verify();
  }

  @Test
  void reportsDownWhenOidcDiscoveryIsUnavailable() {
    server.expect(requestTo(DISCOVERY_URI)).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

    var health = indicator.health();

    assertThat(health.getStatus()).isEqualTo(Status.DOWN);
    assertThat(health.getDetails())
        .containsEntry("issuer", ISSUER_URI)
        .containsEntry("reason", "OIDC provider is unreachable");
    server.verify();
  }
}
