package com.example.springsimplesubscriptionservicev1.infrastructure.web;

import com.example.springsimplesubscriptionservicev1.application.usecase.creator.GetContentCreatorByUserIdUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.creator.RegisterCreatorAccountUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.creator.UpdateCreatorAccountUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.post.CreatePostUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.post.GetPostsForCreatorUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.user.GetUserByEmailUseCase;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.model.Post;
import com.example.springsimplesubscriptionservicev1.domain.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/creator")
public class CreatorAccountController {

    private final RegisterCreatorAccountUseCase registerCreatorAccountUseCase;
    private final PasswordEncoder passwordEncoder;
    private final GetContentCreatorByUserIdUseCase creatorByUserUseCase;
    private final CreatePostUseCase createPostUseCase;
    private final GetPostsForCreatorUseCase getPostsForCreatorUseCase;
    private final UpdateCreatorAccountUseCase updateCreatorAccountUseCase;
    private final GetUserByEmailUseCase getUserByEmailUseCase;
    private final AuthenticationManager authenticationManager;

    public CreatorAccountController(
            RegisterCreatorAccountUseCase registerCreatorAccountUseCase,
            PasswordEncoder passwordEncoder,
            GetContentCreatorByUserIdUseCase creatorByUserUseCase,
            CreatePostUseCase createPostUseCase,
            GetPostsForCreatorUseCase getPostsForCreatorUseCase,
            UpdateCreatorAccountUseCase updateCreatorAccountUseCase,
            GetUserByEmailUseCase getUserByEmailUseCase,
            AuthenticationManager authenticationManager
    ) {
        this.registerCreatorAccountUseCase = registerCreatorAccountUseCase;
        this.passwordEncoder = passwordEncoder;
        this.creatorByUserUseCase = creatorByUserUseCase;
        this.createPostUseCase = createPostUseCase;
        this.getPostsForCreatorUseCase = getPostsForCreatorUseCase;
        this.updateCreatorAccountUseCase = updateCreatorAccountUseCase;
        this.getUserByEmailUseCase = getUserByEmailUseCase;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<CreatorResponse> register(HttpServletRequest servletRequest, @RequestBody CreatorRegistrationRequest request) {
        ContentCreator creator = registerCreatorAccountUseCase.execute(
                request.email(),
                request.name(),
                passwordEncoder.encode(request.password()),
                request.handle(),
                request.displayName(),
                request.bio(),
                request.avatarUrl(),
                request.monthlyPrice()
        );
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(request.email(), request.password());
        SecurityContextHolder.getContext().setAuthentication(authenticationManager.authenticate(token));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(creator));
    }

    @PostMapping("/posts")
    @PreAuthorize("hasRole('CREATOR')")
    public PostResponse createPost(Authentication authentication, @RequestBody CreatePostRequest request) {
        ContentCreator creator = creatorByUserUseCase.execute(currentUser(authentication).getId());
        Post post = createPostUseCase.execute(creator.getId(), request.title(), request.summary(), request.body());
        return toPostResponse(post);
    }

    @GetMapping("/posts")
    @PreAuthorize("hasRole('CREATOR')")
    public List<PostResponse> myPosts(Authentication authentication) {
        ContentCreator creator = creatorByUserUseCase.execute(currentUser(authentication).getId());
        return getPostsForCreatorUseCase.execute(creator.getId()).stream()
                .map(this::toPostResponse)
                .toList();
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CREATOR')")
    public CreatorResponse profile(Authentication authentication) {
        ContentCreator creator = creatorByUserUseCase.execute(currentUser(authentication).getId());
        return toResponse(creator);
    }

    @PatchMapping("/profile")
    @PreAuthorize("hasRole('CREATOR')")
    public CreatorResponse updateProfile(Authentication authentication, @RequestBody CreatorUpdateRequest request) {
        ContentCreator updated = updateCreatorAccountUseCase.execute(
                currentUser(authentication).getId(),
                new UpdateCreatorAccountUseCase.CreatorAccountUpdateRequest(
                        request.displayName(),
                        request.bio(),
                        request.avatarUrl(),
                        request.monthlyPrice()
                )
        );
        return toResponse(updated);
    }

    private User currentUser(Authentication authentication) {
        return getUserByEmailUseCase.execute(authentication.getName());
    }

    private CreatorResponse toResponse(ContentCreator creator) {
        return new CreatorResponse(
                creator.getId(),
                creator.getHandle(),
                creator.getDisplayName(),
                creator.getBio(),
                creator.getAvatarUrl(),
                creator.getMonthlyPrice()
        );
    }

    private PostResponse toPostResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getSummary(),
                post.getBody(),
                post.getPublishedAt()
        );
    }

    public record CreatorRegistrationRequest(String email, String name, String password, String handle, String displayName, String bio, String avatarUrl, double monthlyPrice) {
    }

    public record CreatorResponse(Long id, String handle, String displayName, String bio, String avatarUrl, double monthlyPrice) {
    }

    public record CreatorUpdateRequest(String displayName, String bio, String avatarUrl, double monthlyPrice) {
    }

    public record CreatePostRequest(String title, String summary, String body) {
    }

    public record PostResponse(Long id, String title, String summary, String body, LocalDateTime publishedAt) {
    }
}
