package strategy;

import exceptions.PaymentFailedException;

import java.math.BigDecimal;

public record UpiPaymentStrategy(String upiId) implements PaymentStrategy {
    @Override
    public void pay(BigDecimal amount) {
        // A real implementation would call the UPI gateway here.
        if (upiId == null || !upiId.contains("@")) {
            throw new PaymentFailedException("Invalid UPI id");
        }
    }

    @Override
    public String source() {
        return "UPI:" + upiId;
    }
}
