package ca.umanitoba.comp3350.cashyy.objects;

import java.time.LocalDate;

import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidMerchantNameException;

public class Expense {
    private static long counter = 0;

    private long id;
    private String merchant;
    private LocalDate purchaseDate;
    private double amount;
    private ExpenseCategory category;
    private String notes;

    public Expense(String merchant, double amount, LocalDate purchaseDate, ExpenseCategory category, String notes)
            throws InvalidMerchantNameException, InvalidCategoryException, InvalidDateException, InvalidAmountException {
        if (merchant == null || merchant.trim().isEmpty()) {
            throw new IllegalArgumentException("Merchant can not be empty.");
        }
        if (purchaseDate == null) {
            throw new IllegalArgumentException("Purchase date can not be null.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category can not be empty.");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Amount can not be negative.");
        }

        this.id = counter++;
        this.merchant = merchant;
        this.purchaseDate = purchaseDate;
        this.amount = amount;
        this.category = category;
        this.notes = notes;
    }

    public long getId() { return this.id; }

    public String getMerchantName() {
        return this.merchant;
    }

    public double getAmount() {
        return this.amount;
    }

    public LocalDate getPurchaseDate() {
        return this.purchaseDate;
    }

    public ExpenseCategory getCategory() {
        return this.category;
    }

    public String getNotes() {
        return this.notes;
    }
}