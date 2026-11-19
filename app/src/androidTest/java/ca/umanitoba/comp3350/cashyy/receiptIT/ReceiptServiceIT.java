package ca.umanitoba.comp3350.cashyy.receiptIT;

import android.content.Context;
import android.net.Uri;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.time.LocalDate;

import ca.umanitoba.comp3350.cashyy.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.business.receipts.TextExtractor;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;

@RunWith(AndroidJUnit4.class)
public class ReceiptServiceIT {

    private CashyyApplication app;
    private ExpenseDBService realDBService;
    private ManualExpenseService realManualExpenseService;
    private AutoCloseable mocks;

    private Uri isAReceiptUri;
    private Uri isNotAReceiptUri;

    /**
     * Set up a clean SQLite DB before each test.
     */
    @Before
    public void setUp() throws IOException {
        mocks = MockitoAnnotations.openMocks(this);

        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        app = (CashyyApplication) context.getApplicationContext();

        // set up db and expense service
        realDBService = app.getExpenseDBService();
        realManualExpenseService = app.getManualExpenseService();

        // put pre-provided photos into the photo picker for uri access

        isAReceiptUri = app.getIsAReceiptUri();
        isNotAReceiptUri = app.getIsNotAReceiptUri();

        clearDatabase();
    }

    /**
     * Test: create an expense off a receipt, then store the correct information in DB
     * Result: correct information should successfully be stored in DB with no exceptions thrown
     */
    @Test
    public void testHappyPathReceiptPersistence() {
        // Step 1a: hand a URI and dummy expense object to the manualExpenseService to store in DB
        Expense createdExpense = realManualExpenseService.createExpense(createValidTestExpenseList(), isAReceiptUri);

        // Step 1b: assert that the expense returned by manualExpenseService is the same as original inputs
        assertNotNull("Created expense should not be null", createdExpense);
        assertEquals("Home Depot", createdExpense.getMerchantName());
        assertEquals(81.61, createdExpense.getAmount(), 0.001);
        assertEquals(LocalDate.of(2025, 12, 17), createdExpense.getPurchaseDate());
        assertEquals(ExpenseCategory.SHOPPING, createdExpense.getCategory());
        assertEquals("Short trip to the hardware store", createdExpense.getNotes());
        assertEquals(isAReceiptUri.toString(), createdExpense.getReceiptUriString());

        // Step 2a: ensure DB has detected and logged one item
        assertEquals(1, realDBService.getExpenses().size());

        // Step 2b: check that the DB logged the correct item
        Expense storedExpense = realDBService.getExpenses().get(0);

        assertNotNull("Stored expense should not be null", storedExpense);
        assertEquals("Home Depot", storedExpense.getMerchantName());
        assertEquals(81.61, storedExpense.getAmount(), 0.001);
        assertEquals(LocalDate.of(2025, 12, 17), storedExpense.getPurchaseDate());
        assertEquals(ExpenseCategory.SHOPPING, storedExpense.getCategory());
        assertEquals("Short trip to the hardware store", storedExpense.getNotes());
        assertEquals(isAReceiptUri.toString(), storedExpense.getReceiptUriString());
    }

