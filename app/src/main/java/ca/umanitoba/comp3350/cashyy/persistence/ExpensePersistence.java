package ca.umanitoba.comp3350.cashyy.persistence;
import java.util.ArrayList;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.InvalidModeException;

public interface ExpensePersistence {
    //Add Expense
    //
    //Parameters: The created expense object to add to the database
    //
    //Returns: Nothing
    void addExpense(Expense expense) throws DuplicateEntryException;
    //Fetch Expense(s)
    //
    //Parameters: The ID of the expense to fetch in long
    //
    //Returns: the expense if found
    //
    Expense fetchExpense(long expenseID);

    //Fetch Expenses
    //
    // Parameters: overloaded to return a list of expenses based on any parameter
    //
    // returns: an array list of matching expense, could be null
    ArrayList<Expense> fetchExpenses(); //fetch every expense in the database
    ArrayList<Expense> fetchExpenses(ExpenseCategory category);
    ArrayList<Expense> fetchExpenses(String merchant);
    //implemented modes should be 1 = all values x >= amount
    //implemented modes should be 0 = all values x == amount
    //implemented modes should be -1 = all values x <= amount
    //throws InvalidModeException() if mode is not one of the above
    ArrayList<Expense> fetchExpenses(double amount, int mode) throws InvalidModeException;


    //Delete Expense
    //
    //Parameters: the expense to remove from the database
    //
    //Returns: true if the expense was found and removed, false otherwise
    boolean deleteExpense(Expense expense);
}
