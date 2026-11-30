package wyo.dot.conadmin.security;

import org.springframework.http.HttpMethod;
import org.springframework.util.AntPathMatcher;

/** Shared authorization policy used by Spring Security and the generated OpenAPI document. */
public final class ApiAuthorizationRules {

  public static final String API_PATH_PATTERN = "/api/**";

  private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

  private ApiAuthorizationRules() {}

  public static boolean requiresEditorRole(HttpMethod method, String path) {
    return PATH_MATCHER.match(API_PATH_PATTERN, path) && method != HttpMethod.GET;
  }
}
