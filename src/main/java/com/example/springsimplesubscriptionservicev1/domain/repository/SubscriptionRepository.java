package com.example.springsimplesubscriptionservicev1.domain.repository;

import com.example.springsimplesubscriptionservicev1.domain.model.Subscription;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository {

    Subscription save(Subscription subscription);

    Optional<Subscription> findById(Long id);

    Optional<Subscription> findByUserIdAndCreatorId(Long userId, Long creatorId);

    List<Subscription> findByUserId(Long userId);

    List<Subscription> findByUserIdAndExpiresAtAfter(Long userId, LocalDateTime moment);
}
