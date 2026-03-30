package com.example.springsimplesubscriptionservicev1.infrastructure.web;

import com.example.springsimplesubscriptionservicev1.application.usecase.post.CreatePostUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.post.GetPostsForCreatorUseCase;
import com.example.springsimplesubscriptionservicev1.domain.model.Post;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/posts")
@PreAuthorize("hasRole('ADMIN')")
public class PostController {

    private final CreatePostUseCase createPostUseCase;
    private final GetPostsForCreatorUseCase getPostsForCreatorUseCase;

    public PostController(CreatePostUseCase createPostUseCase, GetPostsForCreatorUseCase getPostsForCreatorUseCase) {
        this.createPostUseCase = createPostUseCase;
        this.getPostsForCreatorUseCase = getPostsForCreatorUseCase;
    }

    @PostMapping
    public ResponseEntity<PostResponse> create(@RequestBody CreatePostRequest request) {
        Post post = createPostUseCase.execute(
                request.creatorId(),
                request.title(),
                request.summary(),
                request.body()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(post));
    }

    @GetMapping("/creator/{creatorId}")
    public List<PostResponse> findByCreator(@PathVariable Long creatorId) {
        return getPostsForCreatorUseCase.execute(creatorId).stream().map(this::toResponse).toList();
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getCreator().getId(),
                post.getTitle(),
                post.getSummary(),
                post.getBody(),
                post.getPublishedAt()
        );
    }

    public record CreatePostRequest(Long creatorId, String title, String summary, String body) {
    }

    public record PostResponse(Long id, Long creatorId, String title, String summary, String body, LocalDateTime publishedAt) {
    }
}
