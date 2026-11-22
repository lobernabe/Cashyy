package ca.umanitoba.comp3350.cashyy.business.exceptions;

/**
 * A category already uses the requested name, ignoring case.
 */
public class CategoryAlreadyExistsException extends RuntimeException {

    /**
     * Provides a diagnostic message describing this failure.
     */
    public CategoryAlreadyExistsException() {
        super("A category with this name already exists.");
    }
}
