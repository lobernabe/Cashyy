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
            throw new NullPointerException();
        }

        expenses.add(expense);
    }

    public ArrayList<Expense> fetchExpenses(){
        return new ArrayList<>(expenses);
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
            throw new NullPointerException();
        }

        boolean success = false; //assumes we will not find the expense

        if (expenses.contains(expense)) {
            expenses.remove(expense);
            success = true;
        }

        return success;
    }

}
