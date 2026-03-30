package com.example.springsimplesubscriptionservicev1.application.usecase.subscription;

import com.example.springsimplesubscriptionservicev1.domain.model.Subscription;
import com.example.springsimplesubscriptionservicev1.domain.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GetSubscriptionsForUserUseCase {

    private final SubscriptionRepository repository;

    public GetSubscriptionsForUserUseCase(SubscriptionRepository repository) {
        this.repository = repository;
    }

    public List<Subscription> execute(Long userId) {
        return repository.findByUserIdAndExpiresAtAfter(userId, LocalDateTime.now());
    }
}
