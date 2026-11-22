package ca.umanitoba.comp3350.cashyy.business;

import java.math.BigDecimal;
import java.math.MathContext;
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
    private final ExpenseService expenseService;
    private final Clock clock;

    /**
     * Creates an insight service using the supplied expense service and clock.
     *
     * @param expenseService the service providing saved expenses
     * @param clock the clock used to determine the current calendar month
     * @throws NullPointerException if {@code expenseService} or {@code clock} is null
     */
    public InsightService(ExpenseService expenseService, Clock clock) {
        this.expenseService = Objects.requireNonNull(expenseService, "Expense service must not be null.");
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
        List<Expense> expenses = expenseService.getExpenses();

        BigDecimal currentTotal = calculateTotal(expenses, currentMonth.atDay(1),
                currentMonth.plusMonths(1).atDay(1), null);
        BigDecimal previousTotal = calculateTotal(expenses, previousMonth.atDay(1),
                currentMonth.atDay(1), null);

        Map<String, BigDecimal> currCategoryTotals = new HashMap<>();
        Map<String, BigDecimal> prevCategoryTotals = new HashMap<>();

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
    private BigDecimal calculateTotal(List<Expense> expenses, LocalDate start,
                                  LocalDate endExclusive, String categoryName) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);

        for (Expense expense : expenses) {
            LocalDate date = expense.getPurchaseDate();
            boolean inRange = !date.isBefore(start) && date.isBefore(endExclusive);
            boolean matchesCategory = categoryName == null
                    || normalize(expense.getCategory().getName()).equals(categoryName);

            if (inRange && matchesCategory) {
                total = total.add(expense.getAmount());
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
                                     Map<String, BigDecimal> categoryTotals) {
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
            Map<String, BigDecimal> currCategoryTotals,
            Map<String, BigDecimal> prevCategoryTotals) {
        Map<String, Double> differenceMap = new HashMap<>();
        Set<String> categoryNames = new HashSet<>(currCategoryTotals.keySet());
        categoryNames.addAll(prevCategoryTotals.keySet());

        for (String categoryName : categoryNames) {
            BigDecimal currTotal = currCategoryTotals.getOrDefault(categoryName, BigDecimal.ZERO);
            BigDecimal prevTotal = prevCategoryTotals.getOrDefault(categoryName, BigDecimal.ZERO);

            if (prevTotal.signum() == 0) {
                differenceMap.put(categoryName,
                        currTotal.signum() == 0 ? 0.0 : null);
            } else {
                differenceMap.put(categoryName,
                        currTotal.subtract(prevTotal).movePointRight(2)
                                .divide(prevTotal, MathContext.DECIMAL128).doubleValue());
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
