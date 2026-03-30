package com.example.springsimplesubscriptionservicev1.application.usecase.creator;

import com.example.springsimplesubscriptionservicev1.domain.exception.ResourceNotFoundException;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import org.springframework.stereotype.Service;

@Service
public class GetContentCreatorByIdUseCase {

    private final ContentCreatorRepository repository;

    public GetContentCreatorByIdUseCase(ContentCreatorRepository repository) {
        this.repository = repository;
    }

    public ContentCreator execute(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found: " + id));
    }
}
