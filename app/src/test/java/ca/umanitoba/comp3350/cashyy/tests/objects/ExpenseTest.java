package ca.umanitoba.comp3350.cashyy.tests.objects;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;

import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;

public class ExpenseTest {
    @Test
    public void testExpense1 () {
        Expense expense;

        System.out.println("\nStarting Expense Test 1");
        expense = new Expense("Walmart", 12.25, LocalDate.now(), ExpenseCategory.FOOD, "");

        assertNotNull(expense);
        assertEquals(1, expense.getId());
        assertEquals("Walmart", expense.getMerchantName());
        assertEquals(12.25, expense.getAmount(), 0.0001);
        assertEquals(LocalDate.now(), expense.getPurchaseDate());
        assertEquals(ExpenseCategory.FOOD, expense.getCategory());
        assertEquals("", expense.getNotes());

        System.out.println("Successful Expense Test 1.");
    }

    @Test
    // Tests for invalid exceptions
    public void testExpense2() {
        System.out.println("\nStarting Expense Test 1");

        assertThrows(InvalidMerchantNameException.class, () -> {
            new Expense("", 12.25, LocalDate.now(), ExpenseCategory.FOOD, "");
        });

        assertThrows(InvalidAmountException.class, () -> {
            new Expense("Walmart", -12.25, LocalDate.now(), ExpenseCategory.FOOD, "");
        });

        assertThrows(InvalidDateException.class, () -> {
            new Expense("Walmart", 12.25, null, ExpenseCategory.FOOD, "");
        });

        assertThrows(InvalidCategoryException.class, () -> {
            new Expense("Walmart", 12.25, LocalDate.now(), null, "");
        });

        System.out.println("Successful Expense Test 1.");
    }
}
