package ca.umanitoba.comp3350.cashyy.objects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidNoteException;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Tests expense validation and edited copies.
 */
public class ExpenseTest {

    private static final LocalDate PURCHASE_DATE = LocalDate.of(2026, 10, 9);
    private static final String PURCHASE_DATE_INPUT = "2026-10-09";

    private static final Category FOOD = new Category.CategoryBuilder().name("Food").build();
    private static final Category SHOPPING = new Category.CategoryBuilder().name("Shopping").build();
    private static final Category EDUCATION = new Category.CategoryBuilder().name("Education").build();

    /**
     * Checks the saved fields and trims spaces around the merchant name.
     */
    @Test
    public void testValidDetails_WhenConstructingExpense_ThenRetainsDetailsAndTrimsMerchant() {
        Expense expense
                = new Expense.ExpenseBuilder()
                        .merchant(" Walmart ")
                        .amount("12.25")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(SHOPPING)
                        .notes("Desk lamp")
                        .build();

        assertEquals(0, expense.getId());
        assertEquals("Walmart", expense.getMerchantName());
        assertEquals(new BigDecimal("12.25"), expense.getAmount());
        assertEquals(PURCHASE_DATE, expense.getPurchaseDate());
        assertEquals(SHOPPING.getName(), expense.getCategory().getName());
        assertEquals("Desk lamp", expense.getNotes());
    }

    /**
     * Allows a zero amount and empty notes.
     */
    @Test
    public void testZeroAmountAndEmptyNotes_WhenConstructingExpense_ThenAcceptsDetails() {
        Expense expense
                = new Expense.ExpenseBuilder()
                        .merchant("Library")
                        .amount("0.0")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(EDUCATION)
                        .notes("")
                        .build();

        assertEquals(new BigDecimal("0.00"), expense.getAmount());
        assertEquals("", expense.getNotes());
    }

    /**
     * Leaves identity allocation to storage.
     */
    @Test
    public void testSeparateExpenses_WhenBuilding_ThenLeavesIdentitiesUnassigned() {
        Expense expense = validExpense();
        assertThrows(IllegalStateException.class, () -> expense.assignId(0));
        assertEquals(0, expense.getId());
        assertEquals(0, validExpense().getId());
    }

    /**
     * Rejects missing and whitespace-only merchant names.
     */
    @Test
    public void
            testMissingMerchant_WhenConstructingExpense_ThenThrowsInvalidMerchantNameException() {
        String[] invalidNames = {null, "", "   "};

        for (String name : invalidNames) {
            assertThrows(
                    InvalidMerchantNameException.class,
                    ()
                    -> new Expense.ExpenseBuilder()
                            .merchant(name)
                            .amount("1.0")
                            .purchaseDate(PURCHASE_DATE_INPUT)
                            .category(FOOD)
                            .notes("")
                            .build());
        }
    }

    /**
     * Rejects a missing purchase date.
     */
    @Test
    public void testNullDate_WhenConstructingExpense_ThenThrowsInvalidDateException() {
        assertThrows(
                InvalidDateException.class,
                ()
                -> new Expense.ExpenseBuilder()
                        .merchant("Cafe")
                        .amount("1.0")
                        .purchaseDate(null)
                        .category(FOOD)
                        .notes("")
                        .build());
    }

    /**
     * Rejects a missing category.
     */
    @Test
    public void testNullCategory_WhenConstructingExpense_ThenThrowsInvalidCategoryException() {
        assertThrows(
                InvalidCategoryException.class,
                ()
                -> new Expense.ExpenseBuilder()
                        .merchant("Cafe")
                        .amount("1.0")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(null)
                        .notes("")
                        .build());
    }

    /**
     * Allows empty notes but rejects null.
     */
    @Test
    public void testNullNotes_WhenConstructingExpense_ThenThrowsInvalidNoteException() {
        assertThrows(
                InvalidNoteException.class,
                ()
                -> new Expense.ExpenseBuilder()
                        .merchant("Cafe")
                        .amount("1.0")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(FOOD)
                        .notes(null)
                        .build());
    }

    /**
     * Keeps the ID when editing and leaves the original expense unchanged.
     */
    @Test
    public void testValidReplacement_WhenEditingDetails_ThenPreservesIdAndOriginal() {
        Expense original = validExpense();
        LocalDate editedDate = PURCHASE_DATE.plusDays(1);

        Expense edited
                = original.toBuilder()
                        .merchant("Bookshop")
                        .amount("20.50")
                        .purchaseDate("2026-10-10")
                        .category(EDUCATION)
                        .notes("Textbook")
                        .build();

        assertEquals(original.getId(), edited.getId());
        assertEquals("Bookshop", edited.getMerchantName());
        assertEquals(new BigDecimal("20.50"), edited.getAmount());
        assertEquals(editedDate, edited.getPurchaseDate());
        assertEquals(EDUCATION.getName(), edited.getCategory().getName());
        assertEquals("Textbook", edited.getNotes());
        assertEquals("Cafe", original.getMerchantName());
        assertEquals(new BigDecimal("4.50"), original.getAmount());
        assertEquals(PURCHASE_DATE, original.getPurchaseDate());
        assertEquals(FOOD.getName(), original.getCategory().getName());
        assertEquals("Lunch", original.getNotes());
    }

