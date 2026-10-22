
package ca.umanitoba.comp3350.cashyy.business;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;

import static org.junit.Assert.*;

public class ExpenseDBServiceTest {

    private ExpenseDBService expenseDBService;
    private Expense expense1;
    private Expense expense2;

    @Before
    public void setUp() {
        expenseDBService = new ExpenseDBService();

        expense1 = new Expense(
                "Walmart",
                25.50,
                LocalDate.of(2026, 10, 1),
                ExpenseCategory.SHOPPING,
                "Groceries"
        );

        expense2 = new Expense(
                "McDonald's",
                12.75,
                LocalDate.of(2026, 10, 2),
                ExpenseCategory.FOOD,
                "Lunch"
        );
    }

    @Test
    public void testAddExpense() {
        expenseDBService.addExpense(expense1);

        ArrayList<Expense> expenses = expenseDBService.getExpenses();

        assertNotNull(expenses);
        assertTrue(expenses.contains(expense1));
    }

    @Test
    public void testGetExpenses() {
        expenseDBService.addExpense(expense1);
        expenseDBService.addExpense(expense2);

        ArrayList<Expense> expenses = expenseDBService.getExpenses();

        assertNotNull(expenses);
        assertTrue(expenses.contains(expense1));
        assertTrue(expenses.contains(expense2));
        assertTrue(expenses.size() >= 2);
    }

    @Test
    public void testDeleteExpense() {
        expenseDBService.addExpense(expense1);

        boolean deleted = expenseDBService.deleteExpense(expense1);

        assertTrue(deleted);
        assertFalse(
                expenseDBService.getExpenses().contains(expense1)
        );
    }

    @Test
    public void testDeleteOneExpensePreservesOthers() {
        expenseDBService.addExpense(expense1);
        expenseDBService.addExpense(expense2);

        boolean deleted = expenseDBService.deleteExpense(expense1);

        assertTrue(deleted);

        ArrayList<Expense> expenses = expenseDBService.getExpenses();

        assertFalse(expenses.contains(expense1));
        assertTrue(expenses.contains(expense2));
    }

    @Test
    public void testAddMultipleExpenses() {
        expenseDBService.addExpense(expense1);
        expenseDBService.addExpense(expense2);

        ArrayList<Expense> expenses = expenseDBService.getExpenses();

        assertTrue(expenses.contains(expense1));
        assertTrue(expenses.contains(expense2));
    }
}
