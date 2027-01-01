package enums;

/**
 * RESERVE and RELEASE only move money between available and reserved, so they create no Transaction.
 * UNDO_DEBIT and UNDO_CREDIT roll back a trade that failed midway and remove its Transaction.
 */
public enum WalletOperation {
    DEPOSIT,
    WITHDRAW,
    CREDIT,
    DEBIT,
    RESERVE,
    RELEASE,
    UNDO_DEBIT,
    UNDO_CREDIT
}
