package ua.chnu.websec.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import ua.chnu.websec.service.AuditService;

import java.util.Optional;

@Configuration
public class AuditorConfig {
    /** The JPA auditor is the user from the JWT (SecurityContext). */
    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> Optional.of(AuditService.currentUser());
    }
}
