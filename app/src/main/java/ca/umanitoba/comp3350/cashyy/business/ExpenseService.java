package ca.umanitoba.comp3350.cashyy.business;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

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
     * Saves a built expense and returns it with its storage identity.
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
     * Deletes the stored expense matching the supplied expense's ID. Returns
     * false if it was not found.
     */
    public boolean deleteExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be null.");

        return expensePersistence.deleteExpense(expense);
    }

    /**
     * Updates a saved expense. Returns false if it was not found.
     */
    public boolean updateExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be null.");

        return expensePersistence.updateExpense(expense);
    }

    /** Totals the supplied expenses using decimal arithmetic. An empty list totals zero. */
    public double getTotalSpent(List<Expense> expenses) {
        Objects.requireNonNull(expenses, "Expenses must not be null.");

        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : expenses) {
            // Add prices as decimals to avoid rounding errors such as 0.10 + 0.20.
            total = total.add(BigDecimal.valueOf(expense.getAmount()));
        }
        return total.doubleValue();
    }
}
