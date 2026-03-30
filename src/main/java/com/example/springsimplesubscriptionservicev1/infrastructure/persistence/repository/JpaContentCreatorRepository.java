package com.example.springsimplesubscriptionservicev1.infrastructure.persistence.repository;

import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaContentCreatorRepository extends JpaRepository<ContentCreator, Long>, ContentCreatorRepository {

    @Override
    @Query("SELECT c FROM ContentCreator c WHERE LOWER(c.displayName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(c.handle) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<ContentCreator> searchByName(@Param("query") String query);
}
