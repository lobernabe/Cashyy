package ca.umanitoba.comp3350.cashyy.persistence.stubs;


import java.util.ArrayList;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.InvalidModeException;

public class ExpensePersistenceStub implements ExpensePersistence {
    private final ArrayList<Expense> expenses;

    public ExpensePersistenceStub() {
        expenses = new ArrayList<>();
    }

    //Add Expense Implementation
    //
    //Parameters: The created expense object to add to the database
    //
    //Returns: Nothing
    //
    //throws exceptions for cases expense is null or already exists
    public void addExpense(Expense expense) {
        if (expense == null){
            throw new NullPointerException("Expense cannot be null");
        }

        if(expenses.contains(expense)){
            throw new DuplicateEntryException("Expense already exists");
        }

        expenses.add(expense);
    }
    //Fetch Expense Implementation
    //
    //Parameters: The ID of the expense to fetch in long
    //
    //Returns: the expense if found otherwise null
    public Expense fetchExpense(long expenseID) {
        Expense expense = null;

        for (Expense e : expenses) {
            if (e.getID() == expenseID) {
                expense = e;
                break;
            }
        }

        return expense; //need a clone implementation, this isn't safe
    }

    public ArrayList<Expense> fetchExpenses(){
        return new ArrayList<>(expenses);
    }

    public ArrayList<Expense> fetchExpenses(ExpenseCategory category){
        ArrayList<Expense> categoryExpenses = new ArrayList<>();

        for (Expense e : expenses) {
            if (e.getCategory().equals(category)) {
                categoryExpenses.add(e);
            }
        }

        return categoryExpenses;
    }

    public ArrayList<Expense> fetchExpenses(double amount, int mode) {
        ArrayList<Expense> amountExpenses = new ArrayList<>();

        if (mode != 0 && mode != 1 && mode != -1) {
            throw new InvalidModeException("Invalid mode: must be one of \n1: all values x >= amount\n0: all values x == amount\n-1: all values x <= amount");
        }

        for (Expense e : expenses) {
            switch (mode) {
                case 1:
                    if (e.getAmount() >= amount) {
                        amountExpenses.add(e);
                    }
                    break;
                case 0:
                    if (e.getAmount() == amount) {
                        amountExpenses.add(e);
                    }
                    break;
                case -1:
                    if (e.getAmount() <= amount) {
                        amountExpenses.add(e);
                    }
                    break;
            }
        }

        return amountExpenses;
    }

    public ArrayList<Expense> fetchExpenses(String merchant) {
        ArrayList<Expense> merchantExpenses = new ArrayList<>();

        for (Expense e : expenses) {
            if (e.getMerchantName().equals(merchant)) {
                merchantExpenses.add(e);
            }
        }

        return merchantExpenses;
    }
    //Delete Expense Implementation
    //
    //Parameters: the expense to remove from the database
    //
    //Returns: true if the expense was found and removed, false otherwise
    //
    //throws exceptions for case expense is null
    public boolean deleteExpense(Expense expense) {
        if (expense == null) {
            throw new NullPointerException("Expense cannot be null");
        }

        boolean success = false; //assumes we will not find the expense

        if (expenses.contains(expense)) {
            expenses.remove(expense);
            success = true;
        }

        return success;
    }

}
