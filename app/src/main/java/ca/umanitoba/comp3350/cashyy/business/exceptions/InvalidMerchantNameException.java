package ca.umanitoba.comp3350.cashyy.business.exceptions;

public class InvalidMerchantNameException extends RuntimeException {
    public InvalidMerchantNameException(String message) {
        super(message);
    }
}
