package ca.umanitoba.comp3350.cashyy.persistence.exceptions;

/**
 * A storage operation failed; the original failure is retained for diagnostics.
 */
public final class StorageException extends RuntimeException {

    /**
     * Describes a failed storage operation and retains its original cause.
     */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
