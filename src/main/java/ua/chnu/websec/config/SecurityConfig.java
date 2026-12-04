package ua.chnu.websec.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import ua.chnu.websec.security.JwtAuthenticationFilter;
import ua.chnu.websec.service.AuditService;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Three users with different authorities:
     *  admin  - ROLE_ADMIN  + NOTE_READ, NOTE_WRITE, NOTE_DELETE, AUDIT_READ
     *  editor - ROLE_EDITOR + NOTE_READ, NOTE_WRITE
     *  user   - ROLE_USER   + NOTE_READ
     */
    @Bean
    public UserDetailsService users(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password(encoder.encode("admin123"))
                        .authorities("ROLE_ADMIN", "NOTE_READ", "NOTE_WRITE", "NOTE_DELETE", "AUDIT_READ").build(),
                User.withUsername("editor").password(encoder.encode("editor123"))
                        .authorities("ROLE_EDITOR", "NOTE_READ", "NOTE_WRITE").build(),
                User.withUsername("user").password(encoder.encode("user123"))
                        .authorities("ROLE_USER", "NOTE_READ").build());
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService uds, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(uds);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter,
                                           AuditService audit, ObjectMapper mapper) throws Exception {
        http
            // Stateless REST API with the token in a header (not a cookie), so CSRF protection is not needed.
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/notes/**").hasAuthority("NOTE_READ")
                .requestMatchers(HttpMethod.POST, "/api/notes/**").hasAuthority("NOTE_WRITE")
                .requestMatchers(HttpMethod.PUT, "/api/notes/**").hasAuthority("NOTE_WRITE")
                .requestMatchers(HttpMethod.DELETE, "/api/notes/**").hasAuthority("NOTE_DELETE")
                .requestMatchers("/api/audit/**").hasAuthority("AUDIT_READ")
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) -> {
                    Object jwtError = req.getAttribute("jwt_error");
                    write(res, mapper, 401, "Unauthorized",
                            jwtError != null ? "Invalid JWT: " + jwtError : "JWT token is missing", req.getRequestURI());
                })
                .accessDeniedHandler((req, res, ex) -> {
                    audit.log("ACCESS_DENIED", null, req.getMethod() + " " + req.getRequestURI());
                    write(res, mapper, 403, "Forbidden",
                            "User '" + AuditService.currentUser() + "' has no authority for this route", req.getRequestURI());
                }))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private static void write(jakarta.servlet.http.HttpServletResponse res, ObjectMapper mapper,
                              int status, String error, String message, String path) throws java.io.IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status);
        body.put("error", error);
        body.put("message", message);
        body.put("path", path);
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        mapper.writeValue(res.getOutputStream(), body);
    }
}
