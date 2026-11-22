package ca.umanitoba.comp3350.cashyy.objects.exceptions;

/**
 * Thrown when the merchant name is missing or blank.
 */
public class InvalidMerchantNameException extends InvalidExpenseException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public InvalidMerchantNameException() {
        super("Merchant name must not be blank.");
    }
}
