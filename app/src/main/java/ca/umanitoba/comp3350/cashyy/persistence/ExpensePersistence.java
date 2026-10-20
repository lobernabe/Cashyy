package ca.umanitoba.comp3350.cashyy.persistence;
import java.util.ArrayList;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;

public interface ExpensePersistence {
    void addExpense(Expense expense); //add an expense to the database
    ArrayList<Expense> fetchExpenses(); //fetch every expense in the database
    boolean deleteExpense(Expense expense); //delete an expense from the database
}
