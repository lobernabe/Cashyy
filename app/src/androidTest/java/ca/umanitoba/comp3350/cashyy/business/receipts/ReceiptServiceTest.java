package ca.umanitoba.comp3350.cashyy.business.receipts;

import static org.junit.Assert.*;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import ca.umanitoba.comp3350.cashyy.TestApplication;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.objects.Expense;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.math.BigDecimal;

/**
 * Exercises saving and editing receipt references through the expense service
 * and SQLite.
 */
@RunWith(AndroidJUnit4.class)
public class ReceiptServiceTest {

    private ExpenseService expenseService;
    private TestApplication testApplication;

    private static final String RECEIPT_REFERENCE = "content://test.receipts/receipt.png";

    /**
     * Creates isolated fixtures before each test.
     */
    @Before
    public void setUp() {
        testApplication = ApplicationProvider.getApplicationContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(testApplication::resetStore);
        expenseService = testApplication.getExpenseService();
    }

    /**
     * Closes and removes resources owned by this test.
     */
    @After
    public void tearDown() {
        testApplication.closeStore();
    }

    /**
     * A scanned expense can be loaded with its original receipt reference.
     */
    @Test
    public void testHappyPathReceiptPersistence() {
        Expense savedExpense = expenseService.addExpense(expenseBuilder().receiptReference(RECEIPT_REFERENCE).build());
        Expense storedExpense = expenseService.getExpense(savedExpense.getId());

        assertEquals("Home Depot", storedExpense.getMerchantName());
        assertEquals(new BigDecimal("81.61"), storedExpense.getAmount());
        assertEquals("Shopping", storedExpense.getCategory().getName());
        assertEquals(RECEIPT_REFERENCE, storedExpense.getReceiptUriString());
    }

    /**
     * An expense saved without a receipt loads with a null reference.
     */
    @Test
    public void testNoReceiptPersistence() {
        Expense savedExpense = expenseService.addExpense(expenseBuilder().build());
        assertNull(expenseService.getExpense(savedExpense.getId()).getReceiptUriString());
    }

    /**
     * An update keeps the receipt reference from the original stored row.
     */
    @Test
    public void testUpdatingExpenseDoesNotUpdateReceipt() {
        Expense savedExpense = expenseService.addExpense(expenseBuilder().receiptReference(RECEIPT_REFERENCE).build());

        assertTrue(expenseService.updateExpense(savedExpense.toBuilder().amount("38.33").receiptReference(null).build()));

        Expense storedExpense = expenseService.getExpense(savedExpense.getId());

        assertEquals(new BigDecimal("38.33"), storedExpense.getAmount());
        assertEquals(RECEIPT_REFERENCE, storedExpense.getReceiptUriString());
    }

    /**
     * Returns fixed receipt-review input for persistence assertions.
     */
    private Expense.ExpenseBuilder expenseBuilder() {
        return new Expense.ExpenseBuilder()
                .merchant("Home Depot")
                .amount("81.61")
                .purchaseDate("2025-12-17")
                .category(testApplication.getCategoryService().fetchCategoryByName("Shopping"))
                .notes("Short trip to the hardware store");
    }
}
