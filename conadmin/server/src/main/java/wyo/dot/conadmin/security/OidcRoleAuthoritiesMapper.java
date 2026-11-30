package wyo.dot.conadmin.security;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.stereotype.Component;

/**
 * Isolates the current provider's role-claim layout from application authorization rules.
 *
 * <p>A user is granted {@link AppRole#EDITOR} when any of their realm roles matches one of the
 * configured editor roles ({@code conadmin.auth.editor-roles}, default {@code editor}). Matching is
 * case-insensitive. Startup fails if the configured list is empty.
 */
@Component
class OidcRoleAuthoritiesMapper implements GrantedAuthoritiesMapper {

  private static final String DEFAULT_EDITOR_ROLES = "editor";

  private final Set<String> editorRoles;

  OidcRoleAuthoritiesMapper(
      @Value("${conadmin.auth.editor-roles:" + DEFAULT_EDITOR_ROLES + "}") String[] editorRoles) {
    this.editorRoles =
        Arrays.stream(editorRoles)
            .map(String::trim)
            .filter(role -> !role.isEmpty())
            .map(OidcRoleAuthoritiesMapper::normalize)
            .collect(Collectors.toUnmodifiableSet());
    if (this.editorRoles.isEmpty()) {
      throw new IllegalStateException(
          "conadmin.auth.editor-roles (CONADMIN_EDITOR_ROLES) must list at least one role");
    }
  }

  @Override
  public Collection<GrantedAuthority> mapAuthorities(
      Collection<? extends GrantedAuthority> authorities) {
    Set<GrantedAuthority> mapped = new LinkedHashSet<>(authorities);

    authorities.stream()
        .filter(OidcUserAuthority.class::isInstance)
        .map(OidcUserAuthority.class::cast)
        .map(OidcUserAuthority::getAttributes)
        .filter(this::containsEditorRole)
        .findFirst()
        .ifPresent(claims -> mapped.add(new SimpleGrantedAuthority(AppRole.EDITOR.authority())));

    return mapped;
  }

  private boolean containsEditorRole(Map<String, Object> claims) {
    return claims.get("realm_access") instanceof Map<?, ?> realmAccess
        && containsRole(realmAccess.get("roles"));
  }

  private boolean containsRole(Object claim) {
    if (claim instanceof String role) {
      return isEditorRole(role);
    }
    return claim instanceof Collection<?> roles
        && roles.stream()
            .filter(String.class::isInstance)
            .map(String.class::cast)
            .anyMatch(this::isEditorRole);
  }

  private boolean isEditorRole(String role) {
    return editorRoles.contains(normalize(role));
  }

  private static String normalize(String role) {
    return role.toUpperCase(Locale.ROOT);
  }
}
