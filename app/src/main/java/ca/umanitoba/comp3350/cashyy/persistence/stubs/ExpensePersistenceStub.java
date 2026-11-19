package ca.umanitoba.comp3350.cashyy.persistence.stubs;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;

/**
 * Stores expenses in memory while the app is running.
 */
public final class ExpensePersistenceStub implements ExpensePersistence {
    private final List<Expense> expenses = new ArrayList<>();

    /**
     * Starts a new store with three sample purchases.
     */
    public ExpensePersistenceStub() {
        // THE NEW CATEGORIES HERE WOULD BE FIXED ONCE ACTUAL DB IS IN USE
        this(Arrays.asList(
                new Expense("Campus Cafe", 8.50, LocalDate.of(2026, 10, 1),
                        new Category.CategoryBuilder("Uni Expenses").isCustom(true).build(), "Sample lunch"),
                new Expense("Winnipeg Transit", 3.60, LocalDate.of(2026, 10, 2),
                        new Category.CategoryBuilder("Bus Expenses").isCustom(true).build(), "Sample bus fare"),
                new Expense("Campus Bookstore", 24.95, LocalDate.of(2026, 10, 3),
                        new Category.CategoryBuilder("Books Expenses").isCustom(true).build(), "Sample course supplies")));
    }

    /**
     * Starts a store with the given expenses.
     *
     * @throws NullPointerException    if the collection or any record is null
     * @throws DuplicateEntryException if two expenses have the same ID
     */
    public ExpensePersistenceStub(Collection<Expense> initialExpenses) {
        Objects.requireNonNull(initialExpenses);
        for (Expense expense : initialExpenses) {
            addExpense(expense);
        }
    }

    /**
     * Adds an expense to the store.
     *
     * @throws NullPointerException    if expense is null
     * @throws DuplicateEntryException if an expense with the same ID is already stored
     */
    @Override
    public void addExpense(Expense expense) {
        Objects.requireNonNull(expense);
        if (findExpenseIndex(expense.getId()) >= 0) {
            throw new DuplicateEntryException();
        }
        expenses.add(expense);
    }

    /**
     * Adds an expense to the store.
     *
     * @throws NullPointerException    if expense is null
     * @throws DuplicateEntryException if an expense with the same ID is already stored
     */
    @Override
    public void addExpense(Expense expense, String uri) {
        Objects.requireNonNull(expense);
        if (findExpenseIndex(expense.getId()) >= 0) {
            throw new DuplicateEntryException();
        }
        expenses.add(expense);
    }

    /**
     * Returns a list of all stored expenses.
     */
    @Override
    public List<Expense> fetchExpenses() {
        return new ArrayList<>(expenses);
    }

    /**
     * Deletes the expense with the matching ID.
     *
     * @return true if the expense was removed, or false if it was not found
     * @throws NullPointerException if expense is null
     */
    @Override
    public boolean deleteExpense(Expense expense) {
        Objects.requireNonNull(expense);
        int index = findExpenseIndex(expense.getId());
        boolean present = index >= 0;
        if (present) {
            expenses.remove(index);
        }
        return present;
    }

    /**
     * Updates the expense with the matching ID.
     *
     * @return true if the expense was updated, or false if it was not found
     * @throws NullPointerException if expense is null
     */
    @Override
    public boolean updateExpense(Expense expense) {
        Objects.requireNonNull(expense);
        int index = findExpenseIndex(expense.getId());
        boolean present = index >= 0;
        if (present) {
            expenses.set(index, expense);
        }
        return present;
    }

    /**
     * Returns the expense's position, or -1 if its ID was not found.
     */
    private int findExpenseIndex(long id) {
        int index = 0;
        while (index < expenses.size() && expenses.get(index).getId() != id) {
            index++;
        }
        return index < expenses.size() ? index : -1;
    }
}
