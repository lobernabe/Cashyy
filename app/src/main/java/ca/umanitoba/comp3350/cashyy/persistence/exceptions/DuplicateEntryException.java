package ca.umanitoba.comp3350.cashyy.persistence.exceptions;

/**
 * A record with the same storage ID already exists. Name rules belong to
 * business logic.
 */
public final class DuplicateEntryException extends IllegalArgumentException {

    /**
     * Supplies the diagnostic message for a duplicate storage ID.
     */
    public DuplicateEntryException() {
        super("A record with this ID already exists.");
    }
}
