package entities;

import java.math.BigDecimal;
import java.util.Objects;

/** What a request asked for. Used to detect an idempotency key reused for a different request. */
public final class RequestDetails {
    private final TransactionType type;
    private final String sourceUserId;
    private final String destinationUserId;
    private final BigDecimal amount;

    public RequestDetails(TransactionType type, String sourceUserId, String destinationUserId, BigDecimal amount) {
        this.type = Objects.requireNonNull(type);
        this.sourceUserId = sourceUserId;
        this.destinationUserId = destinationUserId;
        this.amount = Objects.requireNonNull(amount);
    }

    public TransactionType getType() {
        return type;
    }

    public String getSourceUserId() {
        return sourceUserId;
    }

    public String getDestinationUserId() {
        return destinationUserId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RequestDetails)) return false;
        RequestDetails other = (RequestDetails) o;
        // compareTo, not equals: BigDecimal.equals treats 10 and 10.00 as different.
        return type == other.type
                && Objects.equals(sourceUserId, other.sourceUserId)
                && Objects.equals(destinationUserId, other.destinationUserId)
                && amount.compareTo(other.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, sourceUserId, destinationUserId, amount.stripTrailingZeros());
    }
}
