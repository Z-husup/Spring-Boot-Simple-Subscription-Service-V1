package com.example.springsimplesubscriptionservicev1.domain.model;

import com.example.springsimplesubscriptionservicev1.domain.exception.ValidationException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "content_creators")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ContentCreator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String handle;

    @Column(nullable = false)
    private String displayName;

    @Column(columnDefinition = "TEXT")
    private String bio;

    private String avatarUrl;

    private double monthlyPrice;

    @OneToMany(mappedBy = "creator", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Post> posts = new ArrayList<>();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    public ContentCreator(String handle, String displayName, String bio, String avatarUrl, double monthlyPrice) {
        if (handle == null || handle.isBlank()) {
            throw new ValidationException("Handle is required");
        }
        if (displayName == null || displayName.isBlank()) {
            throw new ValidationException("Display name is required");
        }
        if (monthlyPrice < 0) {
            throw new ValidationException("Monthly price cannot be negative");
        }

        this.handle = handle;
        this.displayName = displayName;
        this.bio = bio;
        this.avatarUrl = avatarUrl;
        this.monthlyPrice = monthlyPrice;
    }

    public void updateDetails(String displayName, String bio, String avatarUrl, double monthlyPrice) {
        if (displayName == null || displayName.isBlank()) {
            throw new ValidationException("Display name is required");
        }
        if (monthlyPrice < 0) {
            throw new ValidationException("Monthly price cannot be negative");
        }

        this.displayName = displayName;
        this.bio = bio;
        this.avatarUrl = avatarUrl;
        this.monthlyPrice = monthlyPrice;
    }

    public void addPost(Post post) {
        posts.add(post);
    }

    public void assignUser(User user) {
        this.user = user;
    }

    public int getPostCount() {
        return posts.size();
    }
}
