package ca.umanitoba.comp3350.cashyy.business.exceptions;

/**
 * Thrown when no text can be read from the receipt.
 */
public class EmptyReceiptException extends RuntimeException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public EmptyReceiptException() {
        super("The receipt contains no readable text.");
    }
}
