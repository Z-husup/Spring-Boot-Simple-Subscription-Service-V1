package com.example.springsimplesubscriptionservicev1.application.usecase.subscription;

import com.example.springsimplesubscriptionservicev1.domain.exception.BusinessRuleException;
import com.example.springsimplesubscriptionservicev1.domain.exception.ResourceNotFoundException;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.model.Subscription;
import com.example.springsimplesubscriptionservicev1.domain.model.User;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import com.example.springsimplesubscriptionservicev1.domain.repository.SubscriptionRepository;
import com.example.springsimplesubscriptionservicev1.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SubscribeToCreatorUseCase {

    private final SubscriptionRepository subscriptionRepository;
    private final ContentCreatorRepository creatorRepository;
    private final UserRepository userRepository;

    public SubscribeToCreatorUseCase(
            SubscriptionRepository subscriptionRepository,
            ContentCreatorRepository creatorRepository,
            UserRepository userRepository
    ) {
        this.subscriptionRepository = subscriptionRepository;
        this.creatorRepository = creatorRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Subscription execute(Long userId, Long creatorId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        ContentCreator creator = creatorRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found: " + creatorId));

        LocalDateTime now = LocalDateTime.now();
        return subscriptionRepository.findByUserIdAndCreatorId(userId, creatorId)
                .map(existing -> {
                    if (existing.isActive(now)) {
                        throw new BusinessRuleException("Already subscribed to this creator");
                    }
                    existing.renew(now);
                    return subscriptionRepository.save(existing);
                })
                .orElseGet(() -> subscriptionRepository.save(Subscription.start(user, creator, now)));
    }
}
