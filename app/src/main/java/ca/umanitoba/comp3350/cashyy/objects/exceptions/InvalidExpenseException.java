package ca.umanitoba.comp3350.cashyy.objects.exceptions;

/**
 * Base type for invalid expense details; UI messages are mapped in
 * presentation.
 */
public abstract class InvalidExpenseException extends IllegalArgumentException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    protected InvalidExpenseException(String message) {
        super(message);
    }
}
