package ca.umanitoba.comp3350.cashyy.business;

import android.net.Uri;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidNoteException;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistence;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;

/**
 * Checks form input before adding or updating an expense.
 */
public final class ManualExpenseService {
    private static final int INPUT_COUNT = 5;
    private static final int MERCHANT_INPUT = 0;
    private static final int AMOUNT_INPUT = 1;
    private static final int DATE_INPUT = 2;
    private static final int CATEGORY_INPUT = 3;
    private static final int NOTES_INPUT = 4;

    private final ExpenseDBService database;
    private final CategoryService categoryService;

    /**
     * Creates an expense service using the supplied database.
     */
    public ManualExpenseService(ExpenseDBService database, CategoryService categoryService) {
        this.database = Objects.requireNonNull(database);
        this.categoryService = Objects.requireNonNull(categoryService);
    }

    /**
     * Checks the form and saves an expense. Invalid input leaves the store unchanged.
     *
     * @param inputs merchant, amount, date (yyyy-MM-dd), category name, and notes, in that order
     * @return the newly stored expense
     * @throws IllegalArgumentException     if the array is null or has the wrong length
     * @throws InvalidMerchantNameException if merchant is null or blank
     * @throws InvalidAmountException       if the amount is missing, negative, NaN, infinite, or not a number
     * @throws InvalidDateException         if the date is missing or not a valid ISO date
     * @throws InvalidCategoryException     if the category is missing or unknown
     * @throws InvalidNoteException         if notes are null
     */
    public Expense createExpense(String[] inputs) {
        Expense expense = parseExpense(inputs, null);
        database.addExpense(expense);
        return expense;
    }

    /**
     * Overwritten createExpense method to add an expense that is linked to a receipt object
     */
    public Expense createExpense(String[] inputs, Uri uri) {
        Expense expense = parseExpense(inputs, null);
        expense.addReceiptUri(uri);
        database.addExpense(expense, expense.getReceiptUriString());
        return expense;
    }

    /**
     * Updates an expense while keeping its ID and place in the list.
     * The form uses the same rules as createExpense, but the ID is not part of the form.
     * If the ID is missing, the form is not processed.
     *
     * @param id     ID of the expense to update
     * @param inputs replacement form fields
     * @return the updated expense, or null if it was not found
     */
    public Expense updateExpense(long id, String[] inputs) {
        Expense original = database.getExpense(id);
        Expense updated = null;
        if (original != null) {
            Expense replacement = parseExpense(inputs, original);
            if (database.updateExpense(replacement)) {
                updated = replacement;
            }
        }
        return updated;
    }

    /**
     * Reads the form values and creates an expense, keeping the original ID when editing.
     */
    private Expense parseExpense(String[] inputs, Expense original) {
        if (inputs == null || inputs.length != INPUT_COUNT) {
            throw new IllegalArgumentException();
        }
        if (inputs[MERCHANT_INPUT] == null || inputs[MERCHANT_INPUT].trim().isEmpty()) {
            throw new InvalidMerchantNameException();
        }
        double amount = parseAmount(inputs[AMOUNT_INPUT]);
        LocalDate date = parseDate(inputs[DATE_INPUT]);
        Category category = parseCategory(inputs[CATEGORY_INPUT]);
        Expense expense;
        if (original == null) {
            expense = new Expense(inputs[MERCHANT_INPUT], amount, date, category, inputs[NOTES_INPUT]);
        } else {
            expense = original.withDetails(inputs[MERCHANT_INPUT], amount, date, category,
                    inputs[NOTES_INPUT]);
        }
        return expense;
    }

    /**
     * Reads the amount from the form. Expense checks whether the value is allowed.
     */
    private double parseAmount(String text) {
        double amount;
        try {
            amount = Double.parseDouble(text);
        } catch (NumberFormatException | NullPointerException exception) {
            throw new InvalidAmountException();
        }
        return amount;
    }

    /**
     * Reads a date in yyyy-MM-dd format or reports an invalid date.
     */
    private LocalDate parseDate(String text) {
        if (text == null) {
            throw new InvalidDateException();
        }

        LocalDate date;
        try {
            date = LocalDate.parse(text);
        } catch (DateTimeParseException exception) {
            throw new InvalidDateException();
        }
        return date;
    }

    /**
     * Finds the category matching the form value or reports an invalid category.
     */
    private Category parseCategory(String text) {
        Category category = null;
        try {
            if (this.categoryService.findCategory(text)) {
                category = this.categoryService.fetchCategory(text);
            } else {
                throw new InvalidCategoryException();
            }
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new InvalidCategoryException();
        }
        return category;
    }
}
