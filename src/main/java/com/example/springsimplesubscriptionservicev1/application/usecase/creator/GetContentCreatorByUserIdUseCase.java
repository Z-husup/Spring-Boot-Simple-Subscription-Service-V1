package com.example.springsimplesubscriptionservicev1.application.usecase.creator;

import com.example.springsimplesubscriptionservicev1.domain.exception.ResourceNotFoundException;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import org.springframework.stereotype.Service;

@Service
public class GetContentCreatorByUserIdUseCase {

    private final ContentCreatorRepository repository;

    public GetContentCreatorByUserIdUseCase(ContentCreatorRepository repository) {
        this.repository = repository;
    }

    public ContentCreator execute(Long userId) {
        return repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Content creator not found for user: " + userId));
    }
}
