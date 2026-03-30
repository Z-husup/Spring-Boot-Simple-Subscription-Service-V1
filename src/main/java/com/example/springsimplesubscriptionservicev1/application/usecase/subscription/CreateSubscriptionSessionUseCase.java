package com.example.springsimplesubscriptionservicev1.application.usecase.subscription;

import com.example.springsimplesubscriptionservicev1.application.port.out.PaymentGateway;
import com.example.springsimplesubscriptionservicev1.domain.exception.ResourceNotFoundException;
import com.example.springsimplesubscriptionservicev1.domain.model.ContentCreator;
import com.example.springsimplesubscriptionservicev1.domain.repository.ContentCreatorRepository;
import com.example.springsimplesubscriptionservicev1.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class CreateSubscriptionSessionUseCase {

    private final ContentCreatorRepository creatorRepository;
    private final UserRepository userRepository;
    private final PaymentGateway paymentGateway;

    public CreateSubscriptionSessionUseCase(ContentCreatorRepository creatorRepository, UserRepository userRepository, PaymentGateway paymentGateway) {
        this.creatorRepository = creatorRepository;
        this.userRepository = userRepository;
        this.paymentGateway = paymentGateway;
    }

    public CheckoutSessionResult execute(Long userId, Long creatorId, String successUrl, String cancelUrl) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        ContentCreator creator = creatorRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found: " + creatorId));

        long cents = Math.round(creator.getMonthlyPrice() * 100);
        PaymentGateway.CheckoutSession session = paymentGateway.createSubscriptionSession(
                new PaymentGateway.CreateSubscriptionSessionCommand(
                        "usd",
                        successUrl,
                        cancelUrl,
                        cents,
                        creator.getDisplayName(),
                        String.valueOf(userId) + "-" + creatorId,
                        creator.getId(),
                        userId
                )
        );

        return new CheckoutSessionResult(session.sessionId(), session.checkoutUrl());
    }

    public record CheckoutSessionResult(String sessionId, String checkoutUrl) {
    }
}
