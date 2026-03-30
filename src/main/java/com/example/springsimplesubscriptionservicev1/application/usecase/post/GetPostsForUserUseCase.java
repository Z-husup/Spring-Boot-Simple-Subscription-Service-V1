package com.example.springsimplesubscriptionservicev1.application.usecase.post;

import com.example.springsimplesubscriptionservicev1.domain.model.Post;
import com.example.springsimplesubscriptionservicev1.domain.repository.PostRepository;
import com.example.springsimplesubscriptionservicev1.domain.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class GetPostsForUserUseCase {

    private final SubscriptionRepository subscriptionRepository;
    private final PostRepository postRepository;

    public GetPostsForUserUseCase(SubscriptionRepository subscriptionRepository, PostRepository postRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.postRepository = postRepository;
    }

    public List<Post> execute(Long userId) {
        List<Long> creatorIds = subscriptionRepository.findByUserIdAndExpiresAtAfter(userId, LocalDateTime.now()).stream()
                .map(sub -> sub.getCreator().getId())
                .toList();

        if (creatorIds.isEmpty()) {
            return Collections.emptyList();
        }

        return postRepository.findByCreatorIdInOrderByPublishedAtDesc(creatorIds);
    }
}