    /**
     * Validates edited details using the same rules as new expenses.
     */
    @Test
    public void testInvalidReplacement_WhenEditingDetails_ThenRejectsWithoutChangingOriginal() {
        Expense original = validExpense();

        assertThrows(
                InvalidAmountException.class,
                ()
                -> original.toBuilder()
                        .merchant("Cafe")
                        .amount("-1.0")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(FOOD)
                        .notes("")
                        .build());
        assertEquals(new BigDecimal("4.50"), original.getAmount());
    }

    /**
     * Missing fields in an edited copy do not alter the original expense.
     */
    @Test
    public void testMissingFields_WhenEditingDetails_ThenRejectsWithoutChangingOriginal() {
        Expense original = validExpense();

        assertThrows(
                InvalidMerchantNameException.class,
                ()
                -> original.toBuilder()
                        .merchant(null)
                        .amount("1.0")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(FOOD)
                        .notes("")
                        .build());
        assertThrows(
                InvalidMerchantNameException.class,
                ()
                -> original.toBuilder()
                        .merchant("  ")
                        .amount("1.0")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(FOOD)
                        .notes("")
                        .build());
        assertThrows(
                InvalidDateException.class,
                ()
                -> original.toBuilder()
                        .merchant("Cafe")
                        .amount("1.0")
                        .purchaseDate(null)
                        .category(FOOD)
                        .notes("")
                        .build());
        assertThrows(
                InvalidCategoryException.class,
                ()
                -> original.toBuilder()
                        .merchant("Cafe")
                        .amount("1.0")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(null)
                        .notes("")
                        .build());
        assertThrows(
                InvalidNoteException.class,
                ()
                -> original.toBuilder()
                        .merchant("Cafe")
                        .amount("1.0")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(FOOD)
                        .notes(null)
                        .build());

        assertEquals("Cafe", original.getMerchantName());
        assertEquals(new BigDecimal("4.50"), original.getAmount());
        assertEquals(PURCHASE_DATE, original.getPurchaseDate());
        assertEquals(FOOD.getName(), original.getCategory().getName());
        assertEquals("Lunch", original.getNotes());
    }

    /**
     * Invalid text cannot change the amount of the saved expense.
     */
    @Test
    public void testNonFiniteAmount_WhenEditingDetails_ThenRejectsWithoutChangingOriginal() {
        Expense original = validExpense();
        String[] invalidAmounts = {"NaN", "Infinity", "-Infinity"};

        for (String amount : invalidAmounts) {
            assertThrows(
                    InvalidAmountException.class,
                    ()
                    -> original.toBuilder()
                            .merchant("Cafe")
                            .amount(amount)
                            .purchaseDate(PURCHASE_DATE_INPUT)
                            .category(FOOD)
                            .notes("")
                            .build());
        }
        assertEquals(new BigDecimal("4.50"), original.getAmount());
    }

    /**
     * An edit can trim the merchant name and clear notes while keeping the same
     * ID.
     */
    @Test
    public void testZeroAmountAndEmptyNotes_WhenEditingDetails_ThenClearsNotesAndPreservesId() {
        Expense original = validExpense();

        Expense edited
                = original.toBuilder()
                        .merchant("  Library  ")
                        .amount("0.0")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(EDUCATION)
                        .notes("")
                        .build();

        assertEquals(original.getId(), edited.getId());
        assertEquals("Library", edited.getMerchantName());
        assertEquals(new BigDecimal("0.00"), edited.getAmount());
        assertEquals("", edited.getNotes());
        assertEquals("Lunch", original.getNotes());
    }

    /**
     * Creates a sample purchase with a fixed date.
     */
    private Expense validExpense() {
        return new Expense.ExpenseBuilder()
                .merchant("Cafe")
                .amount("4.50")
                .purchaseDate(PURCHASE_DATE_INPUT)
                .category(FOOD)
                .notes("Lunch")
                .build();
    }

    /**
     * Reusing a builder leaves earlier expenses unchanged and keeps the receipt
     * reference on edits.
     */
    @Test
    public void testBuilderReuseAndEdit_WhenBuilding_ThenPreservesEarlierDetailsAndReceipt() {
        Expense.ExpenseBuilder builder
                = new Expense.ExpenseBuilder()
                        .merchant("Cafe")
                        .amount("12.25")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(FOOD)
                        .receiptReference("content://receipts/1");
        Expense first = builder.build();
        Expense second = builder.merchant("Books").build();
        assertEquals("Cafe", first.getMerchantName());
        assertEquals("Books", second.getMerchantName());
        first.assignId(42);
        Expense edited
                = first.toBuilder()
                        .merchant("Updated")
                        .amount("20")
                        .purchaseDate(PURCHASE_DATE_INPUT)
                        .category(FOOD)
                        .notes("")
                        .build();
        assertEquals(42, edited.getId());
        assertEquals("content://receipts/1", edited.getReceiptUriString());
        assertThrows(IllegalStateException.class, () -> first.assignId(43));
    }

