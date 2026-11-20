package ca.umanitoba.comp3350.cashyy.business;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;

/**
 * Calculates spending insights from saved expenses.
 */
public final class InsightService {
    private static final double EPSILON = 1e-9;

    private final ExpenseDBService database;
    private final Clock clock;

    /**
     * Creates an insight service using the supplied expense database and clock.
     *
     * @param database the database containing expenses to analyze
     * @param clock the clock used to determine the current calendar month
     * @throws NullPointerException if {@code database} or {@code clock} is null
     */
    public InsightService(ExpenseDBService database, Clock clock) {
        this.database = Objects.requireNonNull(database, "database cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    /**
     * Calculates totals for the current calendar month and the immediately
     * preceding calendar month.
     *
     * <p>Category map keys are trimmed and converted to upper case. A
     * category that has no spending in the previous month has a
     * {@code null} percentage difference when it has current-month spending.
     *
     * @return a summary containing monthly totals and category breakdowns
     */
    public SpendingSummary getSummary() {
        YearMonth currentMonth = YearMonth.now(clock);
        YearMonth previousMonth = currentMonth.minusMonths(1);
        List<Expense> expenses = database.getExpenses();

        double currentTotal = calculateTotal(expenses, currentMonth.atDay(1),
                currentMonth.plusMonths(1).atDay(1), null);
        double previousTotal = calculateTotal(expenses, previousMonth.atDay(1),
                currentMonth.atDay(1), null);

        Map<String, Double> currCategoryTotals = new HashMap<>();
        Map<String, Double> prevCategoryTotals = new HashMap<>();

        aggregateCategories(expenses, currentMonth.atDay(1),
                currentMonth.plusMonths(1).atDay(1), currCategoryTotals);
        aggregateCategories(expenses, previousMonth.atDay(1),
                currentMonth.atDay(1), prevCategoryTotals);

        Map<String, Double> differenceMap = calculateCategoryDifference(
                currCategoryTotals, prevCategoryTotals);

        return new SpendingSummary(currentTotal, previousTotal, currentMonth,
                previousMonth, currCategoryTotals, prevCategoryTotals, differenceMap);
    }

    /**
     * Calculates spending in a date range, optionally restricted to a category.
     *
     * <p>The start date is inclusive and the end date is exclusive. A
     * {@code null} category name includes expenses from all categories.
     *
     * @param expenses expenses to examine
     * @param start first date to include
     * @param endExclusive first date after the range
     * @param categoryName normalized category name, or {@code null} for all categories
     * @return the total amount spent in the requested range
     */
    private double calculateTotal(List<Expense> expenses, LocalDate start,
                                  LocalDate endExclusive, String categoryName) {
        double total = 0.0;

        for (Expense expense : expenses) {
            LocalDate date = expense.getPurchaseDate();
            boolean inRange = !date.isBefore(start) && date.isBefore(endExclusive);
            boolean matchesCategory = categoryName == null
                    || normalize(expense.getCategory().getName()).equals(categoryName);

            if (inRange && matchesCategory) {
                total += expense.getAmount();
            }
        }

        return total;
    }

    /**
     * Calculates spending in a date range, grouped by normalized category name.
     *
     * <p>Only categories used by an expense in the requested date range are
     * added to the result.
     *
     * @param expenses expenses to examine
     * @param start first date to include
     * @param endExclusive first date after the range
     * @param categoryTotals map to populate with category totals
     */
    private void aggregateCategories(List<Expense> expenses, LocalDate start,
                                     LocalDate endExclusive,
                                     Map<String, Double> categoryTotals) {
        Set<String> categoryNames = new HashSet<>();

        for (Expense expense : expenses) {
            LocalDate date = expense.getPurchaseDate();
            if (!date.isBefore(start) && date.isBefore(endExclusive)) {
                categoryNames.add(normalize(expense.getCategory().getName()));
            }
        }

        for (String categoryName : categoryNames) {
            categoryTotals.put(categoryName,
                    calculateTotal(expenses, start, endExclusive, categoryName));
        }
    }

    /**
     * Calculates percentage differences between two category-total maps.
     *
     * <p>Categories present in either map are included. When the previous
     * total is zero, the result is {@code 0.0} if the current total is also
     * zero; otherwise, the result is {@code null}.
     *
     * @param currCategoryTotals current-month category totals
     * @param prevCategoryTotals previous-month category totals
     * @return percentage differences keyed by normalized category name
     */
    private Map<String, Double> calculateCategoryDifference(
            Map<String, Double> currCategoryTotals,
            Map<String, Double> prevCategoryTotals) {
        Map<String, Double> differenceMap = new HashMap<>();
        Set<String> categoryNames = new HashSet<>(currCategoryTotals.keySet());
        categoryNames.addAll(prevCategoryTotals.keySet());

        for (String categoryName : categoryNames) {
            double currTotal = currCategoryTotals.getOrDefault(categoryName, 0.0);
            double prevTotal = prevCategoryTotals.getOrDefault(categoryName, 0.0);

            if (Math.abs(prevTotal) < EPSILON) {
                differenceMap.put(categoryName,
                        Math.abs(currTotal) < EPSILON ? 0.0 : null);
            } else {
                differenceMap.put(categoryName,
                        (currTotal - prevTotal) / prevTotal * 100.0);
            }
        }

        return differenceMap;
    }

    /**
     * Normalizes a category name for use as a map key.
     *
     * @param categoryName category name to normalize
     * @return the trimmed, locale-independent upper-case name
     */
    private String normalize(String categoryName) {
        return categoryName.trim().toUpperCase(Locale.ROOT);
    }
}
