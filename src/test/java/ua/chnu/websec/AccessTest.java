package ua.chnu.websec;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Task 7. Access testing: 10 tests that check who may call which route.
 * Most tests use @WithMockUser (a fake authenticated user with the given authorities),
 * two tests go through the real JWT flow (login -> Bearer token).
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AccessTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private static final String NOTE = "{\"title\":\"Test note\",\"content\":\"text\"}";

    @Test
    @DisplayName("1. Anonymous user -> GET /api/notes -> 401")
    void anonymousCannotReadNotes() throws Exception {
        mvc.perform(get("/api/notes")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("2. USER (NOTE_READ) -> GET /api/notes -> 200")
    @WithMockUser(username = "user", authorities = {"ROLE_USER", "NOTE_READ"})
    void userCanReadNotes() throws Exception {
        mvc.perform(get("/api/notes")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("3. USER -> POST /api/notes -> 403")
    @WithMockUser(username = "user", authorities = {"ROLE_USER", "NOTE_READ"})
    void userCannotCreateNote() throws Exception {
        mvc.perform(post("/api/notes").contentType(MediaType.APPLICATION_JSON).content(NOTE))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("4. EDITOR (NOTE_WRITE) -> POST /api/notes -> 201")
    @WithMockUser(username = "editor", authorities = {"ROLE_EDITOR", "NOTE_READ", "NOTE_WRITE"})
    void editorCanCreateNote() throws Exception {
        mvc.perform(post("/api/notes").contentType(MediaType.APPLICATION_JSON).content(NOTE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdBy").value("editor"));
    }

    @Test
    @DisplayName("5. EDITOR -> PUT /api/notes/1 -> 200")
    @WithMockUser(username = "editor", authorities = {"ROLE_EDITOR", "NOTE_READ", "NOTE_WRITE"})
    void editorCanUpdateNote() throws Exception {
        mvc.perform(put("/api/notes/1").contentType(MediaType.APPLICATION_JSON).content(NOTE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastModifiedBy").value("editor"));
    }

    @Test
    @DisplayName("6. EDITOR -> DELETE /api/notes/1 -> 403")
    @WithMockUser(username = "editor", authorities = {"ROLE_EDITOR", "NOTE_READ", "NOTE_WRITE"})
    void editorCannotDeleteNote() throws Exception {
        mvc.perform(delete("/api/notes/1")).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("7. ADMIN (NOTE_DELETE) -> DELETE /api/notes/1 -> 204")
    @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN", "NOTE_READ", "NOTE_WRITE", "NOTE_DELETE", "AUDIT_READ"})
    void adminCanDeleteNote() throws Exception {
        mvc.perform(delete("/api/notes/1")).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("8. EDITOR -> GET /api/admin/users -> 403, ADMIN -> 200")
    @WithMockUser(username = "editor", authorities = {"ROLE_EDITOR", "NOTE_READ", "NOTE_WRITE"})
    void onlyAdminRoleSeesUsers() throws Exception {
        mvc.perform(get("/api/admin/users")).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/users").with(
                org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                        .user("admin").authorities(
                                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("9. Real JWT: login as user -> /api/audit -> 403, login as admin -> 200")
    void auditNeedsAuditReadAuthority() throws Exception {
        mvc.perform(get("/api/audit").header("Authorization", "Bearer " + login("user", "user123")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/audit").header("Authorization", "Bearer " + login("admin", "admin123")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("10. Wrong password -> 401, forged JWT -> 401")
    void badCredentialsAndForgedTokenAreRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
        String forged = login("user", "user123");
        forged = forged.substring(0, forged.lastIndexOf('.') + 1) + "invalidsignature";
        mvc.perform(get("/api/notes").header("Authorization", "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }

    private String login(String username, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("token").asText();
    }
}
