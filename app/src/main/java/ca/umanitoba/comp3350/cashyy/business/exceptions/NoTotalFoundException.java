package ca.umanitoba.comp3350.cashyy.business.exceptions;

public class NoTotalFoundException extends RuntimeException {
    public NoTotalFoundException(String message) {
        super(message);
    }
}
