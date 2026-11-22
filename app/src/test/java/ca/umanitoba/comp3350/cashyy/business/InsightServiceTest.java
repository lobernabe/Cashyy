package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary.CategorySpending;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;

/**
 * Tests spending summaries calculated from saved expenses.
 */
public class InsightServiceTest {
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-11-18T12:00:00Z"), ZoneOffset.UTC);

    private static final Category FOOD = category(1, "Food");
    private static final Category SHOPPING = category(2, "Shopping");
    private static final Category HEALTH = category(3, "Health");

    private InsightService service;

    /**
     * Starts with an empty expense store.
     */
    @Before
    public void setUp() {
        service = new InsightService(expenseServiceWith(), CLOCK);
    }

    /**
     * Rejects a missing database or clock.
     */
    @Test
    public void testMissingDependency_WhenCreatingService_ThenRejectsNull() {
        assertThrows(NullPointerException.class,
                () -> new InsightService(null, CLOCK));
        assertThrows(NullPointerException.class,
                () -> new InsightService(expenseServiceWith(), null));
    }

    /**
     * Returns zeros when there are no expenses.
     */
    @Test
    public void testEmptyStore_WhenSummarized_ThenReturnsZeroTotals() {
        SpendingSummary summary = service.getSummary();

        assertEquals(new BigDecimal("0.00"), summary.getCurrentTotal());
        assertEquals(new BigDecimal("0.00"), summary.getPreviousTotal());
        assertEquals(new BigDecimal("0.00"), summary.getDifference());
        assertEquals(YearMonth.of(2026, 11), summary.getCurrentMonth());
        assertEquals(YearMonth.of(2026, 10), summary.getPreviousMonth());

        assertTrue(summary.getSpendingByCategory().isEmpty());
    }

    /**
     * Calculates totals for the current and previous calendar months.
     */
    @Test
    public void testSavedExpenses_WhenSummarized_ThenTotalsMonthsExactly() {
        ExpenseService expenseService = expenseServiceWith(
                expense("October food", "20.01", LocalDate.of(2026, 10, 10), FOOD),
                expense("October shopping", "10.00", LocalDate.of(2026, 10, 20), SHOPPING),
                expense("November food", "30.10", LocalDate.of(2026, 11, 1), FOOD),
                expense("November shopping", "20.20", LocalDate.of(2026, 11, 15), SHOPPING),
                expense("Outside range", "1000.00", LocalDate.of(2026, 9, 30), category(4, "Other")));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(new BigDecimal("50.30"), summary.getCurrentTotal());
        assertEquals(new BigDecimal("30.01"), summary.getPreviousTotal());
        assertEquals(new BigDecimal("20.29"), summary.getDifference());
    }

    /**
     * Groups totals by category and calculates percentage changes.
     */
    @Test
    public void testCategorySpending_WhenSummarized_ThenCalculatesTotalsAndChanges() {
        ExpenseService expenseService = expenseServiceWith(
                expense("October food", "20.00", LocalDate.of(2026, 10, 10), FOOD),
                expense("October shopping", "10.00", LocalDate.of(2026, 10, 20), SHOPPING),
                expense("November food", "30.00", LocalDate.of(2026, 11, 1), FOOD),
                expense("November shopping", "20.00", LocalDate.of(2026, 11, 15), SHOPPING),
                expense("New category", "15.00", LocalDate.of(2026, 11, 18), HEALTH));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        CategorySpending food = spendingFor(summary, FOOD);
        assertEquals(new BigDecimal("30.00"), food.currentTotal());
        assertEquals(new BigDecimal("20.00"), food.previousTotal());
        assertEquals(0, new BigDecimal("50").compareTo(food.percentageChange()));

        CategorySpending shopping = spendingFor(summary, SHOPPING);
        assertEquals(new BigDecimal("20.00"), shopping.currentTotal());
        assertEquals(new BigDecimal("10.00"), shopping.previousTotal());
        assertEquals(0, new BigDecimal("100").compareTo(shopping.percentageChange()));

        CategorySpending health = spendingFor(summary, HEALTH);
        assertEquals(new BigDecimal("15.00"), health.currentTotal());
        assertEquals(new BigDecimal("0.00"), health.previousTotal());
        assertEquals(3, summary.getSpendingByCategory().size());
        assertNull(health.percentageChange());
    }

