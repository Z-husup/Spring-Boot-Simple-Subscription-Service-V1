package com.example.springsimplesubscriptionservicev1.application.usecase.creator;

import com.example.springsimplesubscriptionservicev1.domain.exception.DuplicateResourceException;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateContentCreatorUseCase {

    private final ContentCreatorRepository repository;

    public CreateContentCreatorUseCase(ContentCreatorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ContentCreator execute(String handle, String displayName, String bio, String avatarUrl, double monthlyPrice) {
        repository.findByHandle(handle).ifPresent(creator -> {
            throw new DuplicateResourceException("Creator handle already exists: " + handle);
        });
        ContentCreator creator = new ContentCreator(handle, displayName, bio, avatarUrl, monthlyPrice);
        return repository.save(creator);
    }
}
