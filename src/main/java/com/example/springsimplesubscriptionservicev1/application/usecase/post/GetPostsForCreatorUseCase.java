package com.example.springsimplesubscriptionservicev1.application.usecase.post;

import com.example.springsimplesubscriptionservicev1.domain.model.Post;
import com.example.springsimplesubscriptionservicev1.domain.repository.PostRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetPostsForCreatorUseCase {

    private final PostRepository repository;

    public GetPostsForCreatorUseCase(PostRepository repository) {
        this.repository = repository;
    }

    public List<Post> execute(Long creatorId) {
        return repository.findByCreatorIdOrderByPublishedAtDesc(creatorId);
    }
}
