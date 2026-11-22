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
     * @param expense the expense to store
     * @throws NullPointerException if {@code expense} is null
     * @throws StorageException if the category has no storage ID or the insert
     * fails
     * @throws DuplicateEntryException if its ID is already stored
     */
    void addExpense(Expense expense);

    /**
     * Reads all stored expenses.
     *
     * @return a snapshot ordered by ID
     * @throws StorageException if the store cannot be read
     */
    List<Expense> fetchExpenses();

    /**
     * Looks up a stored expense by ID.
     *
     * @param id the expense's storage ID
     * @return the expense, or {@code null} if the ID is absent
     * @throws StorageException if the store cannot be read
     */
    Expense fetchExpense(long id);

    /**
     * Deletes the expense with the matching ID.
     *
     * @param id the expense's storage ID
     * @return {@code true} if the expense was removed, or {@code false} if the
     * ID is absent
     * @throws StorageException if the deletion fails
     */
    boolean deleteExpense(long id);

    /**
     * Updates details for the matching ID and preserves the stored receipt
     * reference.
     *
     * @param expense the replacement details, including the storage ID
     * @return {@code true} if the expense was updated, or {@code false} if the
     * ID is absent
     * @throws NullPointerException if {@code expense} is null
     * @throws StorageException if the category has no storage ID or the update
     * fails
     */
    boolean updateExpense(Expense expense);
}
