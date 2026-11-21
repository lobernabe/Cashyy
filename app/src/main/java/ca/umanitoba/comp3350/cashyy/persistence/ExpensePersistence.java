package ca.umanitoba.comp3350.cashyy.persistence;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

import java.util.List;

/**
 * Defines how expenses are stored and retrieved.
 */
public interface ExpensePersistence {

    /**
     * Adds an expense and assigns its storage ID if it does not have one yet.
     *
     * @throws NullPointerException if expense is null
     * @throws StorageException if the category has no storage ID or the write fails
     * @throws DuplicateEntryException if an expense with the same ID is already
     * stored
     */
    void addExpense(Expense expense);

    /** Returns a snapshot of stored expenses ordered by ID. */
    List<Expense> fetchExpenses();

    /** Returns the stored expense with this ID, or null if it is absent. */
    Expense fetchExpense(long id);

    /**
     * Deletes the expense with the matching ID.
     *
     * @return true if the expense was removed, or false if it was not found
     * @throws NullPointerException if expense is null
     */
    boolean deleteExpense(Expense expense);

    /**
     * Updates details for the matching ID and preserves the stored receipt reference.
     *
     * @return true if the expense was updated, or false if it was not found
     * @throws NullPointerException if expense is null
     * @throws StorageException if the category has no storage ID or the write fails
     */
    boolean updateExpense(Expense expense);
}
