package com.example.springsimplesubscriptionservicev1.application.usecase.creator;

import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetAllContentCreatorsUseCase {

    private final ContentCreatorRepository repository;

    public GetAllContentCreatorsUseCase(ContentCreatorRepository repository) {
        this.repository = repository;
    }

    public List<ContentCreator> execute() {
        return repository.findAll();
    }
}
