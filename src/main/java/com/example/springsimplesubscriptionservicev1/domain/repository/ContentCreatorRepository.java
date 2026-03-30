package com.example.springsimplesubscriptionservicev1.domain.repository;

import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;

import java.util.List;
import java.util.Optional;

public interface ContentCreatorRepository {

    ContentCreator save(ContentCreator creator);

    Optional<ContentCreator> findById(Long id);

    Optional<ContentCreator> findByHandle(String handle);

    List<ContentCreator> findAll();

    List<ContentCreator> searchByName(String query);

    Optional<ContentCreator> findByUserId(Long userId);
}