    /**
     * Invalid values fail at each builder setter rather than waiting for build.
     */
    @Test
    public void testInvalidAttributes_WhenSettingBuilderFields_ThenRejectsImmediately() {
        Expense.ExpenseBuilder builder = new Expense.ExpenseBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.id(-1));
        assertThrows(InvalidMerchantNameException.class, () -> builder.merchant(" "));
        assertThrows(InvalidAmountException.class, () -> builder.amount("-1"));
        assertThrows(NullPointerException.class, () -> builder.storedAmount(null));
        assertThrows(InvalidDateException.class, () -> builder.purchaseDate(null));
        assertThrows(InvalidCategoryException.class, () -> builder.category(null));
        assertThrows(InvalidNoteException.class, () -> builder.notes(null));
    }

    /**
     * Building fails when any required setter was skipped, even with the
     * other required fields supplied.
     */
    @Test
    public void testRequiredFields_WhenOmitted_ThenBuildRejectsIncompleteExpense() {
        Expense.ExpenseBuilder missingMerchant = new Expense.ExpenseBuilder()
                .amount("4.50")
                .purchaseDate(PURCHASE_DATE_INPUT)
                .category(FOOD);
        Expense.ExpenseBuilder missingAmount = new Expense.ExpenseBuilder()
                .merchant("Cafe")
                .purchaseDate(PURCHASE_DATE_INPUT)
                .category(FOOD);
        Expense.ExpenseBuilder missingDate = new Expense.ExpenseBuilder()
                .merchant("Cafe")
                .amount("4.50")
                .category(FOOD);
        Expense.ExpenseBuilder missingCategory = new Expense.ExpenseBuilder()
                .merchant("Cafe")
                .amount("4.50")
                .purchaseDate(PURCHASE_DATE_INPUT);

        assertThrows(InvalidMerchantNameException.class, missingMerchant::build);
        assertThrows(InvalidAmountException.class, missingAmount::build);
        assertThrows(InvalidDateException.class, missingDate::build);
        assertThrows(InvalidCategoryException.class, missingCategory::build);
    }

    /**
     * Restored amounts are padded to cents when needed and retain exact
     * legacy values outside the current input limits.
     */
    @Test
    public void testStoredAmounts_WhenRestoring_ThenPadCentsAndPreserveLegacyPrecision() {
        Expense.ExpenseBuilder builder = new Expense.ExpenseBuilder()
                .merchant("Cafe")
                .purchaseDate(PURCHASE_DATE_INPUT)
                .category(FOOD);
        BigDecimal legacyAmount = new BigDecimal("1000000000.125");

        assertEquals(new BigDecimal("12.50"),
                builder.storedAmount(new BigDecimal("12.5")).build().getAmount());
        assertEquals(legacyAmount, builder.storedAmount(legacyAmount).build().getAmount());
    }

    /**
     * Accepts exact decimal cents and an ISO purchase date from a screen.
     */
    @Test
    public void testAmountAndDateText_WhenBuilding_ThenRetainsTypedValues() {
        Expense expense
                = new Expense.ExpenseBuilder()
                        .merchant("Cafe")
                        .amount(" 999999999.990 ")
                        .purchaseDate("2026-10-09")
                        .category(FOOD)
                        .build();

        assertEquals(new BigDecimal("999999999.99"), expense.getAmount());
        assertEquals(PURCHASE_DATE, expense.getPurchaseDate());
    }

    /**
     * Refuses unparseable, oversized, and fractional-cent text in the amount
     * setter.
     */
    @Test
    public void testInvalidAmountText_WhenSettingAmount_ThenThrowsImmediately() {
        Expense.ExpenseBuilder builder = new Expense.ExpenseBuilder();
        for (String amount
                : new String[]{
                    null,
                    "",
                    "NaN",
                    "Infinity",
                    "-1",
                    "1000000000",
                    "1e309",
                    "12.671",
                    "1e-999999999"
                }) {
            assertThrows(InvalidAmountException.class, () -> builder.amount(amount));
        }
    }

    /**
     * Refuses missing and invalid calendar dates in the date setter.
     */
    @Test
    public void testInvalidDateText_WhenSettingDate_ThenThrowsImmediately() {
        Expense.ExpenseBuilder builder = new Expense.ExpenseBuilder();
        for (String date : new String[]{null, "", "2026-02-29"}) {
            assertThrows(InvalidDateException.class, () -> builder.purchaseDate(date));
        }
    }
}
