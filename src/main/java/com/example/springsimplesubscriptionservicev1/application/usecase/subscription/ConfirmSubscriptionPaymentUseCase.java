package com.example.springsimplesubscriptionservicev1.application.usecase.subscription;

import com.example.springsimplesubscriptionservicev1.application.port.out.PaymentGateway;
import com.example.springsimplesubscriptionservicev1.domain.exception.BusinessRuleException;
import com.example.springsimplesubscriptionservicev1.domain.exception.ResourceNotFoundException;
import com.example.springsimplesubscriptionservicev1.domain.model.Subscription;
import com.example.springsimplesubscriptionservicev1.domain.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;

@Service
public class ConfirmSubscriptionPaymentUseCase {

    private final PaymentGateway paymentGateway;
    private final SubscribeToCreatorUseCase subscribeToCreatorUseCase;

    public ConfirmSubscriptionPaymentUseCase(PaymentGateway paymentGateway, SubscribeToCreatorUseCase subscribeToCreatorUseCase) {
        this.paymentGateway = paymentGateway;
        this.subscribeToCreatorUseCase = subscribeToCreatorUseCase;
    }

    public Subscription execute(Long userId, String sessionId) {
        PaymentGateway.PaymentSession session = paymentGateway.getSession(sessionId);

        if (!session.paymentStatus().equalsIgnoreCase("paid")) {
            throw new BusinessRuleException("Subscription payment is not complete");
        }

        if (!userId.equals(session.userId())) {
            throw new ResourceNotFoundException("Session does not belong to current user");
        }

        if (session.creatorId() == null) {
            throw new BusinessRuleException("Subscription session missing creator metadata");
        }

        return subscribeToCreatorUseCase.execute(userId, session.creatorId());
    }
}
