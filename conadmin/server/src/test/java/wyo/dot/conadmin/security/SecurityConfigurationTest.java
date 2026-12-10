package wyo.dot.conadmin.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = {SecurityTestController.class, AuthSessionController.class})
@Import({
  SecurityConfiguration.class,
  SecurityTestController.class,
  AuthSessionController.class,
  SecurityConfigurationTest.ManagementTestController.class
})
class SecurityConfigurationTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private GrantedAuthoritiesMapper oidcAuthoritiesMapper;

  // Authorization tests do not depend on a developer's configured identity provider.
  @MockitoBean private ClientRegistrationRepository clientRegistrationRepository;

  @RestController
  static class ManagementTestController {
    @GetMapping({
      "/actuator",
      "/actuator/health",
      "/actuator/health/readiness",
      "/actuator/info",
      "/actuator/prometheus",
      "/actuator/env"
    })
    String management() {
      return "ok";
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"/actuator/health", "/actuator/health/readiness"})
  void healthStatusIsPublic(String path) throws Exception {
    mockMvc.perform(get(path)).andExpect(status().isOk());
  }

  @ParameterizedTest
  @ValueSource(strings = {"/actuator", "/actuator/info", "/actuator/prometheus", "/actuator/env"})
  void managementRequiresEditor(String path) throws Exception {
    mockMvc.perform(get(path)).andExpect(status().isUnauthorized());
    mockMvc.perform(get(path).with(user("viewer"))).andExpect(status().isForbidden());
    mockMvc.perform(get(path).with(user("editor").roles("EDITOR"))).andExpect(status().isOk());
  }

  @Test
  void readApiIsPublic() throws Exception {
    mockMvc.perform(get("/api/test")).andExpect(status().isOk());
  }

  @Test
  void csrfEndpointIsPublicAndReturnsTheSessionToken() throws Exception {
    mockMvc
        .perform(get("/api/auth/csrf"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.headerName").value("X-CSRF-TOKEN"))
        .andExpect(jsonPath("$.token").isNotEmpty());
  }

  @Test
  void writeApiRequiresCsrfToken() throws Exception {
    mockMvc
        .perform(post("/api/test").with(user("editor").roles("EDITOR")))
        .andExpect(status().isForbidden());
  }

  @Test
  void writeApiRequiresAuthentication() throws Exception {
    mockMvc.perform(post("/api/test").with(csrf())).andExpect(status().isUnauthorized());
  }

  @Test
  void writeApiRequiresEditorRole() throws Exception {
    mockMvc
        .perform(post("/api/test").with(csrf()).with(user("viewer")))
        .andExpect(status().isForbidden());
  }

  @Test
  void editorCanWriteWithCsrfToken() throws Exception {
    mockMvc
        .perform(post("/api/test").with(csrf()).with(user("editor").roles("EDITOR")))
        .andExpect(status().isOk());
  }

  @Test
  void stateChangingAdminPostRequiresEditorRole() throws Exception {
    mockMvc
        .perform(post("/api/admin/trigger-project-milestones").with(csrf()))
        .andExpect(status().isUnauthorized());
    mockMvc
        .perform(
            post("/api/admin/trigger-project-milestones")
                .with(csrf())
                .with(user("editor").roles("EDITOR")))
        .andExpect(status().isOk());
  }

  @Test
  void sessionReportsEditorRole() throws Exception {
    mockMvc
        .perform(
            get("/api/auth/session")
                .with(oidcLogin().authorities(new SimpleGrantedAuthority("ROLE_EDITOR"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.authenticated").value(true))
        .andExpect(jsonPath("$.roles.length()").value(1))
        .andExpect(jsonPath("$.roles[0]").value("EDITOR"));
  }

  @Test
  void sessionOmitsNonApplicationAuthorities() throws Exception {
    mockMvc
        .perform(get("/api/auth/session").with(oidcLogin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.authenticated").value(true))
        .andExpect(jsonPath("$.roles").isEmpty());
  }

  @Test
  void anonymousSessionHasNoRoles() throws Exception {
    mockMvc
        .perform(get("/api/auth/session"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.authenticated").value(false))
        .andExpect(jsonPath("$.roles").isEmpty());
  }
}
