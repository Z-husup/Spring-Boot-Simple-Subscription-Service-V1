package com.example.springsimplesubscriptionservicev1.infrastructure.web;

import com.example.springsimplesubscriptionservicev1.application.usecase.creator.CreateContentCreatorUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.creator.GetAllContentCreatorsUseCase;
import com.example.springsimplesubscriptionservicev1.application.usecase.creator.GetContentCreatorByIdUseCase;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/creators")
@PreAuthorize("hasRole('ADMIN')")
public class CreatorController {

    private final CreateContentCreatorUseCase createUseCase;
    private final GetAllContentCreatorsUseCase getAllUseCase;
    private final GetContentCreatorByIdUseCase getByIdUseCase;

    public CreatorController(
            CreateContentCreatorUseCase createUseCase,
            GetAllContentCreatorsUseCase getAllUseCase,
            GetContentCreatorByIdUseCase getByIdUseCase
    ) {
        this.createUseCase = createUseCase;
        this.getAllUseCase = getAllUseCase;
        this.getByIdUseCase = getByIdUseCase;
    }

    @PostMapping
    public ResponseEntity<CreatorResponse> create(@RequestBody CreateCreatorRequest request) {
        ContentCreator creator = createUseCase.execute(
                request.handle(),
                request.displayName(),
                request.bio(),
                request.avatarUrl(),
                request.monthlyPrice()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(creator));
    }

    @GetMapping
    public List<CreatorResponse> list() {
        return getAllUseCase.execute().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{creatorId}")
    public CreatorResponse getById(@PathVariable Long creatorId) {
        return toResponse(getByIdUseCase.execute(creatorId));
    }

    private CreatorResponse toResponse(ContentCreator creator) {
        return new CreatorResponse(
                creator.getId(),
                creator.getHandle(),
                creator.getDisplayName(),
                creator.getBio(),
                creator.getAvatarUrl(),
                creator.getMonthlyPrice()
        );
    }

    public record CreateCreatorRequest(String handle, String displayName, String bio, String avatarUrl, double monthlyPrice) {
    }

    public record CreatorResponse(Long id, String handle, String displayName, String bio, String avatarUrl, double monthlyPrice) {
    }
}
