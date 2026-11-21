package ca.umanitoba.comp3350.cashyy.business.exceptions;

/**
 * Thrown when a receipt date is invalid.
 */
public class InvalidReceiptDateException extends RuntimeException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public InvalidReceiptDateException() {
        super("The receipt contains an invalid purchase date.");
    }
}
