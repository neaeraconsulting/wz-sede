package wyo.dot.conadmin.security;

import java.net.URI;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.autoconfigure.health.ConditionalOnEnabledHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@ConditionalOnEnabledHealthIndicator("oidc")
@ConditionalOnProperty("spring.security.oauth2.client.provider.oidc.issuer-uri")
public class OidcHealthIndicator implements HealthIndicator {
  private static final String DISCOVERY_PATH = "/.well-known/openid-configuration";

  private final URI issuerUri;
  private final URI discoveryUri;
  private final RestClient restClient;

  @Autowired
  public OidcHealthIndicator(
      @Value("${spring.security.oauth2.client.provider.oidc.issuer-uri}") URI issuerUri,
      @Value("${management.health.oidc.timeout:3s}") Duration timeout,
      RestClient.Builder restClientBuilder) {
    this(issuerUri, buildRestClient(restClientBuilder, timeout));
  }

  OidcHealthIndicator(URI issuerUri, RestClient restClient) {
    this.issuerUri = issuerUri;
    this.discoveryUri = URI.create(issuerUri.toString().replaceFirst("/+$", "") + DISCOVERY_PATH);
    this.restClient = restClient;
  }

  @Override
  public Health health() {
    try {
      restClient.get().uri(discoveryUri).retrieve().toBodilessEntity();
      return Health.up().withDetail("issuer", issuerUri).build();
    } catch (RestClientException exception) {
      return Health.down()
          .withDetail("issuer", issuerUri)
          .withDetail("reason", "OIDC provider is unreachable")
          .build();
    }
  }

  private static RestClient buildRestClient(
      RestClient.Builder restClientBuilder, Duration timeout) {
    var requestFactory = new SimpleClientHttpRequestFactory();
    requestFactory.setConnectTimeout(timeout);
    requestFactory.setReadTimeout(timeout);
    return restClientBuilder.requestFactory(requestFactory).build();
  }
}
