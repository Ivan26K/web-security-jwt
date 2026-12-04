package ua.chnu.websec.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class AccountController {

    /** Any user with a valid JWT. */
    @GetMapping("/api/me")
    public Map<String, Object> me(Authentication auth) {
        return Map.of("username", auth.getName(),
                "authorities", auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    /** ROLE_ADMIN only (rule in SecurityConfig + annotation). */
    @GetMapping("/api/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Map<String, Object>> users() {
        return List.of(
                Map.of("username", "admin", "authorities", List.of("ROLE_ADMIN", "NOTE_READ", "NOTE_WRITE", "NOTE_DELETE", "AUDIT_READ")),
                Map.of("username", "editor", "authorities", List.of("ROLE_EDITOR", "NOTE_READ", "NOTE_WRITE")),
                Map.of("username", "user", "authorities", List.of("ROLE_USER", "NOTE_READ")));
    }
}
