package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;

/**
 * Tests spending summaries calculated from saved expenses.
 */
public class InsightServiceTest {
    private static final double AMOUNT_TOLERANCE = 0.000001;
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-11-18T12:00:00Z"), ZoneOffset.UTC);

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
    public void constructorRejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new InsightService(null, CLOCK));
        assertThrows(NullPointerException.class,
                () -> new InsightService(expenseServiceWith(), null));
    }

    /**
     * Returns zeros when there are no expenses.
     */
    @Test
    public void emptyReturnsZeroSummary() {
        SpendingSummary summary = service.getSummary();

        assertEquals(new BigDecimal("0.00"), summary.getCurrentTotal());
        assertEquals(new BigDecimal("0.00"), summary.getPreviousTotal());
        assertEquals(new BigDecimal("0.00"), summary.getDifference());
        assertEquals(YearMonth.of(2026, 11), summary.getCurrentMonth());
        assertEquals(YearMonth.of(2026, 10), summary.getPreviousMonth());

        assertEquals(Collections.emptyMap(), summary.getCurrCategoryTotals());
        assertEquals(Collections.emptyMap(), summary.getPrevCategoryTotals());
        assertEquals(Collections.emptyMap(), summary.getDifferenceMap());
    }

    /**
     * Calculates totals for the current and previous calendar months.
     */
    @Test
    public void calculatesMonthTotalsAndOverallDifference() {
        ExpenseService expenseService = expenseServiceWith(
                expense("October food", "20.00", LocalDate.of(2026, 10, 10), "FOOD"),
                expense("October shopping", "10.00", LocalDate.of(2026, 10, 20), "SHOPPING"),
                expense("November food", "30.00", LocalDate.of(2026, 11, 1), "FOOD"),
                expense("November shopping", "20.00", LocalDate.of(2026, 11, 15), "SHOPPING"),
                expense("Outside range", "1000.00", LocalDate.of(2026, 9, 30), "OTHER"));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(new BigDecimal("50.00"), summary.getCurrentTotal());
        assertEquals(new BigDecimal("30.00"), summary.getPreviousTotal());
        assertEquals(new BigDecimal("20.00"), summary.getDifference());
    }

    /**
     * Groups totals by category and calculates percentage changes.
     */
    @Test
    public void calculatesCategoryTotalsAndPercentageChanges() {
        ExpenseService expenseService = expenseServiceWith(
                expense("October food", "20.00", LocalDate.of(2026, 10, 10), "FOOD"),
                expense("October shopping", "10.00", LocalDate.of(2026, 10, 20), "SHOPPING"),
                expense("November food", "30.00", LocalDate.of(2026, 11, 1), "FOOD"),
                expense("November shopping", "20.00", LocalDate.of(2026, 11, 15), "SHOPPING"),
                expense("New category", "15.00", LocalDate.of(2026, 11, 18), "HEALTH"));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(new BigDecimal("30.00"), summary.getCurrCategoryTotals().get("FOOD"));
        assertEquals(new BigDecimal("20.00"), summary.getPrevCategoryTotals().get("FOOD"));
        assertEquals(50.0, summary.getDifferenceMap().get("FOOD"), AMOUNT_TOLERANCE);

        assertEquals(new BigDecimal("20.00"), summary.getCurrCategoryTotals().get("SHOPPING"));
        assertEquals(new BigDecimal("10.00"), summary.getPrevCategoryTotals().get("SHOPPING"));
        assertEquals(100.0, summary.getDifferenceMap().get("SHOPPING"), AMOUNT_TOLERANCE);

        assertEquals(new BigDecimal("15.00"), summary.getCurrCategoryTotals().get("HEALTH"));
        assertNull(summary.getPrevCategoryTotals().get("HEALTH"));
        assertNull(summary.getDifferenceMap().get("HEALTH"));
    }

    /**
     * Includes the first day of a month and excludes the first day of the next month.
     */
    @Test
    public void monthRangesUseInclusiveStartAndExclusiveEnd() {
        ExpenseService expenseService = expenseServiceWith(
                expense("First of October", "5.00", LocalDate.of(2026, 10, 1), "FOOD"),
                expense("Last of October", "7.00", LocalDate.of(2026, 10, 31), "FOOD"),
                expense("First of November", "11.00", LocalDate.of(2026, 11, 1), "FOOD"),
                expense("First of December", "13.00", LocalDate.of(2026, 12, 1), "FOOD"));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(new BigDecimal("11.00"), summary.getCurrentTotal());
        assertEquals(new BigDecimal("12.00"), summary.getPreviousTotal());
    }

    /**
     * Includes a category that only had spending in the previous month.
     */
    @Test
    public void includesCategoryOnlyInPreviousMonth() {
        ExpenseService expenseService = expenseServiceWith(
                expense("October food", "20.00", LocalDate.of(2026, 10, 10), "FOOD"));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(new BigDecimal("20.00"), summary.getPrevCategoryTotals().get("FOOD"));
        assertEquals(-100.0,
                summary.getDifferenceMap().get("FOOD"),
                AMOUNT_TOLERANCE);
    }

    /**
     * Includes a user-created category in the category totals.
     */
    @Test
    public void includesCustomCategoryName() {
        ExpenseService expenseService = expenseServiceWith(
                expense("Pet supplies", "25.00", LocalDate.of(2026, 11, 5), "Pet Supplies"));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(new BigDecimal("25.00"), summary.getCurrCategoryTotals().get("PET SUPPLIES"));
    }

    /**
     * Normalizes category names before using them as map keys.
     */
    @Test
    public void normalizesCategoryNames() {
        ExpenseService expenseService = expenseServiceWith(
                expense("Food", "10.00", LocalDate.of(2026, 11, 5), " food "));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(new BigDecimal("10.00"), summary.getCurrCategoryTotals().get("FOOD"));
    }

    /**
     * Excludes expenses dated after the current month.
     */
    @Test
    public void excludesFutureExpenses() {
        ExpenseService expenseService = expenseServiceWith(
                expense("Current expense", "10.00", LocalDate.of(2026, 11, 5), "FOOD"),
                expense("Future expense", "100.00", LocalDate.of(2026, 12, 1), "FOOD"));

        SpendingSummary summary = new InsightService(expenseService, CLOCK).getSummary();

        assertEquals(new BigDecimal("10.00"), summary.getCurrentTotal());
    }

    private ExpenseService expenseServiceWith(Expense... expenses) {
        ExpensePersistence persistence = mock(ExpensePersistence.class);
        when(persistence.fetchExpenses()).thenReturn(Arrays.asList(expenses));
        return new ExpenseService(persistence);
    }

    private Expense expense(String merchant, String amount, LocalDate date, String categoryName) {
        return new Expense.ExpenseBuilder()
                .merchant(merchant)
                .amount(amount)
                .purchaseDate(date.toString())
                .category(new Category.CategoryBuilder().name(categoryName).build())
                .build();
    }
}
