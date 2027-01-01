package entities;

import enums.WalletOperation;

import java.math.BigDecimal;

/**
 * What a wallet request asked for. Used to detect an idempotency key reused for a different request.
 * reference is the payment source, order id or trade id, depending on the operation.
 */
public record TransactionRequest(WalletOperation operation, BigDecimal amount, String reference) {
}
