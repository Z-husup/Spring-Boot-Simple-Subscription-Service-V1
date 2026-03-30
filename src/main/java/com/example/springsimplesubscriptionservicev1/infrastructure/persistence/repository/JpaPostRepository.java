package com.example.springsimplesubscriptionservicev1.infrastructure.persistence.repository;

import com.example.springsimplesubscriptionservicev1.domain.model.Post;
import com.example.springsimplesubscriptionservicev1.domain.repository.PostRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaPostRepository extends JpaRepository<Post, Long>, PostRepository {

    @Override
    List<Post> findByCreatorIdOrderByPublishedAtDesc(Long creatorId);

    @Override
    List<Post> findByCreatorIdInOrderByPublishedAtDesc(List<Long> creatorIds);
}
