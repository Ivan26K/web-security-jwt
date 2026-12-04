package ua.chnu.websec.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ua.chnu.websec.model.Note;
import ua.chnu.websec.repo.NoteRepository;

@Configuration
public class DataInit {
    @Bean
    CommandLineRunner seed(NoteRepository repo) {
        return args -> {
            repo.save(new Note("JWT structure", "header.payload.signature"));
            repo.save(new Note("Spring Security", "SecurityFilterChain + JwtAuthenticationFilter"));
        };
    }
}
