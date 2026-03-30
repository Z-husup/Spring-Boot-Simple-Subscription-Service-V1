package com.example.springsimplesubscriptionservicev1.infrastructure.web;

import com.example.springsimplesubscriptionservicev1.application.usecase.creator.SearchContentCreatorsUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.post.GetPostsForUserUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.subscription.ConfirmSubscriptionPaymentUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.subscription.CreateSubscriptionSessionUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.subscription.GetSubscriptionsForUserUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.user.GetUserByEmailUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.user.UpdateUserNameUseCase;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.model.Post;
import com.example.springsimplesubscriptionservicev1.domain.model.Subscription;
import com.example.springsimplesubscriptionservicev1.domain.model.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/me")
@PreAuthorize("hasAnyRole('CLIENT','ADMIN','CREATOR')")
public class CurrentUserController {

    private final GetUserByEmailUseCase getUserByEmailUseCase;
    private final UpdateUserNameUseCase updateUserNameUseCase;
    private final SearchContentCreatorsUseCase searchContentCreatorsUseCase;
    private final CreateSubscriptionSessionUseCase createSubscriptionSessionUseCase;
    private final ConfirmSubscriptionPaymentUseCase confirmSubscriptionPaymentUseCase;
    private final GetSubscriptionsForUserUseCase getSubscriptionsForUserUseCase;
    private final GetPostsForUserUseCase getPostsForUserUseCase;

    public CurrentUserController(
            GetUserByEmailUseCase getUserByEmailUseCase,
            UpdateUserNameUseCase updateUserNameUseCase,
            SearchContentCreatorsUseCase searchContentCreatorsUseCase,
            CreateSubscriptionSessionUseCase createSubscriptionSessionUseCase,
            ConfirmSubscriptionPaymentUseCase confirmSubscriptionPaymentUseCase,
            GetSubscriptionsForUserUseCase getSubscriptionsForUserUseCase,
            GetPostsForUserUseCase getPostsForUserUseCase
    ) {
        this.getUserByEmailUseCase = getUserByEmailUseCase;
        this.updateUserNameUseCase = updateUserNameUseCase;
        this.searchContentCreatorsUseCase = searchContentCreatorsUseCase;
        this.createSubscriptionSessionUseCase = createSubscriptionSessionUseCase;
        this.confirmSubscriptionPaymentUseCase = confirmSubscriptionPaymentUseCase;
        this.getSubscriptionsForUserUseCase = getSubscriptionsForUserUseCase;
        this.getPostsForUserUseCase = getPostsForUserUseCase;
    }

    @GetMapping("/profile")
    public ProfileResponse profile(Authentication authentication) {
        User user = currentUser(authentication);
        return new ProfileResponse(user.getId(), user.getEmail(), user.getName());
    }

    @PatchMapping("/profile")
    public ProfileResponse updateProfile(Authentication authentication, @RequestBody UpdateProfileRequest request) {
        User user = currentUser(authentication);
        User updated = updateUserNameUseCase.execute(user.getId(), request.name());
        return new ProfileResponse(updated.getId(), updated.getEmail(), updated.getName());
    }

    @GetMapping("/creators")
    public List<CreatorSummaryResponse> creators(
            Authentication authentication,
            @RequestParam(required = false) String query
    ) {
        User user = currentUser(authentication);
        Set<Long> subscribedIds = getSubscriptionsForUserUseCase.execute(user.getId()).stream()
                .map(subscription -> subscription.getCreator().getId())
                .collect(Collectors.toSet());

        return searchContentCreatorsUseCase.execute(query).stream()
                .map(creator -> toCreatorResponse(creator, subscribedIds.contains(creator.getId())))
                .toList();
    }

    @PostMapping("/subscriptions/checkout-session")
    public CheckoutSessionResponse createSubscriptionSession(
            Authentication authentication,
            @RequestBody CheckoutSubscriptionRequest request
    ) {
        User user = currentUser(authentication);
        CreateSubscriptionSessionUseCase.CheckoutSessionResult session = createSubscriptionSessionUseCase.execute(
                user.getId(),
                request.creatorId(),
                request.successUrl(),
                request.cancelUrl()
        );
        return new CheckoutSessionResponse(session.sessionId(), session.checkoutUrl());
    }

    @PostMapping("/subscriptions/confirm")
    public SubscriptionResponse confirmSubscription(Authentication authentication, @RequestBody ConfirmSubscriptionRequest request) {
        User user = currentUser(authentication);
        Subscription subscription = confirmSubscriptionPaymentUseCase.execute(user.getId(), request.sessionId());
        return toSubscriptionResponse(subscription);
    }

    @GetMapping("/subscriptions")
    public List<SubscriptionResponse> subscriptions(Authentication authentication) {
        User user = currentUser(authentication);
        return getSubscriptionsForUserUseCase.execute(user.getId()).stream()
                .map(this::toSubscriptionResponse)
                .toList();
    }

    @GetMapping("/posts")
    public List<PostResponse> posts(Authentication authentication) {
        User user = currentUser(authentication);
        return getPostsForUserUseCase.execute(user.getId()).stream()
                .map(this::toPostResponse)
                .toList();
    }

    private User currentUser(Authentication authentication) {
        return getUserByEmailUseCase.execute(authentication.getName());
    }

    private CreatorSummaryResponse toCreatorResponse(ContentCreator creator, boolean subscribed) {
        return new CreatorSummaryResponse(
                creator.getId(),
                creator.getHandle(),
                creator.getDisplayName(),
                creator.getBio(),
                creator.getAvatarUrl(),
                creator.getMonthlyPrice(),
                subscribed
        );
    }

    private SubscriptionResponse toSubscriptionResponse(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getCreator().getId(),
                subscription.getCreator().getDisplayName(),
                subscription.getStartedAt(),
                subscription.getExpiresAt(),
                subscription.getCreator().getMonthlyPrice()
        );
    }

    private PostResponse toPostResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getCreator().getId(),
                post.getCreator().getDisplayName(),
                post.getTitle(),
                post.getSummary(),
                post.getBody(),
                post.getPublishedAt()
        );
    }

    public record ProfileResponse(Long id, String email, String name) {
    }

    public record UpdateProfileRequest(String name) {
    }

    public record CreatorSummaryResponse(
            Long id,
            String handle,
            String displayName,
            String bio,
            String avatarUrl,
            double monthlyPrice,
            boolean subscribed
    ) {
    }

    public record CheckoutSubscriptionRequest(Long creatorId, String successUrl, String cancelUrl) {
    }

    public record CheckoutSessionResponse(String sessionId, String checkoutUrl) {
    }

    public record ConfirmSubscriptionRequest(String sessionId) {
    }

    public record SubscriptionResponse(Long creatorId, String creatorName, LocalDateTime startedAt, LocalDateTime expiresAt, double monthlyPrice) {
    }

    public record PostResponse(Long id, Long creatorId, String creatorName, String title, String summary, String body, LocalDateTime publishedAt) {
    }
}
