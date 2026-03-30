package com.example.springsimplesubscriptionservicev1.infrastructure.init;

import com.example.springsimplesubscriptionservicev1.application.usecase.creator.RegisterCreatorAccountUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.post.CreatePostUseCase;
import com.example.springsimplesubscriptionservicev1.domain.exception.DuplicateResourceException;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class ExampleCreatorBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ExampleCreatorBootstrap.class);

    private final RegisterCreatorAccountUseCase registerCreatorAccountUseCase;
    private final CreatePostUseCase createPostUseCase;
    private final ContentCreatorRepository creatorRepository;
    private final PasswordEncoder passwordEncoder;

    public ExampleCreatorBootstrap(
            RegisterCreatorAccountUseCase registerCreatorAccountUseCase,
            CreatePostUseCase createPostUseCase,
            ContentCreatorRepository creatorRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.registerCreatorAccountUseCase = registerCreatorAccountUseCase;
        this.createPostUseCase = createPostUseCase;
        this.creatorRepository = creatorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<CreatorSeed> seeds = List.of(
                new CreatorSeed(
                        "f1-feed",
                        "Formula 1 Insider",
                        "f1@creator.example",
                        "creator123",
                        "Front row access to teams, setups and strategy diaries from the racing world.",
                        "https://www.racefans.net/wp-content/uploads/2024/03/racefansdotnet-7172831_HiRes.jpg",
                        24.99,
                        List.of(
                                new SeedPost(
                                        "Monaco sprint prep",
                                        "How the teams squeeze performance out of the tight streets.",
                                        "Every turn in Monaco demands instant trust between drivers and engineers. This write-up walks through braking calibration, the balancing act behind the kerbs, and the communication scripts on a sprint weekend."
                                ),
                                new SeedPost(
                                        "2026 aero reset",
                                        "Inside the thinking that reshaped the latest chassis updates.",
                                        "We break down the biggest aero decisions for the new season, comparing wind tunnel data and how the teams iterated on ground effect packaging without tipping over the weight limit."
                                )
                        )
                ),
                new CreatorSeed(
                        "blackpink",
                        "BLACKPINK Official",
                        "blackpink@creator.example",
                        "creator123",
                        "Monthly reflections, backstage stories and creative direction notes straight from the YG circle.",
                        "https://assets.vogue.com/photos/67f65cfa5bac2009cce98465/master/w_2560%2Cc_limit/-story%2520(3).jpg",
                        14.99,
                        List.of(
                                new SeedPost(
                                        "Stage craft for the world tour",
                                        "A breakdown of the lighting, choreography and pacing we keep locked in the setlist.",
                                        "From the choreography directors' control room to the LED designers, every second on the Blackpink stage is choreographed. Get the call sheets, timing grids and the tricks we keep on rotation."
                                ),
                                new SeedPost(
                                        "Production diaries: Born Pink",
                                        "How we transformed the album concept into visuals and fashion.",
                                        "A passport through the music video treatments, the fashion mood boards, and the color grading choices that kept a consistent tone from Seoul to L.A."
                                )
                        )
                ),
                new CreatorSeed(
                        "ltt",
                        "Linus Tech Tips",
                        "ltt@creator.example",
                        "creator123",
                        "Raw gear notes, teardown philosophies, and off-air studio experiments from the Linus crew.",
                        "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=80",
                        11.99,
                        List.of(
                                new SeedPost(
                                        "Water-cooled studio build",
                                        "Design choices that keep a noisy rig whisper quiet while pushing 12-core CPUs.",
                                        "Linus walks through the new studio build, explaining the custom loop, pump placements, reservoir choices and how the team avoids thermal throttling during 8K shoots."
                                ),
                                new SeedPost(
                                        "Panel wars: Choosing the right monitor",
                                        "TL;DR of our latest testing between OLED, mini-LED and high-refresh TN panels.",
                                        "Hundreds of hours of colorimeter data boiled down to what matters for creators, gamers, and those chasing accurate HDR tonality."
                                )
                        )
                )
        );

        for (CreatorSeed seed : seeds) {
            if (creatorRepository.findByHandle(seed.handle()).isPresent()) {
                continue;
            }

            try {
                ContentCreator creator = registerCreatorAccountUseCase.execute(
                        seed.email(),
                        seed.displayName(),
                        passwordEncoder.encode(seed.password()),
                        seed.handle(),
                        seed.displayName(),
                        seed.bio(),
                        seed.avatarUrl(),
                        seed.monthlyPrice()
                );

                for (SeedPost post : seed.posts()) {
                    createPostUseCase.execute(creator.getId(), post.title(), post.summary(), post.body());
                }

                log.info("Seeded creator {}", seed.handle());
            } catch (DuplicateResourceException ex) {
                log.debug("Skipping creator {}: {}", seed.handle(), ex.getMessage());
            }
        }
    }

    private record CreatorSeed(
            String handle,
            String displayName,
            String email,
            String password,
            String bio,
            String avatarUrl,
            double monthlyPrice,
            List<SeedPost> posts
    ) {}

    private record SeedPost(String title, String summary, String body) {}
}
