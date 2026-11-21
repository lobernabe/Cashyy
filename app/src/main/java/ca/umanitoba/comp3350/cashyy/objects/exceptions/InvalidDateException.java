package ca.umanitoba.comp3350.cashyy.objects.exceptions;

/**
 * Thrown when an expense date is missing or invalid.
 */
public class InvalidDateException extends InvalidExpenseException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public InvalidDateException() {
        super("A valid purchase date is required.");
    }
}
