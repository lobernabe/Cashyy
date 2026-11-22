package ca.umanitoba.comp3350.cashyy.objects;

import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidNoteException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * Stores the details and ID of an expense.
 */
public final class Expense {

    /**
     * Largest amount accepted when entering or editing an expense.
     */
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999.99");

    private long id;
    private final String merchant;
    private final LocalDate purchaseDate;
    private final BigDecimal amount;
    private final Category category;
    private final String notes;
    private final String receiptReference;

    /**
     * Copies the validated builder snapshot; callers create expenses through
     * ExpenseBuilder.
     */
    private Expense(ExpenseBuilder builder) {
        id = builder.id;
        merchant = builder.merchant;
        amount = builder.amount;
        purchaseDate = builder.purchaseDate;
        category = builder.category;
        notes = builder.notes;
        receiptReference = builder.receiptReference;
    }

    /**
     * Builds an expense through fluent setters. Supply merchant, amount,
     * purchase date, and category before calling {@link #build()}. The ID
     * defaults to zero so storage can allocate it on insert.
     */
    public static final class ExpenseBuilder {

        private long id;
        private String merchant;
        private BigDecimal amount;
        private LocalDate purchaseDate;
        private Category category;
        private String notes = "";
        private String receiptReference;

        /**
         * Supplies an explicit storage ID. Zero leaves the ID unassigned.
         */
        public ExpenseBuilder id(long value) {
            if (value < 0) {
                throw new IllegalArgumentException("Expense ID must not be negative.");
            }

            id = value;
            return this;
        }

        /**
         * Rejects a missing merchant and removes surrounding whitespace.
         */
        public ExpenseBuilder merchant(String value) {
            if (value == null || value.isBlank()) {
                throw new InvalidMerchantNameException();
            }

            merchant = value.trim();
            return this;
        }

        /**
         * Parses an exact decimal from zero through {@link Expense#MAX_AMOUNT},
         * inclusive, and rejects fractional cents.
         *
         * @param text the amount entered in an expense form
         * @return this builder with the amount set
         * @throws InvalidAmountException if the amount is missing, malformed,
         * or outside the supported range or precision
         */
        public ExpenseBuilder amount(String text) {
            if (text == null) {
                throw new InvalidAmountException();
            }

            BigDecimal decimal;
            try {
                decimal = new BigDecimal(text.trim()).stripTrailingZeros();
            } catch (NumberFormatException | ArithmeticException exception) {
                throw new InvalidAmountException();
            }
            if (decimal.signum() < 0 || decimal.compareTo(MAX_AMOUNT) > 0 || decimal.scale() > 2) {
                throw new InvalidAmountException();
            }

            amount = decimal.setScale(2);
            return this;
        }

        /**
         * Restores a persisted amount, including legacy values outside the
         * current input limits. Adds trailing zeros as needed for a minimum
         * scale of two.
         *
         * @param value the decoded amount from storage
         * @return this builder with the stored amount set
         * @throws NullPointerException if {@code value} is null
         */
        public ExpenseBuilder storedAmount(BigDecimal value) {
            Objects.requireNonNull(value, "Stored amount must not be null.");

            amount = value.setScale(Math.max(2, value.scale()));
            return this;
        }

        /**
         * Parses the ISO date text shown on an expense screen.
         */
        public ExpenseBuilder purchaseDate(String text) {
            if (text == null) {
                throw new InvalidDateException();
            }

            try {
                purchaseDate = LocalDate.parse(text);
            } catch (DateTimeParseException exception) {
                throw new InvalidDateException();
            }

            return this;
        }

        /**
         * Requires a category value.
         */
        public ExpenseBuilder category(Category value) {
            if (value == null) {
                throw new InvalidCategoryException();
            }

            category = value;
            return this;
        }

        /**
         * Sets the note text. The builder defaults to an empty string and
         * rejects null.
         */
        public ExpenseBuilder notes(String value) {
            if (value == null) {
                throw new InvalidNoteException();
            }

            notes = value;
            return this;
        }

        /**
         * Sets an optional receipt reference; null represents no receipt.
         */
        public ExpenseBuilder receiptReference(String value) {
            receiptReference = value;
            return this;
        }

        /**
         * Constructs the expense after checking that all required fields were
         * supplied.
         *
         * @return an expense with the builder's current values
         * @throws InvalidMerchantNameException if the merchant is missing
         * @throws InvalidAmountException if the amount is missing
         * @throws InvalidDateException if the purchase date is missing
         * @throws InvalidCategoryException if the category is missing
         */
        public Expense build() {
            if (merchant == null) {
                throw new InvalidMerchantNameException();
            }
            if (amount == null) {
                throw new InvalidAmountException();
            }
            if (purchaseDate == null) {
                throw new InvalidDateException();
            }
            if (category == null) {
                throw new InvalidCategoryException();
            }
            return new Expense(this);
        }
    }

    /**
     * Copies all attributes into a builder for edits or reconstruction.
     */
    public ExpenseBuilder toBuilder() {
        ExpenseBuilder builder = new ExpenseBuilder();
        builder.id = id;
        builder.merchant = merchant;
        builder.amount = amount;
        builder.purchaseDate = purchaseDate;
        builder.category = category;
        builder.notes = notes;
        builder.receiptReference = receiptReference;
        return builder;
    }

    /**
     * Assigns the generated storage ID after a successful insertion.
     *
     * @param assignedId the positive ID generated by storage
     * @throws IllegalStateException if an ID is already assigned or
     * {@code assignedId} is not positive
     */
    public void assignId(long assignedId) {
        if (id != 0 || assignedId <= 0) {
            throw new IllegalStateException(
                    "Only an unsaved expense can receive a positive storage ID.");
        }

        id = assignedId;
    }

    /**
     * Returns the expense ID (zero until inserted).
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
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Returns the date of the purchase.
     */
    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    /**
     * Returns the category.
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Returns the purchase notes, or an empty string when no notes were
     * entered.
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Returns the receipt reference, or null when no receipt was attached.
     */
    public String getReceiptUriString() {
        return receiptReference;
    }
}
