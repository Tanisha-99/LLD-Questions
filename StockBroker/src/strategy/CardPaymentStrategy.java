package strategy;

import exceptions.PaymentFailedException;

import java.math.BigDecimal;

/** Takes a token from the card gateway, so the card number never enters this system. */
public record CardPaymentStrategy(String cardToken) implements PaymentStrategy {
    @Override
    public void pay(BigDecimal amount) {
        // A real implementation would call the card gateway here.
        if (cardToken == null || cardToken.isBlank()) {
            throw new PaymentFailedException("Invalid card token");
        }
    }

    @Override
    public String source() {
        return "CARD:" + cardToken;
    }
}
