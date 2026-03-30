package com.example.springsimplesubscriptionservicev1.infrastructure.config;

import com.example.springsimplesubscriptionservicev1.application.usecase.creator.RegisterCreatorAccountUseCase;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.model.Post;
import com.example.springsimplesubscriptionservicev1.domain.model.User;
import com.example.springsimplesubscriptionservicev1.domain.model.UserRole;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import com.example.springsimplesubscriptionservicev1.domain.repository.PostRepository;
import com.example.springsimplesubscriptionservicev1.domain.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DatabaseInitializer {

    @Value("${security.users.admin.username:admin}")
    private String adminUsername;

    @Value("${security.users.client.username:client}")
    private String clientUsername;

    @Value("${security.users.admin.password:admin123}")
    private String adminPassword;

    @Value("${security.users.client.password:client123}")
    private String clientPassword;

    @Bean
    public CommandLineRunner seedUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            userRepository.findByEmail(adminUsername)
                    .ifPresentOrElse(
                            user -> user.changePasswordHash(passwordEncoder.encode(adminPassword)),
                            () -> userRepository.save(new User(adminUsername, "Administrator", passwordEncoder.encode(adminPassword), UserRole.ADMIN))
                    );

            userRepository.findByEmail(clientUsername)
                    .ifPresentOrElse(
                            user -> user.changePasswordHash(passwordEncoder.encode(clientPassword)),
                            () -> userRepository.save(new User(clientUsername, "Client", passwordEncoder.encode(clientPassword), UserRole.CLIENT))
                    );
        };
    }

    @Bean
    public CommandLineRunner seedCreators(
            RegisterCreatorAccountUseCase registerCreatorAccountUseCase,
            ContentCreatorRepository contentCreatorRepository,
            PostRepository postRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (!contentCreatorRepository.findAll().isEmpty()) {
                return;
            }

            ContentCreator f1Access = registerCreatorAccountUseCase.execute(
                    "f1@creator.test",
                    "F1 Access",
                    passwordEncoder.encode("creator123"),
                    "f1-access",
                    "F1 Access",
                    "Formula 1 analytics, team briefings, and race-end debriefs.",
                    "https://www.racefans.net/wp-content/uploads/2024/03/racefansdotnet-7172831_HiRes.jpg",
                    29.99
            );

            ContentCreator blackpinkStudio = registerCreatorAccountUseCase.execute(
                    "blackpink@creator.test",
                    "BLACKPINK",
                    passwordEncoder.encode("creator123"),
                    "blackpink-studio",
                    "BLACKPINK",
                    "K-pop rehearsals, choreography breakdowns, and studio diaries.",
                    "data:image/webp;base64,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",
                    19.99
            );

            ContentCreator lttDaily = registerCreatorAccountUseCase.execute(
                    "ltt@creator.test",
                    "LTT Daily",
                    passwordEncoder.encode("creator123"),
                    "ltt-daily",
                    "LTT Daily",
                    "Linus Tech Tips experiments, benchmarks, and PC builds.",
                    "https://images.unsplash.com/photo-1518770660439-4636190af475?w=800",
                    24.5
            );

            postRepository.save(new Post(f1Access, "Strategy Notes from Imola", "Discover how teams adjust setups between sessions.", "Detailed telemetry analysis and driver briefings after the Emilia-Romagna GP.", LocalDateTime.now().minusDays(2)));
            postRepository.save(new Post(f1Access, "Behind the Scenes of a Race Broadcast", "Mixer to mic to editing suite for race coverage.", "A long-form breakdown of how F1 cameras and commentators bring the drama live.", LocalDateTime.now().minusDays(4)));
            postRepository.save(new Post(blackpinkStudio, "Choreography Remixes for YouTube Shorts", "Learn the quick «It’s Blackpink» routine for mobile creators.", "Step-by-step footwork, staging tips, and lighting notes.", LocalDateTime.now().minusDays(1)));
            postRepository.save(new Post(lttDaily, "Threadripper vs. Intel Desktop Tower", "Hardware battle with benchmarks and cooling hacks.", "Linus covers why some creators still pick AMD for multi-camera editing.", LocalDateTime.now().minusDays(3)));
        };
    }
}
