package ca.umanitoba.comp3350.cashyy.objects.exceptions;

/**
 * Thrown when an amount is missing, outside the supported range, or invalid as
 * currency input.
 */
public class InvalidAmountException extends InvalidExpenseException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public InvalidAmountException() {
        super("Amount must be finite, between 0 and 999999999.99, and have no fraction of a cent.");
    }
}
