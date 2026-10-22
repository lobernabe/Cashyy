package ca.umanitoba.comp3350.cashyy.business.exceptions;

public class InvalidReceiptDateException extends RuntimeException {
    public InvalidReceiptDateException(String message) {
        super(message);
    }
}