    /**
     * Includes the first day of a month and excludes the first day of the next month.
     */
    @Test
    public void testMonthBoundaries_WhenSummarized_ThenAssignsExpensesToTheirMonth() {
        ExpenseService expenseService = expenseServiceWith(
                expense("First of October", "5.00", LocalDate.of(2026, 10, 1), FOOD),
                expense("Last of October", "7.00", LocalDate.of(2026, 10, 31), FOOD),
                expense("First of November", "11.00", LocalDate.of(2026, 11, 1), FOOD),
                expense("First of December", "13.00", LocalDate.of(2026, 12, 1), FOOD));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(new BigDecimal("11.00"), summary.getCurrentTotal());
        assertEquals(new BigDecimal("12.00"), summary.getPreviousTotal());
    }

    /**
     * Includes a category that only had spending in the previous month.
     */
    @Test
    public void testPreviousSpendingOnly_WhenSummarized_ThenReportsFullDecrease() {
        ExpenseService expenseService = expenseServiceWith(
                expense("October food", "20.00", LocalDate.of(2026, 10, 10), FOOD));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        CategorySpending food = spendingFor(summary, FOOD);
        assertEquals(new BigDecimal("20.00"), food.previousTotal());
        assertEquals(0, new BigDecimal("-100").compareTo(food.percentageChange()));
    }

    /**
     * Includes a user-created category in the category totals.
     */
    @Test
    public void testCustomCategory_WhenSummarized_ThenIncludesItsTotal() {
        Category petSupplies = category(9, "Pet Supplies");
        ExpenseService expenseService = expenseServiceWith(
                expense("Pet supplies", "25.00", LocalDate.of(2026, 11, 5), petSupplies));

        CategorySpending spending = spendingFor(new InsightService(expenseService, CLOCK).getSummary(), petSupplies);

        assertEquals("Pet Supplies", spending.name());
        assertEquals(new BigDecimal("25.00"), spending.currentTotal());
    }

    /**
     * Keeps historical categories with separate IDs distinct even if their
     * labels differ only by spacing or case.
     */
    @Test
    public void testSimilarStoredCategoryNames_WhenSummarized_ThenKeepsEachIdentitySeparate() {
        Category historicalFood = category(8, " food ");
        ExpenseService expenseService = expenseServiceWith(
                expense("Cafe", "10.10", LocalDate.of(2026, 10, 5), historicalFood),
                expense("Grocery", "2.20", LocalDate.of(2026, 11, 6), FOOD));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(2, summary.getSpendingByCategory().size());
        CategorySpending historical = spendingFor(summary, historicalFood);
        assertEquals(" food ", historical.name());
        assertEquals(new BigDecimal("10.10"), historical.previousTotal());
        assertEquals(new BigDecimal("0.00"), historical.currentTotal());
        CategorySpending current = spendingFor(summary, FOOD);
        assertEquals(new BigDecimal("0.00"), current.previousTotal());
        assertEquals(new BigDecimal("2.20"), current.currentTotal());
        assertNull(current.percentageChange());
    }

    /**
     * Excludes expenses dated after the current month.
     */
    @Test
    public void testExpenseInLaterMonth_WhenSummarized_ThenExcludesExpense() {
        ExpenseService expenseService = expenseServiceWith(
                expense("Current expense", "10.00", LocalDate.of(2026, 11, 5), FOOD),
                expense("Future expense", "100.00", LocalDate.of(2026, 12, 1), FOOD));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(new BigDecimal("10.00"), summary.getCurrentTotal());
    }

    /**
     * Supplies fetched expenses without writing them to storage.
     */
    private ExpenseService expenseServiceWith(Expense... expenses) {
        ExpensePersistence persistence = mock(ExpensePersistence.class);
        when(persistence.fetchExpenses()).thenReturn(Arrays.asList(expenses));
        return new ExpenseService(persistence);
    }

    /**
     * Finds one result by the category's storage identity.
     */
    private CategorySpending spendingFor(SpendingSummary summary, Category category) {
        return summary.getSpendingByCategory().stream()
                .filter(row -> row.categoryId() == category.getId())
                .findFirst()
                .orElseThrow();
    }

    /**
     * Supplies a category as it is returned by storage.
     */
    private static Category category(long id, String name) {
        return new Category.CategoryBuilder().id(id).name(name).build();
    }

    /**
     * Builds a purchase with the supplied amount, date, and category.
     */
    private Expense expense(String merchant, String amount, LocalDate date, Category category) {
        return new Expense.ExpenseBuilder()
                .merchant(merchant)
                .amount(amount)
                .purchaseDate(date.toString())
                .category(category)
                .build();
    }
}
