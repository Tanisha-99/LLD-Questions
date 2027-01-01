package entities;

import enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

/** tradeId is null for deposits and withdrawals. */
public record Transaction(String id, String userId, String tradeId, BigDecimal amount,
                          TransactionType transactionType, Instant createdAt) {
}
