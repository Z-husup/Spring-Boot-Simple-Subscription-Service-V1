package com.example.springsimplesubscriptionservicev1.domain.repository;

import com.example.springsimplesubscriptionservicev1.domain.model.Post;

import java.util.List;

public interface PostRepository {

    Post save(Post post);

    List<Post> findByCreatorIdOrderByPublishedAtDesc(Long creatorId);

    List<Post> findByCreatorIdInOrderByPublishedAtDesc(List<Long> creatorIds);
}
