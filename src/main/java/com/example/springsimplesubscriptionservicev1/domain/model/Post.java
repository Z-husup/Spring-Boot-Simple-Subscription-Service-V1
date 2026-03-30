package com.example.springsimplesubscriptionservicev1.domain.model;

import com.example.springsimplesubscriptionservicev1.domain.exception.ValidationException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "creator_posts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Lob
    private String body;

    @Column(nullable = false)
    private LocalDateTime publishedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ContentCreator creator;

    public Post(ContentCreator creator, String title, String summary, String body, LocalDateTime publishedAt) {
        if (title == null || title.isBlank()) {
            throw new ValidationException("Title is required");
        }
        this.creator = creator;
        this.title = title;
        this.summary = summary;
        this.body = body;
        this.publishedAt = publishedAt == null ? LocalDateTime.now() : publishedAt;
    }
}
