package com.example.springsimplesubscriptionservicev1.infrastructure.persistence.repository;

import com.example.springsimplesubscriptionservicev1.domain.model.Subscription;
import com.example.springsimplesubscriptionservicev1.domain.repository.SubscriptionRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface JpaSubscriptionRepository extends JpaRepository<Subscription, Long>, SubscriptionRepository {

    @Override
    Optional<Subscription> findByUserIdAndCreatorId(Long userId, Long creatorId);

    @Override
    List<Subscription> findByUserId(Long userId);

    @Override
    List<Subscription> findByUserIdAndExpiresAtAfter(Long userId, LocalDateTime moment);
}
