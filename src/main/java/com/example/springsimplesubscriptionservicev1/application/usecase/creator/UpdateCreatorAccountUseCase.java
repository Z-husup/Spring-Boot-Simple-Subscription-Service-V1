package com.example.springsimplesubscriptionservicev1.application.usecase.creator;

import com.example.springsimplesubscriptionservicev1.domain.exception.ResourceNotFoundException;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateCreatorAccountUseCase {

    private final ContentCreatorRepository repository;

    public UpdateCreatorAccountUseCase(ContentCreatorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ContentCreator execute(Long userId, CreatorAccountUpdateRequest request) {
        ContentCreator creator = repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found for user: " + userId));

        creator.updateDetails(request.displayName(), request.bio(), request.avatarUrl(), request.monthlyPrice());
        return repository.save(creator);
    }

    public record CreatorAccountUpdateRequest(String displayName, String bio, String avatarUrl, double monthlyPrice) {
    }
}
