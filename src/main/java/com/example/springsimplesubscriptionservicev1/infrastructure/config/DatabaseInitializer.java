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
                    "https://images.unsplash.com/photo-1532958134021-1e8f5f497720?q=80&w=1471&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D",
                    29.99
            );

            ContentCreator blackpinkStudio = registerCreatorAccountUseCase.execute(
                    "blackpink@creator.test",
                    "BLACKPINK",
                    passwordEncoder.encode("creator123"),
                    "blackpink-studio",
                    "BLACKPINK",
                    "K-pop rehearsals, choreography breakdowns, and studio diaries.",
                    "https://images.unsplash.com/photo-1503023345310-bd7c1de61c7d?w=800",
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
