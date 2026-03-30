package com.example.springsimplesubscriptionservicev1.domain.model;

import com.example.springsimplesubscriptionservicev1.domain.exception.ValidationException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "subscriptions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "creator_id"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_id", nullable = false)
    private ContentCreator creator;

    @Column(nullable = false)
    private LocalDateTime startedAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    public Subscription(User user, ContentCreator creator, LocalDateTime startedAt, LocalDateTime expiresAt) {
        if (user == null || creator == null) {
            throw new ValidationException("User and creator are required for a subscription");
        }
        this.user = user;
        this.creator = creator;
        this.startedAt = startedAt;
        this.expiresAt = expiresAt;
    }

    public static Subscription start(User user, ContentCreator creator, LocalDateTime referenceTime) {
        LocalDateTime now = referenceTime == null ? LocalDateTime.now() : referenceTime;
        return new Subscription(user, creator, now, now.plusMonths(1));
    }

    public void renew(LocalDateTime referenceTime) {
        LocalDateTime now = referenceTime == null ? LocalDateTime.now() : referenceTime;
        this.startedAt = now;
        this.expiresAt = now.plusMonths(1);
    }

    public boolean isActive(LocalDateTime referenceTime) {
        LocalDateTime check = referenceTime == null ? LocalDateTime.now() : referenceTime;
        return expiresAt.isAfter(check);
    }
}
