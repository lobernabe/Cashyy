package ca.umanitoba.comp3350.cashyy.objects.exceptions;

/**
 * Thrown when expense notes are null.
 */
public class InvalidNoteException extends InvalidExpenseException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public InvalidNoteException() {
        super("Notes must not be null; use an empty string for no notes.");
    }
}
