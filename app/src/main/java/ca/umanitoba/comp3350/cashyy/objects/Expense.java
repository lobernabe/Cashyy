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

    /**
     * Constructor for an Expense object
     * @param merchant - merchant name
     * @param amount - total amount of expense
     * @param purchaseDate - expense's date of purchase
     * @param category - category of expense
     * @param notes - additional notes for expense
     * @throws InvalidMerchantNameException - null or empty name
     * @throws InvalidDateException - null date
     * @throws InvalidCategoryException - null category
     * @throws InvalidAmountException - amount can not be negative
     * @throws InvalidNoteException - null notes reference
     */
    public Expense(String merchant, double amount, LocalDate purchaseDate, ExpenseCategory category, String notes)
            throws InvalidMerchantNameException, InvalidDateException, InvalidCategoryException, InvalidAmountException, InvalidNoteException {
        if (merchant == null || merchant.trim().isEmpty()) {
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

    /**
     * Getter method for Expense.Id
     * @return - long: expense's Id
     */
    public long getId() { return this.id; }

    /**
     * Getter method for Merchant Name
     * @return - String: name of the merchant
     */
    public String getMerchantName() {
        return this.merchant;
    }

    /**
     * Getter method for amount.
     * @return - double: expense's amount
     */
    public double getAmount() {
        return this.amount;
    }

    /**
     * Getter method for Purchase Date of expense.
     * @return - LocalDate: purchase date of expense.
     */
    public LocalDate getPurchaseDate() {
        return this.purchaseDate;
    }

    /**
     * Getter method for Expense Category.
     * @return - ExpenseCategory: type of expense
     */
    public ExpenseCategory getCategory() {
        return this.category;
    }

    /**
     * Getter method for Notes.
     * @return - String: any added notes with expense.
     */
    public String getNotes() {
        return this.notes;
    }

    public long getID(){return this.id;}
}