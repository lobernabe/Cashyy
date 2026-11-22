package ca.umanitoba.comp3350.cashyy.objects.exceptions;

/**
 * Thrown when an expense has no category.
 */
public class InvalidCategoryException extends InvalidExpenseException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public InvalidCategoryException() {
        super("An expense category is required.");
    }
}
