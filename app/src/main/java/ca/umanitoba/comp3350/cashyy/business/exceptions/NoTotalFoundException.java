package ca.umanitoba.comp3350.cashyy.business.exceptions;

/**
 * Thrown when no total can be read from the receipt.
 */
public class NoTotalFoundException extends RuntimeException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public NoTotalFoundException() {
        super("No valid total was found in the receipt.");
    }
}
