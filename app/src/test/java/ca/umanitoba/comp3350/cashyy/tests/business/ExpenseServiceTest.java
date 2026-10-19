package ca.umanitoba.comp3350.cashyy.tests.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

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

        System.out.println("\nStarting Expense Service Test 1.");
        expenseService = new ManualExpenseService();
        String[] expenseInput = {"Walmart", "12.67", "2026-10-09", "SHOPPING", "Bought a lamp."};
        expense = expenseService.createExpense(expenseInput);

        assertNotNull(expenseService);
        assertNotNull(expense);
        assertTrue(expense.getId() > 0);
        assertEquals("Walmart", expense.getMerchantName());
        assertEquals(12.67, expense.getAmount(), 0.0001);
        assertEquals(LocalDate.parse("2026-10-09"), expense.getPurchaseDate());
        assertEquals(ExpenseCategory.SHOPPING, expense.getCategory());
        assertEquals("Bought a lamp.", expense.getNotes());

        System.out.println("Expense Service Test 1 successful.");
    }

    // Testing invalid (empty) merchant name input
    @Test
    public void testInvalidMerchant() {
        ManualExpenseService expenseService;

        System.out.println("Staring Expense Service test 2.");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);
        String[] input = { "", "125.67", "2026-10-14", "FOOD", "" };
        assertThrows(InvalidMerchantNameException.class, () -> expenseService.createExpense(input));

        System.out.println("Expense Service Test 2 successful.");
    }

    // Testing invalid (empty) amount input
    @Test
    public void testInvalidAmount1() {
        ManualExpenseService expenseService;

        System.out.println("Staring Expense Service test 3.");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);
        String[] input = { "Walmart", "", "2026-10-14", "FOOD", "" };
        assertThrows(InvalidAmountException.class, () -> expenseService.createExpense(input));

        System.out.println("Expense Service Test 3 successful.");
    }

    // Testing invalid (alphabetical) amount input
    @Test
    public void testInvalidAmount2() {
        ManualExpenseService expenseService;

        System.out.println("Staring Expense Service test 4.");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);
        String[] input = { "Walmart", "twelve dollars", "2026-10-14", "FOOD", "" };
        assertThrows(InvalidAmountException.class, () -> expenseService.createExpense(input));

        System.out.println("Expense Service Test 4 successful.");
    }

    // Testing invalid (negative) amount input
    @Test
    public void testInvalidAmount3() {
        ManualExpenseService expenseService;

        System.out.println("Staring Expense Service test 5.");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);
        String[] input = { "Walmart", "-45.98", "2026-10-14", "FOOD", "" };
        assertThrows(InvalidAmountException.class, () -> expenseService.createExpense(input));

        System.out.println("Expense Service Test 5 successful.");
    }

    // Testing invalid (empty) date input
    @Test
    public void testInvalidDate1() {
        ManualExpenseService expenseService;

        System.out.println("Staring Expense Service test 6.");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);
        String[] input = { "Walmart", "43.56", "", "FOOD", "" };
        assertThrows(InvalidDateException.class, () -> expenseService.createExpense(input));

        System.out.println("Expense Service Test 6 successful.");
    }

    // Testing invalid (incorrect month) date input
    @Test
    public void testInvalidDate2() {
        ManualExpenseService expenseService;

        System.out.println("Staring Expense Service test 7.");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);
        String[] input = { "Walmart", "43.56", "2026-13-15", "FOOD", "" };
        assertThrows(InvalidDateException.class, () -> expenseService.createExpense(input));

        System.out.println("Expense Service Test 7 successful.");
    }

    // Testing invalid (empty) category input
    @Test
    public void testInvalidCategory1() {
        ManualExpenseService expenseService;

        System.out.println("Staring Expense Service test 8.");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);
        String[] input = { "Walmart", "43.56", "2026-10-15", "", "" };
        assertThrows(InvalidCategoryException.class, () -> expenseService.createExpense(input));

        System.out.println("Expense Service Test 8 successful.");
    }

    // Testing invalid (invalid enum) category input
    @Test
    public void testInvalidCategory2() {
        ManualExpenseService expenseService;

        System.out.println("Staring Expense Service test 9.");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);
        String[] input = { "Walmart", "43.56", "2026-10-15", "INVALID_CATEGORY", "" };
        assertThrows(InvalidCategoryException.class, () -> expenseService.createExpense(input));

        System.out.println("Expense Service Test 9 successful.");
    }

    // Testing invalid (null) category input
    @Test
    public void testInvalidCategory3() {
        ManualExpenseService expenseService;

        System.out.println("Staring Expense Service test 10.");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);
        String[] input = { "Walmart", "43.56", "2026-10-15", null, "" };
        assertThrows(InvalidCategoryException.class, () -> expenseService.createExpense(input));

        System.out.println("Expense Service Test 10 successful.");
    }

    // Testing invalid (null) merchant name input
    @Test
    public void testInvalidMerchant1() {
        ManualExpenseService expenseService;

        System.out.println("Staring Expense Service test 11.");
        expenseService = new ManualExpenseService();

        assertNotNull(expenseService);
        String[] input = { null, "43.56", "2026-13-15", "FOOD", "" };
        assertThrows(InvalidMerchantNameException.class, () -> expenseService.createExpense(input));

        System.out.println("Expense Service Test 11 successful.");
    }
}
