package wyo.dot.conadmin.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;

class OidcRoleAuthoritiesMapperTest {

  private final OidcRoleAuthoritiesMapper mapper =
      new OidcRoleAuthoritiesMapper(new String[] {"editor"});

  @Test
  void mapsEditorRealmRoleToEditorRole() {
    var authority = oidcAuthority(Map.of("realm_access", Map.of("roles", List.of("editor"))));

    assertThat(mapper.mapAuthorities(List.of(authority)))
        .contains(new SimpleGrantedAuthority("ROLE_EDITOR"));
  }

  @Test
  void doesNotMapEditorClientRole() {
    var authority =
        oidcAuthority(
            Map.of("resource_access", Map.of("conadmin", Map.of("roles", List.of("editor")))));

    assertThat(mapper.mapAuthorities(List.of(authority)))
        .doesNotContain(new SimpleGrantedAuthority("ROLE_EDITOR"));
  }

  @Test
  void doesNotMapTopLevelEditorRole() {
    var authority = oidcAuthority(Map.of("roles", List.of("editor")));

    assertThat(mapper.mapAuthorities(List.of(authority)))
        .doesNotContain(new SimpleGrantedAuthority("ROLE_EDITOR"));
  }

  @Test
  void mapsConfiguredEditorRealmRoleToEditorRole() {
    var configuredMapper = new OidcRoleAuthoritiesMapper(new String[] {" custom-editor "});
    var authority =
        oidcAuthority(
            Map.of("realm_access", Map.of("roles", List.of("Custom-Editor", "offline_access"))));

    assertThat(configuredMapper.mapAuthorities(List.of(authority)))
        .contains(new SimpleGrantedAuthority("ROLE_EDITOR"));
  }

  @Test
  void doesNotMapEditorRealmRoleWhenNotConfigured() {
    var configuredMapper = new OidcRoleAuthoritiesMapper(new String[] {"custom-editor"});
    var authority = oidcAuthority(Map.of("realm_access", Map.of("roles", List.of("editor"))));

    assertThat(configuredMapper.mapAuthorities(List.of(authority)))
        .doesNotContain(new SimpleGrantedAuthority("ROLE_EDITOR"));
  }

  @Test
  void rejectsEmptyEditorRoles() {
    assertThatThrownBy(() -> new OidcRoleAuthoritiesMapper(new String[] {" ", ""}))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("CONADMIN_EDITOR_ROLES");
  }

  @Test
  void doesNotMapUnconfiguredRealmRole() {
    var authority =
        oidcAuthority(Map.of("realm_access", Map.of("roles", List.of("custom-editor"))));

    assertThat(mapper.mapAuthorities(List.of(authority)))
        .doesNotContain(new SimpleGrantedAuthority("ROLE_EDITOR"));
  }

  private OidcUserAuthority oidcAuthority(Map<String, Object> roleClaims) {
    var claims = new java.util.LinkedHashMap<String, Object>();
    claims.put("sub", "user-1");
    claims.putAll(roleClaims);
    var idToken = new OidcIdToken("token", Instant.now(), Instant.now().plusSeconds(60), claims);
    return new OidcUserAuthority(idToken);
  }
}
