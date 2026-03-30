package com.example.springsimplesubscriptionservicev1.application.usecase.creator;

import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.model.User;
import com.example.springsimplesubscriptionservicev1.domain.model.UserRole;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import com.example.springsimplesubscriptionservicev1.application.usecase.user.RegisterUserUseCase;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterCreatorAccountUseCase {

    private final RegisterUserUseCase registerUserUseCase;
    private final ContentCreatorRepository contentCreatorRepository;

    public RegisterCreatorAccountUseCase(RegisterUserUseCase registerUserUseCase, ContentCreatorRepository contentCreatorRepository) {
        this.registerUserUseCase = registerUserUseCase;
        this.contentCreatorRepository = contentCreatorRepository;
    }

    @Transactional
    public ContentCreator execute(String email, String name, String passwordHash, String handle, String displayName, String bio, String avatarUrl, double monthlyPrice) {
        User user = registerUserUseCase.execute(email, name, passwordHash, UserRole.CREATOR);
        ContentCreator creator = new ContentCreator(handle, displayName, bio, avatarUrl, monthlyPrice);
        creator.assignUser(user);
        return contentCreatorRepository.save(creator);
    }
}
