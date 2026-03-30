package com.example.springsimplesubscriptionservicev1.infrastructure.persistence.repository;

import com.example.springsimplesubscriptionservicev1.domain.model.User;
import com.example.springsimplesubscriptionservicev1.domain.repository.UserRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaUserRepository extends JpaRepository<User, Long>, UserRepository {
}
