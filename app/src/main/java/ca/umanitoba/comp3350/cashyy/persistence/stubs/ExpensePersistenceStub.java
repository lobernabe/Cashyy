package ca.umanitoba.comp3350.cashyy.persistence.stubs;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;
import ca.umanitoba.comp3350.cashyy.persistence.defaults.DefaultExpenses;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Stores expenses in memory while the app is running. */
public final class ExpensePersistenceStub implements ExpensePersistence {

    private final List<Expense> expenses = new ArrayList<>();
    private long nextId = 1;

    /** Starts a new store with three sample purchases. */
    public ExpensePersistenceStub() {
        this(DefaultExpenses.create(new CategoryPersistenceStub().fetchCategories()));
    }

    /**
     * Starts a store with the given expenses.
     *
     * @throws NullPointerException if the collection or any record is null
     * @throws DuplicateEntryException if two expenses have the same ID
     */
    public ExpensePersistenceStub(Collection<Expense> initialExpenses) {
        Objects.requireNonNull(initialExpenses, "Initial expenses must not be null.");

        for (Expense expense : initialExpenses) {
            addExpense(expense);
        }
    }

    /**
     * Adds an expense to the store.
     *
     * @throws NullPointerException if expense is null
     * @throws DuplicateEntryException if an expense with the same ID is already stored
     */
    @Override
    public void addExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be null.");

        requireSavedCategory(expense);

        if (findExpenseIndex(expense.getId()) >= 0) {
            throw new DuplicateEntryException();
        }
        if (expense.getId() == 0) {
            expense.assignId(nextId);
        }
        nextId = Math.max(nextId, expense.getId() + 1);
        expenses.add(expense);
    }

    /** Returns a list of all stored expenses. */
    @Override
    public List<Expense> fetchExpenses() {
        List<Expense> snapshot = new ArrayList<>(expenses);
        snapshot.sort(Comparator.comparingLong(Expense::getId));
        return snapshot;
    }

    /** Returns the stored expense with this ID, or null if it is absent. */
    @Override
    public Expense fetchExpense(long id) {
        int index = findExpenseIndex(id);
        return index >= 0 ? expenses.get(index) : null;
    }

    /**
     * Deletes the expense with the matching ID.
     *
     * @return true if the expense was removed, or false if it was not found
     * @throws NullPointerException if expense is null
     */
    @Override
    public boolean deleteExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be null.");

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
        Objects.requireNonNull(expense, "Expense must not be null.");

        requireSavedCategory(expense);

        int index = findExpenseIndex(expense.getId());
        boolean present = index >= 0;
        if (present) {
            String savedReceipt = expenses.get(index).getReceiptUriString();
            Expense replacement = expense;
            if (!Objects.equals(savedReceipt, expense.getReceiptUriString())) {
                replacement = expense.toBuilder().receiptReference(savedReceipt).build();
            }
            expenses.set(index, replacement);
        }
        return present;
    }

    /** Requires a stored category identity, including one retained on a historical expense. */
    private void requireSavedCategory(Expense expense) {
        if (expense.getCategory().getId() == 0) {
            throw new StorageException("Save the expense category before storing its expense.", null);
        }
    }

    /** Returns the expense's position, or -1 if its ID was not found. */
    private int findExpenseIndex(long id) {
        int index = 0;
        while (index < expenses.size() && expenses.get(index).getId() != id) {
            index++;
        }
        return index < expenses.size() ? index : -1;
    }
}
