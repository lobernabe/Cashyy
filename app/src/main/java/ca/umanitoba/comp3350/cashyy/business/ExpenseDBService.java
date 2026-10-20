package ca.umanitoba.comp3350.cashyy.business;

import java.util.ArrayList;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;

public class ExpenseDBService {
    final private static ExpensePersistence expenseDB = new ExpensePersistenceStub();

    public ExpenseDBService(){}

    public void addExpense(Expense expense){
        expenseDB.addExpense(expense);
    }

    public ArrayList<Expense> getExpenses(){
        return expenseDB.fetchExpenses();
    }

    public boolean deleteExpense(Expense expense){
        return expenseDB.deleteExpense(expense);
    }
}
