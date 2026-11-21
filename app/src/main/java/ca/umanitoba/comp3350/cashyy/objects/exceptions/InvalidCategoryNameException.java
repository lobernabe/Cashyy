package ca.umanitoba.comp3350.cashyy.objects.exceptions;

/**
 * A category name must contain visible text.
 */
public class InvalidCategoryNameException extends InvalidExpenseException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public InvalidCategoryNameException() {
        super("Category name must not be null or blank.");
    }
}
