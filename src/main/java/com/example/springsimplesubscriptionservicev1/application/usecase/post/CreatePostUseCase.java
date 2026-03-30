package com.example.springsimplesubscriptionservicev1.application.usecase.post;

import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.model.Post;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import com.example.springsimplesubscriptionservicev1.domain.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CreatePostUseCase {

    private final ContentCreatorRepository creatorRepository;
    private final PostRepository postRepository;

    public CreatePostUseCase(ContentCreatorRepository creatorRepository, PostRepository postRepository) {
        this.creatorRepository = creatorRepository;
        this.postRepository = postRepository;
    }

    @Transactional
    public Post execute(Long creatorId, String title, String summary, String body) {
        ContentCreator creator = creatorRepository.findById(creatorId)
                .orElseThrow(() -> new IllegalArgumentException("Creator not found: " + creatorId));

        Post post = new Post(creator, title, summary, body, LocalDateTime.now());
        creator.addPost(post);
        return postRepository.save(post);
    }
}
