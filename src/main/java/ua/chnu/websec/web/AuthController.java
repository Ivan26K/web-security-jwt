package ua.chnu.websec.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ua.chnu.websec.security.JwtService;
import ua.chnu.websec.service.AuditService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final AuditService audit;

    public AuthController(AuthenticationManager authManager, JwtService jwtService, AuditService audit) {
        this.authManager = authManager; this.jwtService = jwtService; this.audit = audit;
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        try {
            var auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
            UserDetails user = (UserDetails) auth.getPrincipal();
            audit.log(user.getUsername(), "LOGIN", null, "JWT issued");
            return ResponseEntity.ok(Map.of(
                    "token", jwtService.generate(user),
                    "tokenType", "Bearer",
                    "expiresIn", jwtService.getExpirationSeconds(),
                    "authorities", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList()));
        } catch (AuthenticationException e) {
            audit.log(req.username(), "LOGIN_FAILED", null, "Bad credentials");
            return ResponseEntity.status(401).body(Map.of("status", 401, "error", "Unauthorized", "message", "Bad credentials"));
        }
    }
}
