package ca.umanitoba.comp3350.cashyy.business;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.Messages;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Manages saved expenses using the supplied store.
 */
public final class ExpenseService {

    private final ExpensePersistence expensePersistence;

    /**
     * Creates a service using the supplied expense store.
     */
    public ExpenseService(ExpensePersistence expensePersistence) {
        Objects.requireNonNull(expensePersistence, "Expense persistence must not be null.");

        this.expensePersistence = expensePersistence;
    }

    /**
     * Returns a list of all stored expenses.
     */
    public List<Expense> getExpenses() {
        return expensePersistence.fetchExpenses();
    }

    /**
     * Saves a built expense, including its optional receipt reference.
     *
     * @param expense the expense to store
     * @return the supplied expense with its storage ID
     */
    public Expense addExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be null.");

        expensePersistence.addExpense(expense);
        return expense;
    }

    /**
     * Finds an expense by ID.
     *
     * @param id the expense ID to look for
     * @return the expense, or null if it was not found
     */
    public Expense getExpense(long id) {
        return expensePersistence.fetchExpense(id);
    }

    /**
     * Deletes the stored expense by ID.
     *
     * @param id the expense's storage ID
     * @return {@code true} if the expense was removed, or {@code false} if the
     * ID is absent
     */
    public boolean deleteExpense(long id) {
        return expensePersistence.deleteExpense(id);
    }

    /**
     * Updates the expense with the supplied ID and preserves its stored receipt
     * reference.
     *
     * @param expense the replacement expense details
     * @return {@code true} if the expense was updated, or {@code false} if the
     * ID is absent
     */
    public boolean updateExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be null.");

        return expensePersistence.updateExpense(expense);
    }

    /**
     * Totals an existing expense snapshot using decimal arithmetic.
     *
     * @param expenses the expenses to include
     * @return the exact decimal sum, or zero for an empty list
     */
    public BigDecimal getTotalSpent(List<Expense> expenses) {
        Objects.requireNonNull(expenses, "Expenses must not be null.");

        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Expense expense : expenses) {
            total = total.add(expense.getAmount());
        }
        return total;
    }

    /**
     * Returns list of expenses filtered by given category's Id.
     * @param category      category based on which the list is being filtered.
     * @return              List of filtered expenses.
     */
    public List<Expense> getFilteredExpensesByCategory(Category category) {
        return expensePersistence.fetchExpenses().stream()
                .filter(e -> e.getCategory().getId() == category.getId())
                .collect(Collectors.toList());
    }

    /**
     * Returns list of expenses filtered by given dates (inclusive).
     * @param startDate     start date for the filter (inclusive)
     * @param endDate       end date for the filter (inclusive)
     * @return              list of filtered expenses.
     */
    public List<Expense> getFilteredExpensesByDate(LocalDate startDate, LocalDate endDate) {
        return expensePersistence.fetchExpenses().stream()
                .filter(e -> {
                    LocalDate date = e.getPurchaseDate();
                    return !date.isBefore(startDate) && !date.isAfter(endDate);
                })
                .collect(Collectors.toList());
    }
}
