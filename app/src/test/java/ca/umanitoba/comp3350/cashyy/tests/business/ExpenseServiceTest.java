package ca.umanitoba.comp3350.cashyy.tests.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.time.LocalDate;

import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;

public class ExpenseServiceTest {
    @Test
    public void testExpenseService1 () {
        ManualExpenseService expenseService;
        Expense expense;

        System.out.println("\nStarting Expense Service Test 1");
        expenseService = new ManualExpenseService();
        String[] expenseInput = {"Walmart", "12.67", "2026-10-09", "SHOPPING", "Bought a lamp."};
        expense = expenseService.createExpense(expenseInput);

        assertNotNull(expenseService);
        assertNotNull(expense);
        assertEquals(1, expense.getId());
        assertEquals("Walmart", expense.getMerchantName());
        assertEquals(12.67, expense.getAmount(), 0.0001);
        assertEquals(LocalDate.parse("2026-10-09"), expense.getPurchaseDate());
        assertEquals(ExpenseCategory.SHOPPING, expense.getCategory());
        assertEquals("Bought a lamp.", expense.getNotes());

        System.out.println("Successful Expense Service Test 1.");
    }

    @Test
    public void testExpenseService2() {
        ManualExpenseService expenseService;
        Expense expense;

        System.out.println("\nStarting Expense Service Test 2");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);

        // test invalid merchant name
        String[] expenseInput0 = {"", "", "", "", ""};
        assertThrows(InvalidMerchantNameException.class, () -> expenseService.createExpense(expenseInput0));

        // test no amount input
        expenseInput0[0] = "Walmart";
        assertThrows(InvalidAmountException.class, () -> expenseService.createExpense(expenseInput0));

        // test invalid amount input
        expenseInput0[1] = "twelve dollars";
        assertThrows(InvalidAmountException.class, () -> expenseService.createExpense(expenseInput0));

        // test no date input
        expenseInput0[1] = "12.67";
        assertThrows(InvalidDateException.class, () -> expenseService.createExpense(expenseInput0));

        // test invalid date input
        expenseInput0[2] = "2026-13-10";
        assertThrows(InvalidDateException.class, () -> expenseService.createExpense(expenseInput0));

        // test no category input
        expenseInput0[2] = "2026-10-09";
        assertThrows(InvalidCategoryException.class, () -> expenseService.createExpense(expenseInput0));

        // test invalid amount input
        expenseInput0[3] = ExpenseCategory.FOOD.toString();
        expenseInput0[1] = "-12.67";
        assertThrows(InvalidAmountException.class, () -> expenseService.createExpense(expenseInput0));


        System.out.println("Successful Expense Service Test 2.");
    }
}
