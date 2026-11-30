package wyo.dot.conadmin.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * A filter that ensures each HTTP request is associated with a unique request ID.
 * This filter generates a UUID to serve as the request ID for every incoming request.
 * The request ID is stored in the logging context (MDC) under a specific key to allow
 * for traceability and logging correlation throughout the lifecycle of the request.
 * The request ID is automatically removed from the MDC after the request is processed.
 * This filter executes once per request.
 */
@Component
public class RequestIdFilter extends OncePerRequestFilter {

  public static final String REQUEST_ID_MDC_KEY = "requestId";

  @Override
  protected void doFilterInternal(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain)
      throws ServletException, IOException {
    try {

      var requestId = generateRequestId();

      MDC.put(REQUEST_ID_MDC_KEY, requestId);

      filterChain.doFilter(request, response);
    } finally {
      MDC.remove(REQUEST_ID_MDC_KEY);
    }
  }

  private String generateRequestId() {
    return UUID.randomUUID().toString();
  }
}
