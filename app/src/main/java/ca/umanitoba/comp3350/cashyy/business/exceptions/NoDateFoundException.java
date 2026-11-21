package ca.umanitoba.comp3350.cashyy.business.exceptions;

/**
 * Thrown when no date can be read from the receipt.
 */
public class NoDateFoundException extends RuntimeException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public NoDateFoundException() {
        super("No supported purchase date was found in the receipt.");
    }
}
