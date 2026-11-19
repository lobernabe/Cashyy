package ca.umanitoba.comp3350.cashyy.business;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;

/**
 * Calculates spending insights from saved expenses.
 */
public final class InsightService
{
    private static final double EPSILON = 1e-9;

    private final ExpenseDBService database;
    private final Clock clock;

    /**
     * Creates an insight service using the supplied database and clock.
     */
    public InsightService(ExpenseDBService database, Clock clock)
    {
        this.database = Objects.requireNonNull(database);
        this.clock = Objects.requireNonNull(clock);
    }

    /**
     * Calculates current and previous calendar month totals.
     */
    public SpendingSummary getSummary()
    {
        YearMonth currentMonth = YearMonth.now(clock);
        YearMonth previousMonth = currentMonth.minusMonths(1);
        List<Expense> expenses = database.getExpenses();

        double currentTotal = calculateTotal(expenses, currentMonth.atDay(1),
                currentMonth.plusMonths(1).atDay(1), null);
        double previousTotal = calculateTotal(expenses, previousMonth.atDay(1),
                currentMonth.atDay(1), null);
        double difference = currentTotal - previousTotal;

        Map<ExpenseCategory, Double> currCategoryTotals = new EnumMap<>(ExpenseCategory.class);
        Map<ExpenseCategory, Double> prevCategoryTotals = new EnumMap<>(ExpenseCategory.class);

        aggregateCategories(expenses, currentMonth.atDay(1),
                currentMonth.plusMonths(1).atDay(1), currCategoryTotals);
        aggregateCategories(expenses, previousMonth.atDay(1),
                currentMonth.atDay(1), prevCategoryTotals);

        Map<ExpenseCategory, Double> differenceMap = calculateCategoryDifference(currCategoryTotals, prevCategoryTotals);

        return new SpendingSummary(currentTotal, previousTotal, difference, currentMonth, 
                        previousMonth, currCategoryTotals, prevCategoryTotals,
                        differenceMap);
    }

    /**
     * Calculates spending in a date range, optionally restricted to a category.
     * The start date is included and the end date is excluded.
     *
     * @param expenses expenses to include in the calculation
     * @param start the first date in the range
     * @param endExclusive the first date after the range
     * @param category the category to include, or null for all categories
     * @return the total spending in the requested range
     */
    private double calculateTotal(List<Expense> expenses, LocalDate start,
                                  LocalDate endExclusive, ExpenseCategory category)
    {
        double total = 0.0;

        for (Expense expense : expenses)
        {
            LocalDate date = expense.getPurchaseDate();
            boolean inRange = !date.isBefore(start) && date.isBefore(endExclusive);
            boolean matchesCategory = category == null || expense.getCategory() == category;

            if (inRange && matchesCategory) 
            {
                total += expense.getAmount();
            }
        }

        return total;
    }

    /**
     * Calculates spending in a date range, grouped by category.
     * The start date is included and the end date is excluded.
     * @param expenses expenses to include in the calculation
     * @param start the first date in the range
     * @param endExclusive the first date after the range
     * @param categoryTotals a map to populate with category totals
     */
    private void aggregateCategories(List<Expense> expenses, LocalDate start,
                                     LocalDate endExclusive,
                                     Map<ExpenseCategory, Double> categoryTotals)
    {
        for (ExpenseCategory category : ExpenseCategory.values()) 
        {
            double categoryTotal = calculateTotal(expenses, start, endExclusive, category);
            categoryTotals.put(category, categoryTotal);
        }
    }

    /**
     * Calculates the difference in spending between two date ranges, grouped by category.
     * @param currCategoryTotals a map of current category totals
     * @param prevCategoryTotals a map of previous category totals
     * @return percentage changes by category; a null value means current spending is new
     *         because the previous-month category total was effectively zero
     */
    private Map<ExpenseCategory, Double> calculateCategoryDifference(Map<ExpenseCategory, Double> currCategoryTotals,
     Map<ExpenseCategory, Double> prevCategoryTotals)
    {
        Map<ExpenseCategory, Double> differenceMap = new EnumMap<>(ExpenseCategory.class);

        for (ExpenseCategory category : ExpenseCategory.values())
        {
            double currTotal = currCategoryTotals.getOrDefault(category, 0.0);
            double prevTotal = prevCategoryTotals.getOrDefault(category, 0.0);

            if (Math.abs(prevTotal) < EPSILON) {
                differenceMap.put(category, Math.abs(currTotal) < EPSILON ? 0.0 : null);
            } else {
                double difference = (currTotal - prevTotal) / prevTotal * 100.0;
                differenceMap.put(category, difference);
            }
        }

        return differenceMap;
    }
}
