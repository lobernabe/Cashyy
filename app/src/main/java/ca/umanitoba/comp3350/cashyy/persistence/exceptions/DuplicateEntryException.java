package ca.umanitoba.comp3350.cashyy.persistence.exceptions;

public class DuplicateEntryException extends RuntimeException {
    public DuplicateEntryException(String message) {
        super(message);
    }
}
