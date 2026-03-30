package com.example.springsimplesubscriptionservicev1.application.usecase.creator;

import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchContentCreatorsUseCase {

    private final ContentCreatorRepository repository;

    public SearchContentCreatorsUseCase(ContentCreatorRepository repository) {
        this.repository = repository;
    }

    public List<ContentCreator> execute(String query) {
        if (query == null || query.isBlank()) {
            return repository.findAll();
        }
        return repository.searchByName(query.trim());
    }
}
