package ca.umanitoba.comp3350.cashyy.objects;

import android.net.Uri;
import java.time.LocalDate;

import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidNoteException;

/**
 * Stores the details and ID of an expense.
 */
public final class Expense {
    private static long nextId = 1;

    private final long id;
    private final String merchant;
    private final LocalDate purchaseDate;
    private final double amount;
    private final ExpenseCategory category;
    private final String notes;

    private Uri receiptUri;

    /**
     * Creates an expense with a new ID. The expense is not saved until it is added to a store.
     *
     * @param merchant     merchant name; leading and trailing spaces are removed
     * @param amount       purchase amount; zero is allowed
     * @param purchaseDate date of the purchase
     * @param category     spending category
     * @param notes        purchase notes; use an empty string for no notes
     * receiptUri   Uri for receipt image; use an empty string for no receipt
     * @throws InvalidMerchantNameException if the merchant is null or blank
     * @throws InvalidAmountException       if the amount is negative, NaN, or infinite
     * @throws InvalidDateException         if the date is null
     * @throws InvalidCategoryException     if the category is null
     * @throws InvalidNoteException         if notes are null
     */
    public Expense(String merchant, double amount, LocalDate purchaseDate,
                   ExpenseCategory category, String notes) {
        this(nextId++, merchant, amount, purchaseDate, category, notes);
    }

    /**
     * Checks the expense details and keeps the supplied ID.
     */
    public Expense(long id, String merchant, double amount, LocalDate purchaseDate,
                    ExpenseCategory category, String notes) {
        if (merchant == null || merchant.trim().isEmpty()) {
            throw new InvalidMerchantNameException();
        }
        if (purchaseDate == null) {
            throw new InvalidDateException();
        }
        if (category == null) {
            throw new InvalidCategoryException();
        }
        if (!Double.isFinite(amount) || amount < 0) {
            throw new InvalidAmountException();
        }
        if (notes == null) {
            throw new InvalidNoteException();
        }

        this.id = id;
        this.merchant = merchant.trim();
        this.purchaseDate = purchaseDate;
        this.amount = amount;
        this.category = category;
        this.notes = notes;
    }

    /**
     * Returns an edited copy with the same ID, leaving the original expense unchanged.
     * Uses the same validation rules as the constructor.
     */
    public Expense withDetails(String merchant, double amount, LocalDate purchaseDate,
                               ExpenseCategory category, String notes) {
        Expense updated = new Expense(id, merchant, amount, purchaseDate, category, notes);
        updated.addReceiptUri(this.receiptUri);
        return updated;
    }
    public void addReceiptUri(Uri uri) {
        receiptUri = uri;
    }

    // returns the string of the uri (temporary)
    public String getReceiptUriString() {
        String returnString = null;
        if (receiptUri != null) {
            returnString = receiptUri.toString();
        }
        return returnString;
    }

    /**
     * Returns the expense ID.
     */
    public long getId() {
        return id;
    }

    /**
     * Returns the merchant name.
     */
    public String getMerchantName() {
        return merchant;
    }

    /**
     * Returns the purchase amount.
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Returns the date of the purchase.
     */
    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    /**
     * Returns the expense category.
     */
    public ExpenseCategory getCategory() {
        return category;
    }

    /**
     * Returns the purchase notes, or an empty string when no notes were entered.
     */
    public String getNotes() {
        return notes;
    }
}
