package ca.umanitoba.comp3350.cashyy.business;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;

/**
 * Manages saved expenses using the supplied store.
 */
public final class ExpenseDBService {
    private final ExpensePersistence persistence;

    /**
     * Creates a service using the supplied expense store.
     */
    public ExpenseDBService(ExpensePersistence persistence) {
        this.persistence = Objects.requireNonNull(persistence);
    }

    /**
     * Adds an expense to the store.
     */
    public void addExpense(Expense expense) {
        persistence.addExpense(expense);
    }

    public void addExpense(Expense expense, String uri) {
        persistence.addExpense(expense, uri);
    }


    /**
     * Returns a list of all stored expenses.
     */
    public List<Expense> getExpenses() {
        return persistence.fetchExpenses();
    }

    /**
     * Finds an expense by ID.
     *
     * @param id the expense ID to look for
     * @return the expense, or null if it was not found
     */
    public Expense getExpense(long id) {
        Expense found = null;
        Iterator<Expense> expenses = persistence.fetchExpenses().iterator();
        while (found == null && expenses.hasNext()) {
            Expense candidate = expenses.next();
            if (candidate.getId() == id) {
                found = candidate;
            }
        }
        return found;
    }

    /**
     * Deletes an expense by ID. Returns false if it was not found.
     */
    public boolean deleteExpense(Expense expense) {
        return persistence.deleteExpense(expense);
    }

    /**
     * Updates a saved expense. Returns false if it was not found.
     */
    public boolean updateExpense(Expense expense) {
        return persistence.updateExpense(expense);
    }

    /**
     * Returns the total spent, or zero if there are no expenses.
     */
    public double getTotalSpent() {
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : persistence.fetchExpenses()) {
            // Add prices as decimals to avoid rounding errors such as 0.10 + 0.20.
            total = total.add(BigDecimal.valueOf(expense.getAmount()));
        }
        return total.doubleValue();
    }
}
