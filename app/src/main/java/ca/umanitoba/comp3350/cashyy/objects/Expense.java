package ca.umanitoba.comp3350.cashyy.objects;

import java.time.LocalDate;

import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidNoteException;

public class Expense {
    private static long counter = 1;

    private long id;
    private String merchant;
    private LocalDate purchaseDate;
    private double amount;
    private ExpenseCategory category;
    private String notes;

    public Expense(String merchant, double amount, LocalDate purchaseDate, ExpenseCategory category, String notes)
            throws InvalidMerchantNameException, InvalidAmountException, InvalidDateException, InvalidCategoryException, InvalidNoteException {
        if (merchant == null || merchant.trim().isBlank()) {
            throw new InvalidMerchantNameException();
        }
        if (purchaseDate == null) {
            throw new InvalidDateException();
        }
        if (category == null) {
            throw new InvalidCategoryException();
        }
        if (amount < 0) {
            throw new InvalidAmountException();
        }
        if (notes == null) {
            throw new InvalidNoteException();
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