package ca.umanitoba.comp3350.cashyy.persistence;

import java.util.List;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;

/**
 * Defines how expenses are stored and retrieved.
 */
public interface ExpensePersistence {
    /**
     * Adds an expense to the store.
     *
     * @throws NullPointerException    if expense is null
     * @throws DuplicateEntryException if an expense with the same ID is already stored
     */
    void addExpense(Expense expense);

    /**
     * Adds an expense that has a receipt uri
     */
    void addExpense(Expense expense, String uri);

    /**
     * Returns a list of all stored expenses.
     */
    List<Expense> fetchExpenses();

    /**
     * Deletes the expense with the matching ID.
     *
     * @return true if the expense was removed, or false if it was not found
     * @throws NullPointerException if expense is null
     */
    boolean deleteExpense(Expense expense);

    /**
     * Updates the expense with the matching ID.
     *
     * @return true if the expense was updated, or false if it was not found
     * @throws NullPointerException if expense is null
     */
    boolean updateExpense(Expense expense);
}
