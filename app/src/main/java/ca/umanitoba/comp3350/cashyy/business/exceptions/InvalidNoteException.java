package ca.umanitoba.comp3350.cashyy.business.exceptions;

public class InvalidNoteException extends RuntimeException {
    public InvalidNoteException(String message) {
        super(message);
    }
}
