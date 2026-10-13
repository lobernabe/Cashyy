package ca.umanitoba.comp3350.cashyy.objects;

import java.time.LocalDate;

public class Expense {
    private static long counter = 0;

    private long id;
    private String merchant;
    private LocalDate purchaseDate;
    private double amount;
    private ExpenseCategory category;
    private String notes;

    public Expense(String merchant, LocalDate purchaseDate, ExpenseCategory category, double amount, String notes) {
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
}