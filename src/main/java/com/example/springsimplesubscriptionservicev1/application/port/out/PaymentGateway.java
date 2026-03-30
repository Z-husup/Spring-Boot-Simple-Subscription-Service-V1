package com.example.springsimplesubscriptionservicev1.application.port.out;

public interface PaymentGateway {

    CheckoutSession createSubscriptionSession(CreateSubscriptionSessionCommand command);

    PaymentSession getSession(String sessionId);

    record CreateSubscriptionSessionCommand(
            String currency,
            String successUrl,
            String cancelUrl,
            long unitAmountCents,
            String productName,
            String clientReferenceId,
            Long creatorId,
            Long userId
    ) {
    }

    record CheckoutSession(String sessionId, String checkoutUrl) {
    }

    record PaymentSession(String sessionId, String paymentStatus, Long creatorId, Long userId) {
    }
}
