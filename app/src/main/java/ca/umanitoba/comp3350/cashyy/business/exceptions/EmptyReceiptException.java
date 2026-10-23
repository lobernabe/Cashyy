package ca.umanitoba.comp3350.cashyy.business.exceptions;

public class EmptyReceiptException extends RuntimeException {
    public EmptyReceiptException(String message) {
        super(message);
    }
}