    /**
     * Test: verify that running createExpense(validInputs, null) (overloaded method for saving receipts)
     * still successfully saves an expense with no receipt
     * Result: correct information should successfully be stored in DB with no exceptions thrown
     * and no receipt stored
     */
    @Test
    public void testNoReceiptPersistence() {
        // Step 1a: hand a URI and dummy expense object to the manualExpenseService to store in DB
        Expense createdExpense = realManualExpenseService.createExpense(createValidTestExpenseList(), null);

        // Step 1b: assert that the expense returned by manualExpenseService is the same as original inputs
        assertNotNull("Created expense should not be null", createdExpense);
        assertEquals("Home Depot", createdExpense.getMerchantName());
        assertEquals(81.61, createdExpense.getAmount(), 0.001);
        assertEquals(LocalDate.of(2025, 12, 17), createdExpense.getPurchaseDate());
        assertEquals(ExpenseCategory.SHOPPING, createdExpense.getCategory());
        assertEquals("Short trip to the hardware store", createdExpense.getNotes());
        assertNull(createdExpense.getReceiptUriString());

        // Step 2a: ensure DB has detected and logged one item
        assertEquals(1, realDBService.getExpenses().size());

        // Step 2b: check that the DB logged the correct item
        Expense storedExpense = realDBService.getExpenses().get(0);

        assertNotNull("Stored expense should not be null", storedExpense);
        assertEquals("Home Depot", storedExpense.getMerchantName());
        assertEquals(81.61, storedExpense.getAmount(), 0.001);
        assertEquals(LocalDate.of(2025, 12, 17), storedExpense.getPurchaseDate());
        assertEquals(ExpenseCategory.SHOPPING, storedExpense.getCategory());
        assertEquals("Short trip to the hardware store", storedExpense.getNotes());
        assertNull(storedExpense.getReceiptUriString());
    }

    /**
     * Test: verify that updating values of a receipt do not change the receipt
     * Result: receipt URI should remain the same after changes are applied
     */
    @Test
    public void testUpdatingExpenseDoesNotUpdateReceipt() {
        // Step 1: hand a URI and dummy expense object to the manualExpenseService to store in DB
        Expense createdExpense = realManualExpenseService.createExpense(createValidTestExpenseList(), isAReceiptUri);

        // Step 2a: update all values of the expense except the receipt
        String[] newValues = new String[]{
                "Walmart",
                "38.33",
                "2021-09-10",
                "FOOD",
                "Short trip to the grocery store",
        };

        realManualExpenseService.updateExpense(createdExpense.getId(), newValues);

        // Step 2b: check that the DB correctly updated new values
        Expense storedExpense = realDBService.getExpenses().get(0);

        assertNotNull("Stored expense should not be null", storedExpense);
        assertEquals("Walmart", storedExpense.getMerchantName());
        assertEquals(38.33, storedExpense.getAmount(), 0.001);
        assertEquals(LocalDate.of(2021, 9, 10), storedExpense.getPurchaseDate());
        assertEquals(ExpenseCategory.FOOD, storedExpense.getCategory());
        assertEquals("Short trip to the grocery store", storedExpense.getNotes());

        // Step 3: check that the DB did not touch original receipt
        assertEquals(isAReceiptUri.toString(), storedExpense.getReceiptUriString());
    }

    /**
     * Helper method: Create a valid expense (with a receipt) to be tested upon
     */
    public String[] createValidTestExpenseList() {
        TextExtractor mockExtractor = mock(TextExtractor.class);
        when(mockExtractor.getTotalFromScannedText(anyString())).thenReturn(81.61);
        when(mockExtractor.getDateFromScannedText(anyString())).thenReturn(LocalDate.of(2025, 12, 17));

        return new String[]{
            "Home Depot",
            String.valueOf(mockExtractor.getTotalFromScannedText("raw ocr text")),
            mockExtractor.getDateFromScannedText("raw ocr text").toString(),
            "SHOPPING",
            "Short trip to the hardware store",
        };
    }

    /**
     * Teardown method: wipe the setup for the next test
     */
    @After
    public void tearDown() throws Exception {
        clearDatabase();

        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Teardown method: wipe the database clean
     */
    private void clearDatabase() {
        if (realDBService != null && realDBService.getExpenses() != null) {
            for (Expense currExpense : realDBService.getExpenses()) {
                realDBService.deleteExpense(currExpense);
            }
        }
    }

    /**
     * Teardown method: clear the photo picker
     */
    private void deleteFromPhotos(Uri uri) {
        if (uri != null && app != null) {
            app.getContentResolver().delete(uri, null, null);
        }
    }
}