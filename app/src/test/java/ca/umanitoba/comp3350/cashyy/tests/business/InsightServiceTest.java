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
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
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
     * Returns zeros when the store has no expenses.
     */
    @Test
    public void emptyStoreReturnsZeroSummary() {
        SpendingSummary summary = service.getSummary();

        assertEquals(0.0, summary.getCurrentTotal(), AMOUNT_TOLERANCE);
        assertEquals(0.0, summary.getPreviousTotal(), AMOUNT_TOLERANCE);
        assertEquals(0.0, summary.getDifference(), AMOUNT_TOLERANCE);
        assertEquals(YearMonth.of(2026, 11), summary.getCurrentMonth());
        assertEquals(YearMonth.of(2026, 10), summary.getPreviousMonth());

        for (ExpenseCategory category : ExpenseCategory.values()) {
            assertEquals(0.0, summary.getCurrCategoryTotals().get(category),
                    AMOUNT_TOLERANCE);
            assertEquals(0.0, summary.getPrevCategoryTotals().get(category),
                    AMOUNT_TOLERANCE);
            assertEquals(0.0, summary.getDifferenceMap().get(category),
                    AMOUNT_TOLERANCE);
        }
    }

    /**
     * Calculates totals for the current and previous calendar months.
     */
    @Test
    public void calculatesMonthTotalsAndOverallDifference() {
        ExpenseDBService database = databaseWith(
                new Expense("October food", 20.0, java.time.LocalDate.of(2026, 10, 10),
                        ExpenseCategory.FOOD, ""),
                new Expense("October shopping", 10.0, java.time.LocalDate.of(2026, 10, 20),
                        ExpenseCategory.SHOPPING, ""),
                new Expense("November food", 30.0, java.time.LocalDate.of(2026, 11, 1),
                        ExpenseCategory.FOOD, ""),
                new Expense("November shopping", 20.0, java.time.LocalDate.of(2026, 11, 15),
                        ExpenseCategory.SHOPPING, ""),
                new Expense("Outside range", 1000.0, java.time.LocalDate.of(2026, 9, 30),
                        ExpenseCategory.OTHER, ""));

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
                        ExpenseCategory.FOOD, ""),
                new Expense("October shopping", 10.0, java.time.LocalDate.of(2026, 10, 20),
                        ExpenseCategory.SHOPPING, ""),
                new Expense("November food", 30.0, java.time.LocalDate.of(2026, 11, 1),
                        ExpenseCategory.FOOD, ""),
                new Expense("November shopping", 20.0, java.time.LocalDate.of(2026, 11, 15),
                        ExpenseCategory.SHOPPING, ""),
                new Expense("New category", 15.0, java.time.LocalDate.of(2026, 11, 18),
                        ExpenseCategory.HEALTH, ""));

        SpendingSummary summary = new InsightService(database, CLOCK).getSummary();

        assertEquals(30.0,
                summary.getCurrCategoryTotals().get(ExpenseCategory.FOOD),
                AMOUNT_TOLERANCE);
        assertEquals(20.0,
                summary.getPrevCategoryTotals().get(ExpenseCategory.FOOD),
                AMOUNT_TOLERANCE);
        assertEquals(50.0,
                summary.getDifferenceMap().get(ExpenseCategory.FOOD),
                AMOUNT_TOLERANCE);

        assertEquals(20.0,
                summary.getCurrCategoryTotals().get(ExpenseCategory.SHOPPING),
                AMOUNT_TOLERANCE);
        assertEquals(10.0,
                summary.getPrevCategoryTotals().get(ExpenseCategory.SHOPPING),
                AMOUNT_TOLERANCE);
        assertEquals(100.0,
                summary.getDifferenceMap().get(ExpenseCategory.SHOPPING),
                AMOUNT_TOLERANCE);

        assertEquals(15.0,
                summary.getCurrCategoryTotals().get(ExpenseCategory.HEALTH),
                AMOUNT_TOLERANCE);
        assertEquals(0.0,
                summary.getPrevCategoryTotals().get(ExpenseCategory.HEALTH),
                AMOUNT_TOLERANCE);
        assertNull(summary.getDifferenceMap().get(ExpenseCategory.HEALTH));
    }

    /**
     * Includes the first day of a month and excludes the first day of the next month.
     */
    @Test
    public void monthRangesUseInclusiveStartAndExclusiveEnd() {
        ExpenseDBService database = databaseWith(
                new Expense("First of October", 5.0,
                        java.time.LocalDate.of(2026, 10, 1),
                        ExpenseCategory.FOOD, ""),
                new Expense("Last of October", 7.0,
                        java.time.LocalDate.of(2026, 10, 31),
                        ExpenseCategory.FOOD, ""),
                new Expense("First of November", 11.0,
                        java.time.LocalDate.of(2026, 11, 1),
                        ExpenseCategory.FOOD, ""),
                new Expense("First of December", 13.0,
                        java.time.LocalDate.of(2026, 12, 1),
                        ExpenseCategory.FOOD, ""));

        SpendingSummary summary = new InsightService(database, CLOCK).getSummary();

        assertEquals(11.0, summary.getCurrentTotal(), AMOUNT_TOLERANCE);
        assertEquals(12.0, summary.getPreviousTotal(), AMOUNT_TOLERANCE);
    }

    private ExpenseDBService databaseWith(Expense... expenses) {
        return new ExpenseDBService(
                new ExpensePersistenceStub(Arrays.asList(expenses)));
    }
}
