package ca.umanitoba.comp3350.cashyy.tests.objects;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;

import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidNoteException;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;

public class ExpenseTest {
    @Test
    public void testExpense1 () {
        Expense expense;

        System.out.println("\nStarting Expense Test 1.");
        expense = new Expense("Walmart", 12.25, LocalDate.now(), ExpenseCategory.FOOD, "");

        assertNotNull(expense);
        assertEquals(1, expense.getId());
        assertEquals("Walmart", expense.getMerchantName());
        assertEquals(12.25, expense.getAmount(), 0.0001);
        assertEquals(LocalDate.now(), expense.getPurchaseDate());
        assertEquals(ExpenseCategory.FOOD, expense.getCategory());
        assertEquals("", expense.getNotes());

        System.out.println("Expense Test 1 successful.");
    }

    // test invalid (empty) merchant name
    @Test
    public void testInvalidMerchant() {
        System.out.println("\nStarting Expense Test 2.");

        assertThrows(InvalidMerchantNameException.class, () -> new Expense("", 12.67, LocalDate.now(), ExpenseCategory.FOOD, ""));

        System.out.println("Expense Test 2 successful.");
    }

    // test invalid (whitespaces) merchant name
    @Test
    public void testInvalidMerchant2() {
        System.out.println("\nStarting Expense Test 3.");

        assertThrows(InvalidMerchantNameException.class, () -> new Expense("   ", 12.67, LocalDate.now(), ExpenseCategory.FOOD, ""));

        System.out.println("Expense Test 3 successful.");
    }

    // test invalid (null) merchant name
    @Test
    public void testInvalidMerchant3() {
        System.out.println("\nStarting Expense Test 4.");

        assertThrows(InvalidMerchantNameException.class, () -> new Expense(null, 12.67, LocalDate.now(), ExpenseCategory.FOOD, ""));

        System.out.println("Expense Test 4 successful.");
    }

    // test invalid (negative) amount
    @Test
    public void testInvalidAmount() {
        System.out.println("\nStarting Expense Test 5.");

        assertThrows(InvalidAmountException.class, () -> new Expense("Walmart", -12.65, LocalDate.now(), ExpenseCategory.FOOD, ""));

        System.out.println("Expense Test 5 successful.");
    }

    // test valid edge case (0.00) amount
    @Test
    public void testInvalidAmount2() {
        System.out.println("\nStarting Expense Test 6.");

        assertEquals(0, (new Expense("Walmart", 0.00, LocalDate.now(), ExpenseCategory.FOOD, "").getAmount()), 0.0);

        System.out.println("Expense Test 6 successful.");
    }

    // test invalid (null) date
    @Test
    public void testInvalidDate() {
        System.out.println("\nStarting Expense Test 7.");

        assertThrows(InvalidDateException.class, () -> new Expense("Walmart", 12.65, null, ExpenseCategory.FOOD, ""));

        System.out.println("Expense Test 7 successful.");
    }

    // test invalid (null) date
    @Test
    public void testInvalidCategory() {
        System.out.println("\nStarting Expense Test 8.");

        assertThrows(InvalidCategoryException.class, () -> new Expense("Walmart", 12.65, LocalDate.now(), null, ""));

        System.out.println("Expense Test 8 successful.");
    }

    // test invalid (null) note
    @Test
    public void testInvalidNote() {
        System.out.println("\nStarting Expense Test 8.");

        assertThrows(InvalidNoteException.class, () -> new Expense("Walmart", 12.78, LocalDate.now(), ExpenseCategory.FOOD, null));

        System.out.println("Expense Test 8 successful.");
    }
}
