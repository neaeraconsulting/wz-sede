package wyo.dot.conadmin.security;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Application roles. These are ConAdmin's own roles, independent of the identity provider's role
 * names; {@link OidcRoleAuthoritiesMapper} maps provider roles onto them.
 */
@Schema(enumAsRef = true, description = "Application role granted to the signed-in user.")
public enum AppRole {
  /** May make changes (POST, PUT, PATCH, DELETE) through the API. */
  EDITOR;

  private static final String AUTHORITY_PREFIX = "ROLE_";

  /** The Spring Security authority for this role, e.g. {@code ROLE_EDITOR}. */
  public String authority() {
    return AUTHORITY_PREFIX + name();
  }

  /** Returns the role for a Spring Security authority, or {@code null} if it is not an app role. */
  static AppRole fromAuthority(String authority) {
    if (authority == null || !authority.startsWith(AUTHORITY_PREFIX)) {
      return null;
    }
    String name = authority.substring(AUTHORITY_PREFIX.length());
    for (AppRole role : values()) {
      if (role.name().equals(name)) {
        return role;
      }
    }
    return null;
  }
}
