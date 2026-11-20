package ca.umanitoba.comp3350.cashyy.tests.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;

import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.business.InsightService;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;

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
        ExpenseDBService database = new ExpenseDBService(
                new ExpensePersistenceStub(Collections.emptyList()));
        service = new InsightService(database, CLOCK);
    }

    /**
     * Rejects a missing database or clock.
     */
    @Test
    public void constructorRejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new InsightService(null, CLOCK));
        assertThrows(NullPointerException.class,
                () -> new InsightService(new ExpenseDBService(
                        new ExpensePersistenceStub(Collections.emptyList())), null));
    }

    /**
     * Returns zeros when there are no expenses.
     */
    @Test
    public void emptyReturnsZeroSummary() {
        SpendingSummary summary = service.getSummary();

        assertEquals(0.0, summary.getCurrentTotal(), AMOUNT_TOLERANCE);
        assertEquals(0.0, summary.getPreviousTotal(), AMOUNT_TOLERANCE);
        assertEquals(0.0, summary.getDifference(), AMOUNT_TOLERANCE);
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
        ExpenseDBService database = databaseWith(
                new Expense("October food", 20.0, java.time.LocalDate.of(2026, 10, 10),
                        category("FOOD"), ""),
                new Expense("October shopping", 10.0, java.time.LocalDate.of(2026, 10, 20),
                        category("SHOPPING"), ""),
                new Expense("November food", 30.0, java.time.LocalDate.of(2026, 11, 1),
                        category("FOOD"), ""),
                new Expense("November shopping", 20.0, java.time.LocalDate.of(2026, 11, 15),
                        category("SHOPPING"), ""),
                new Expense("Outside range", 1000.0, java.time.LocalDate.of(2026, 9, 30),
                        category("OTHER"), ""));

        SpendingSummary summary = new InsightService(database, CLOCK).getSummary();

        assertEquals(50.0, summary.getCurrentTotal(), AMOUNT_TOLERANCE);
        assertEquals(30.0, summary.getPreviousTotal(), AMOUNT_TOLERANCE);
        assertEquals(20.0, summary.getDifference(), AMOUNT_TOLERANCE);
    }

    /**
     * Groups totals by category and calculates percentage changes.
     */
    @Test
    public void calculatesCategoryTotalsAndPercentageChanges() {
        ExpenseDBService database = databaseWith(
                new Expense("October food", 20.0, java.time.LocalDate.of(2026, 10, 10),
                        category("FOOD"), ""),
                new Expense("October shopping", 10.0, java.time.LocalDate.of(2026, 10, 20),
                        category("SHOPPING"), ""),
                new Expense("November food", 30.0, java.time.LocalDate.of(2026, 11, 1),
                        category("FOOD"), ""),
                new Expense("November shopping", 20.0, java.time.LocalDate.of(2026, 11, 15),
                        category("SHOPPING"), ""),
                new Expense("New category", 15.0, java.time.LocalDate.of(2026, 11, 18),
                        category("HEALTH"), ""));

        SpendingSummary summary = new InsightService(database, CLOCK).getSummary();

        assertEquals(30.0,
                summary.getCurrCategoryTotals().get("FOOD"),
                AMOUNT_TOLERANCE);
        assertEquals(20.0,
                summary.getPrevCategoryTotals().get("FOOD"),
                AMOUNT_TOLERANCE);
        assertEquals(50.0,
                summary.getDifferenceMap().get("FOOD"),
                AMOUNT_TOLERANCE);

        assertEquals(20.0,
                summary.getCurrCategoryTotals().get("SHOPPING"),
                AMOUNT_TOLERANCE);
        assertEquals(10.0,
                summary.getPrevCategoryTotals().get("SHOPPING"),
                AMOUNT_TOLERANCE);
        assertEquals(100.0,
                summary.getDifferenceMap().get("SHOPPING"),
                AMOUNT_TOLERANCE);

        assertEquals(15.0,
                summary.getCurrCategoryTotals().get("HEALTH"),
                AMOUNT_TOLERANCE);
        assertEquals(0.0,
                summary.getPrevCategoryTotals().getOrDefault("HEALTH", 0.0),
                AMOUNT_TOLERANCE);
        assertNull(summary.getDifferenceMap().get("HEALTH"));
    }

    /**
     * Includes the first day of a month and excludes the first day of the next month.
     */
    @Test
    public void monthRangesUseInclusiveStartAndExclusiveEnd() {
        ExpenseDBService database = databaseWith(
                new Expense("First of October", 5.0,
                        java.time.LocalDate.of(2026, 10, 1),
                        category("FOOD"), ""),
                new Expense("Last of October", 7.0,
                        java.time.LocalDate.of(2026, 10, 31),
                        category("FOOD"), ""),
                new Expense("First of November", 11.0,
                        java.time.LocalDate.of(2026, 11, 1),
                        category("FOOD"), ""),
                new Expense("First of December", 13.0,
                        java.time.LocalDate.of(2026, 12, 1),
                        category("FOOD"), ""));

        SpendingSummary summary = new InsightService(database, CLOCK).getSummary();

        assertEquals(11.0, summary.getCurrentTotal(), AMOUNT_TOLERANCE);
        assertEquals(12.0, summary.getPreviousTotal(), AMOUNT_TOLERANCE);
    }

    /**
     * Includes a category that only had spending in the previous month.
     */
    @Test
    public void includesCategoryOnlyInPreviousMonth() {
        ExpenseDBService database = databaseWith(
                new Expense("October food", 20.0,
                        java.time.LocalDate.of(2026, 10, 10),
                        category("FOOD"), ""));

        SpendingSummary summary = new InsightService(database, CLOCK).getSummary();

        assertEquals(20.0,
                summary.getPrevCategoryTotals().get("FOOD"),
                AMOUNT_TOLERANCE);
        assertEquals(-100.0,
                summary.getDifferenceMap().get("FOOD"),
                AMOUNT_TOLERANCE);
    }

    /**
     * Includes a user-created category in the category totals.
     */
    @Test
    public void includesCustomCategoryName() {
        ExpenseDBService database = databaseWith(
                new Expense("Pet supplies", 25.0,
                        java.time.LocalDate.of(2026, 11, 5),
                        category("Pet Supplies"), ""));

        SpendingSummary summary = new InsightService(database, CLOCK).getSummary();

        assertEquals(25.0,
                summary.getCurrCategoryTotals().get("PET SUPPLIES"),
                AMOUNT_TOLERANCE);
    }

    /**
     * Normalizes category names before using them as map keys.
     */
    @Test
    public void normalizesCategoryNames() {
        ExpenseDBService database = databaseWith(
                new Expense("Food", 10.0,
                        java.time.LocalDate.of(2026, 11, 5),
                        category(" food "), ""));

        SpendingSummary summary = new InsightService(database, CLOCK).getSummary();

        assertEquals(10.0,
                summary.getCurrCategoryTotals().get("FOOD"),
                AMOUNT_TOLERANCE);
    }

    /**
     * Excludes expenses dated after the current month.
     */
    @Test
    public void excludesFutureExpenses() {
        ExpenseDBService database = databaseWith(
                new Expense("Current expense", 10.0,
                        java.time.LocalDate.of(2026, 11, 5),
                        category("FOOD"), ""),
                new Expense("Future expense", 100.0,
                        java.time.LocalDate.of(2026, 12, 1),
                        category("FOOD"), ""));

        SpendingSummary summary = new InsightService(database, CLOCK).getSummary();

        assertEquals(10.0, summary.getCurrentTotal(), AMOUNT_TOLERANCE);
    }

    private ExpenseDBService databaseWith(Expense... expenses) {
        return new ExpenseDBService(
                new ExpensePersistenceStub(Arrays.asList(expenses)));
    }

    private Category category(String name) {
        return new Category.CategoryBuilder(name).build();
    }
}
